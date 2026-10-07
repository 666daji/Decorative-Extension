package org.dfoodexpand.sign;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import org.dfoodexpand.DFoodExpand;

/**
 * <h1>告示牌悬挂</h1>
 * <p>
 * 玩家可将物品悬挂于墙上告示牌的牌面，正、背两面各一件；悬挂消耗副手的一颗铁粒，
 * 告示牌破坏时返还。悬挂内容独立于原版告示牌数据。
 * </p>
 *
 * <h2>组成</h2>
 * <ul>
 *     <li>{@link SignHangingEntry}——数据形状：正、背两个槽位。</li>
 *     <li>{@link SignHangingHandler}——玩家操作：右键悬挂、破坏掉落。</li>
 *     <li>{@link org.dfoodexpand.config.SignHangingContentConfig}——可悬挂物品清单，
 *         其他模组可经默认值影响器追加。</li>
 *     <li>{@link org.dfoodexpand.network.ModNetwork}——运行期间变更的定向同步，
 *         客户端由 {@code ClientSignHangingNetwork} 接收。</li>
 *     <li>{@code SignBlockEntitySyncMixin}——将悬挂数据接入告示牌自身的 NBT 读写。</li>
 *     <li>{@code SignBlockEntityRendererMixin}——客户端绘制；物品姿态见客户端的
 *         {@code SignHangingRenderConfig}。</li>
 * </ul>
 *
 * <h2>数据同步</h2>
 * <p>
 * 悬挂数据与告示牌文本共用同一条传输路径：{@link #writeNbt} 与 {@link #readNbt} 由
 * {@code SignBlockEntitySyncMixin} 挂接于原版同名方法的末尾，使其随区块数据与方块实体
 * 更新包一并传输。
 * </p>
 * <ul>
 *     <li><b>区块数据</b>——用于重进游戏、新玩家加入、客户端由远处返回时的恢复。</li>
 *     <li><b>方块实体更新包</b>——覆盖运行期间发生的变更，并另发一次定向同步
 *         （{@link org.dfoodexpand.network.ModNetwork#syncSignHanging}）给正在追踪
 *         该方块的玩家。</li>
 * </ul>
 *
 * <h2>接入方式</h2>
 * <p>
 * 数据的读写均通过方块实体进行，两端共用同一套调用：
 * </p>
 * <pre>{@code
 * SignHangingEntry entry = SignHanging.get(blockEntity); // 未悬挂时返回 EMPTY
 * SignHanging.set(blockEntity, entry.with(true, stack)); // 两面皆空时清除悬挂数据
 * }</pre>
 * <p>
 * 其他模组若需将自有物品纳入可悬挂范围，向本模组的 {@code SignHanging} 配置提交一组
 * 物品标识符即可，见 {@link org.dfoodexpand.config.SignHangingContentConfig#DEFAULT}。
 * </p>
 *
 * @see SignHangingEntry
 * @see SignHangingHandler
 */
public final class SignHanging {
    /** 悬挂数据在告示牌 NBT 中占用的键名。 */
    public static final String NBT_KEY = DFoodExpand.MOD_ID + ":hanging";

    /** 悬挂数据的存储载体。声明为非持久化：序列化交由告示牌自身的 NBT 完成。 */
    public static final AttachmentType<SignHangingEntry> HANGING = AttachmentRegistry.create(
            new Identifier(DFoodExpand.MOD_ID, "sign_hanging")
    );

    private SignHanging() {}

    /**
     * 唤醒静态字段初始化，完成存储载体的注册。双端均需调用。
     */
    public static void init() {
    }

    /**
     * 读取一座告示牌挂着的物品。
     *
     * @param blockEntity 目标方块实体
     * @return 悬挂数据，未悬挂时返回 {@link SignHangingEntry#EMPTY}
     */
    public static SignHangingEntry get(BlockEntity blockEntity) {
        SignHangingEntry entry = blockEntity.getAttached(HANGING);
        return entry == null ? SignHangingEntry.EMPTY : entry;
    }

    /**
     * 写入一座告示牌挂着的物品。两面皆空时清除悬挂数据，不留空值。
     * <p>
     * 写入会自动将方块实体标记为脏，调用方无需另行调用 {@code markDirty()}。
     * </p>
     *
     * @param blockEntity 目标方块实体
     * @param entry       新的悬挂数据
     */
    public static void set(BlockEntity blockEntity, SignHangingEntry entry) {
        if (entry.isEmpty()) {
            blockEntity.removeAttached(HANGING);
        } else {
            blockEntity.setAttached(HANGING, entry);
        }
    }

    /**
     * 将悬挂数据写入告示牌的 NBT。由 {@code SignBlockEntitySyncMixin} 在原版
     * {@code writeNbt} 末尾调用。
     *
     * @param blockEntity 目标方块实体
     * @param nbt         待写入的 NBT
     */
    public static void writeNbt(BlockEntity blockEntity, NbtCompound nbt) {
        SignHangingEntry entry = get(blockEntity);

        // 未悬挂时不写键：NBT 中不残留空数据
        if (entry.isEmpty()) {
            return;
        }

        SignHangingEntry.CODEC.encodeStart(NbtOps.INSTANCE, entry)
                .result()
                .ifPresent(encoded -> nbt.put(NBT_KEY, encoded));
    }

    /**
     * 从告示牌的 NBT 读回悬挂数据。由 {@code SignBlockEntitySyncMixin} 在原版
     * {@code readNbt} 末尾调用。
     *
     * @param blockEntity 目标方块实体
     * @param nbt         来源 NBT
     */
    public static void readNbt(BlockEntity blockEntity, NbtCompound nbt) {
        NbtElement encoded = nbt.get(NBT_KEY);

        // 数据缺失表示该告示牌未悬挂物品，保持现状
        if (encoded == null) {
            return;
        }

        // 解析失败视为存档损坏：保留已有数据比清空更安全
        SignHangingEntry.CODEC.parse(NbtOps.INSTANCE, encoded)
                .result()
                .ifPresent(entry -> set(blockEntity, entry));
    }
}
