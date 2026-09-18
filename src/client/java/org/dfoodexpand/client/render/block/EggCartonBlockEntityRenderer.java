package org.dfoodexpand.client.render.block;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.dfood.util.DFoodUtils;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.block.EggCartonBlock;
import org.dfoodexpand.block.entity.EggCartonBlockEntity;

import java.util.HashMap;
import java.util.Map;

public class EggCartonBlockEntityRenderer implements BlockEntityRenderer<EggCartonBlockEntity> {
    private static final Map<Item, EggCartonItemRenderConfig> CONFIG_MAP = new HashMap<>();

    public static final Identifier TURTLE_EGG_MODEL = new Identifier(DFoodExpand.MOD_ID, "block/" + Items.TURTLE_EGG);

    private final BlockRenderManager blockRenderer;
    private final BakedModelManager modelManager;

    public EggCartonBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.blockRenderer = context.getRenderManager();
        this.modelManager = context.getRenderManager().getModels().getModelManager();
    }

    public static EggCartonItemRenderConfig getConfig(Item item) {
//        return EggCartonItemRenderConfig.buildDebugConfig();
        return CONFIG_MAP.getOrDefault(item, EggCartonItemRenderConfig.DEFAULT);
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

            // 获取该物品的渲染配置
            EggCartonItemRenderConfig config = getConfig(stack.getItem());
            int grid = config.grid;
            float scale = config.scale;
            float heightOffset = config.heightOffset;

            // 全局偏移
            float globalX, globalZ;
            globalZ = switch (facing) {
                case NORTH -> {
                    globalX = config.northOffsetX;
                    yield config.northOffsetZ;
                }
                case SOUTH -> {
                    globalX = config.southOffsetX;
                    yield config.southOffsetZ;
                }
                case WEST -> {
                    globalX = config.westOffsetX;
                    yield config.westOffsetZ;
                }
                case EAST -> {
                    globalX = config.eastOffsetX;
                    yield config.eastOffsetZ;
                }
                default -> {
                    globalX = 0;
                    yield 0;
                }
            };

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

            // 获取组偏移
            float du, dv, gap;
            switch (i % 4) {
                case 0: du = config.group0U; dv = config.group0V; gap = config.group0Gap; break;
                case 1: du = config.group1U; dv = config.group1V; gap = config.group1Gap; break;
                case 2: du = config.group2U; dv = config.group2V; gap = config.group2Gap; break;
                case 3: du = config.group3U; dv = config.group3V; gap = config.group3Gap; break;
                default: du = 0; dv = 0; gap = 0;
            }
            float gapSign = (i < 4) ? gap * 0.5f : -gap * 0.5f;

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
            if (renderState != null && !stack.isOf(Items.TURTLE_EGG)) {
                RenderLayer renderLayer = RenderLayers.getBlockLayer(renderState);
                blockRenderer.renderBlock(renderState, entity.getPos(), entity.getWorld(),
                        matrices, vertexConsumers.getBuffer(renderLayer), false, Random.create());
            } else if (renderState != null && stack.isOf(Items.TURTLE_EGG)) {
                // 海龟蛋需要特殊处理
                RenderLayer renderLayer = RenderLayers.getBlockLayer(renderState);
                blockRenderer.getModelRenderer().render(entity.getWorld(), modelManager.getModel(TURTLE_EGG_MODEL),
                        renderState, entity.getPos(), matrices, vertexConsumers.getBuffer(renderLayer),
                        false, Random.create(), renderState.getRenderingSeed(entity.getPos()), OverlayTexture.DEFAULT_UV);
            }

            matrices.pop();
        }
    }

    /**
     * 物品渲染偏移配置。
     *
     * @param northOffsetX 各朝向全局偏移（世界坐标）
     * @param group0U      局部偏移（U 长边，V 短边）
     */
    public record EggCartonItemRenderConfig(
            int grid, float scale, float heightOffset, float northOffsetX,
            float northOffsetZ, float southOffsetX, float southOffsetZ,
            float westOffsetX, float westOffsetZ, float eastOffsetX, float eastOffsetZ,
            float group0U, float group0V, float group0Gap, float group1U, float group1V,
            float group1Gap, float group2U, float group2V, float group2Gap,
            float group3U, float group3V, float group3Gap) {

        // 默认配置
        public static final EggCartonItemRenderConfig DEFAULT = new EggCartonItemRenderConfig(
                4, 1.0f, 0.02f,
                -0.53f, -0.48f,
                -0.5f, -0.5f,
                -0.5f, -0.47f,
                -0.52f, -0.5f,
                0.02f, 0.01f, 0.025f,
                0.025f, 0.01f, 0.025f,
                0.0f, 0.01f, 0.025f,
                0.0f, 0.01f, 0.025f
        );

        public static int DEBUG_GRID = 4;
        public static float DEBUG_SCALE = 1.0f;
        public static float DEBUG_HEIGHT_OFFSET = 0.02f;

        // 各朝向全局偏移
        public static float DEBUG_NORTH_OFFSET_X = -0.5f;
        public static float DEBUG_NORTH_OFFSET_Z = -0.5f;
        public static float DEBUG_SOUTH_OFFSET_X = -0.48f;
        public static float DEBUG_SOUTH_OFFSET_Z = -0.52f;
        public static float DEBUG_WEST_OFFSET_X = -0.47f;
        public static float DEBUG_WEST_OFFSET_Z = -0.5f;
        public static float DEBUG_EAST_OFFSET_X = -0.5f;
        public static float DEBUG_EAST_OFFSET_Z = -0.52f;

        // 组偏移
        public static float DEBUG_GROUP0_U = 0.02f;
        public static float DEBUG_GROUP0_V = 0.01f;
        public static float DEBUG_GROUP0_GAP = 0.025f;

        public static float DEBUG_GROUP1_U = 0.025f;
        public static float DEBUG_GROUP1_V = 0.01f;
        public static float DEBUG_GROUP1_GAP = 0.025f;

        public static float DEBUG_GROUP2_U = 0.0f;
        public static float DEBUG_GROUP2_V = 0.01f;
        public static float DEBUG_GROUP2_GAP = 0.025f;

        public static float DEBUG_GROUP3_U = 0.0f;
        public static float DEBUG_GROUP3_V = 0.01f;
        public static float DEBUG_GROUP3_GAP = 0.025f;

        /** 根据当前调试变量动态构建 EggCartonItemRenderConfig */
        private static EggCartonItemRenderConfig buildDebugConfig() {
            return new EggCartonItemRenderConfig(
                    DEBUG_GRID, DEBUG_SCALE, DEBUG_HEIGHT_OFFSET,
                    DEBUG_NORTH_OFFSET_X, DEBUG_NORTH_OFFSET_Z,
                    DEBUG_SOUTH_OFFSET_X, DEBUG_SOUTH_OFFSET_Z,
                    DEBUG_WEST_OFFSET_X, DEBUG_WEST_OFFSET_Z,
                    DEBUG_EAST_OFFSET_X, DEBUG_EAST_OFFSET_Z,
                    DEBUG_GROUP0_U, DEBUG_GROUP0_V, DEBUG_GROUP0_GAP,
                    DEBUG_GROUP1_U, DEBUG_GROUP1_V, DEBUG_GROUP1_GAP,
                    DEBUG_GROUP2_U, DEBUG_GROUP2_V, DEBUG_GROUP2_GAP,
                    DEBUG_GROUP3_U, DEBUG_GROUP3_V, DEBUG_GROUP3_GAP
            );
        }
    }

    static {
        // 鸡蛋
        CONFIG_MAP.put(Items.EGG, EggCartonItemRenderConfig.DEFAULT);

        // 海龟蛋
        CONFIG_MAP.put(Items.TURTLE_EGG, new EggCartonItemRenderConfig(
                4, 1.0f, 0.02f,
                -0.5f, -0.5f,
                -0.48f, -0.52f,
                -0.47f, -0.5f,
                -0.5f, -0.52f,
                0.02f, 0.01f, 0.025f,
                0.025f, 0.01f, 0.025f,
                0.0f, 0.01f, 0.025f,
                0.0f, 0.01f, 0.025f
        ));
    }
}