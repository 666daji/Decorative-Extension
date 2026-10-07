package org.dfoodexpand.client.render.block;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.block.EggCartonBlock;
import org.dfoodexpand.block.entity.EggCartonBlockEntity;
import org.dfoodexpand.client.config.ClientConfigs;
import org.dfoodexpand.client.config.EggCartonRenderConfig.DirectionOffsets;
import org.dfoodexpand.client.config.EggCartonRenderConfig.Placement;
import org.dfoodexpand.client.config.EggCartonRenderConfig.SlotOffsets;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * 鸡蛋盒内容的客户端绘制。
 * <p>
 * 盒子打开时逐格绘制盒中物品。每个物品的落点由摆放参数决定：先按容器朝向把盒内的 4×4
 * 网格换算到世界坐标，再叠加该物品的整体偏移与所属槽位组的局部偏移。各物品的摆放参数见
 * {@link org.dfoodexpand.client.config.EggCartonRenderConfig}。
 * </p>
 */
public class EggCartonBlockEntityRenderer implements BlockEntityRenderer<EggCartonBlockEntity> {
    /** 渲染逐帧执行，用它保证同一个缺失模型只告警一次。 */
    private static final Set<Identifier> WARNED_MISSING_MODELS = new HashSet<>();

    private final BlockRenderManager blockRenderer;
    private final BakedModelManager modelManager;

    public EggCartonBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.blockRenderer = context.getRenderManager();
        this.modelManager = context.getRenderManager().getModels().getModelManager();
    }

    @Override
    public void render(EggCartonBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        if (!entity.getCachedState().get(EggCartonBlock.OPEN)) {
            return;
        }

        BlockState blockState = entity.getCachedState();
        Direction facing = blockState.get(EggCartonBlock.FACING);

        // 局部方向向量
        float ux, uz, vx, vz;
        switch (facing) {
            case NORTH: ux = 1; uz = 0; vx = 0; vz = -1; break;
            case SOUTH: ux = -1; uz = 0; vx = 0; vz = 1; break;
            case WEST:  ux = 0; uz = -1; vx = -1; vz = 0; break;
            case EAST:  ux = 0; uz = 1; vx = 1; vz = 0; break;
            default: return;
        }

        for (int i = 0; i < entity.size(); i++) {
            ItemStack stack = entity.getStack(i);
            if (stack.isEmpty()) continue;

            Placement config = ClientConfigs.eggCartonRender().renderFor(stack.getItem());
            int grid = config.grid();
            float scale = config.scale();
            float heightOffset = config.heightOffset();

            // 全局偏移
            DirectionOffsets offsets = switch (facing) {
                case NORTH -> config.north();
                case SOUTH -> config.south();
                case WEST -> config.west();
                case EAST -> config.east();
                default -> new DirectionOffsets(0, 0);
            };
            float globalX = offsets.x();
            float globalZ = offsets.z();

            // 基础网格坐标
            int gx, gz;
            switch (facing) {
                case SOUTH:
                    if (i < 4) { gx = 3 - i; gz = 0; }
                    else { gx = 7 - i; gz = 1; }
                    break;
                case NORTH:
                    if (i < 4) { gx = i; gz = 3; }
                    else { gx = i - 4; gz = 2; }
                    break;
                case EAST:
                    if (i < 4) { gx = 0; gz = i; }
                    else { gx = 1; gz = i - 4; }
                    break;
                case WEST:
                    if (i < 4) { gx = 3; gz = 3 - i; }
                    else { gx = 2; gz = 7 - i; }
                    break;
                default: continue;
            }

            // 槽位组的局部偏移，间距用于拉开前后两排
            SlotOffsets group = config.group(i);
            float du = group.u();
            float dv = group.v();
            float gapSign = (i < 4) ? group.gap() * 0.5f : -group.gap() * 0.5f;

            // 计算世界偏移
            float dx = globalX + du * ux + (dv + gapSign) * vx;
            float dz = globalZ + du * uz + (dv + gapSign) * vz;

            // 根据配置的网格计算基础位置
            float x = (gx + 0.5f) / grid + dx;
            float z = (gz + 0.5f) / grid + dz;

            matrices.push();
            matrices.translate(x, heightOffset, z);
            matrices.scale(scale, scale, scale);

            BlockState renderState = DFoodUtils.getBlockStateFromItem(stack.getItem());
            if (renderState != null) {
                RenderLayer renderLayer = RenderLayers.getBlockLayer(renderState);
                Optional<Identifier> customModel = config.customModel();

                if (customModel.isPresent()) {
                    // 专用模型：不按方块的一格摆放，改用完整模型渲染
                    BakedModel model = modelManager.getModel(customModel.get());
                    if (model == null) {
                        // 专用模型只通过 ModModelLoader 预载获得，不随资源包自动烘焙；预载失败时它不在模型表内，
                        // 若继续交给渲染器会直接抛异常
                        if (WARNED_MISSING_MODELS.add(customModel.get())) {
                            DFoodExpand.LOGGER.warn("鸡蛋盒的专用模型 {} 未加载，已跳过绘制", customModel.get());
                        }
                    } else {
                        blockRenderer.getModelRenderer().render(entity.getWorld(), model,
                                renderState, entity.getPos(), matrices, vertexConsumers.getBuffer(renderLayer),
                                false, Random.create(), renderState.getRenderingSeed(entity.getPos()), OverlayTexture.DEFAULT_UV);
                    }
                } else {
                    blockRenderer.renderBlock(renderState, entity.getPos(), entity.getWorld(),
                            matrices, vertexConsumers.getBuffer(renderLayer), false, Random.create());
                }
            }

            matrices.pop();
        }
    }
}
