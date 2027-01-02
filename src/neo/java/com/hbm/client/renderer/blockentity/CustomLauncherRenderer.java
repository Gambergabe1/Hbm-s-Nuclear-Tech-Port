package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.CustomLauncherBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.projectile.MissileRenderer;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** The large launch pad has a tower that is as tall as the missile and holds on to it. */
public final class CustomLauncherRenderer implements BlockEntityRenderer<CustomLauncherBlockEntity> {
    private static final MachinePart COMPACT = part("compact_launcher", "compact_launcher");
    private static final MachinePart TABLE = part("launch_table/launch_table_base", "launch_table");
    private static final MachinePart SMALL_PAD = part("launch_table/launch_table_small_pad", "launch_table_small_pad");
    private static final MachinePart LARGE_PAD = part("launch_table/launch_table_large_pad", "launch_table_large_pad");
    private static final Tower SMALL_TOWER = new Tower("small", 2.5F);
    private static final Tower LARGE_TOWER = new Tower("large", 3.5F);
    /** How tall the tower is without a missile. */
    private static final int TOWER_HEIGHT = 10;
    /** Where the tower holds on to the missile, as a fraction of its height. */
    private static final float CONNECTOR_HEIGHT = 0.75F;
    private static final float COMPACT_MISSILE_Y = 1.0625F;
    private static final float TABLE_MISSILE_Y = 2.0625F;
    private static final double RENDER_HEIGHT = 24.0D;

    /** One metre of the tower: below the connector, with the connector, and above it. */
    private record Tower(MachinePart base, MachinePart connector, MachinePart top, float z) {
        private Tower(String size, float z) {
            this(
                part("launch_table/launch_table_" + size + "_scaffold_base", "launch_table_" + size + "_scaffold_base"),
                part("launch_table/launch_table_" + size + "_scaffold_connector", "launch_table_" + size + "_scaffold_connector"),
                part("launch_table/launch_table_" + size + "_scaffold_empty", "launch_table_" + size + "_scaffold_base"),
                z
            );
        }
    }

    public CustomLauncherRenderer(BlockEntityRendererProvider.Context context) {
    }

    static MachinePart part(String model, String texture) {
        return new MachinePart(ObjModel.location(model), null, RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missile_parts/" + texture + ".png")));
    }

    @Override
    public void render(CustomLauncherBlockEntity launcher, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (launcher.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(launcher.getLevel(), launcher.getBlockPos().above());
        MissileAssembly missile = CustomLauncherBlockEntity.fittingParts(launcher.shownMissile(), launcher.padSize()) == null
            ? null : MissileAssembly.of(launcher.shownMissile());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        if (launcher.isAdjustable()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(switch (launcher.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
                case WEST -> 90.0F;
                case SOUTH -> 180.0F;
                case EAST -> 270.0F;
                default -> 0.0F;
            }));
            TABLE.render(poseStack, buffers, light);
            (launcher.padSize() == MissilePart.Size.LARGE ? LARGE_PAD : SMALL_PAD).render(poseStack, buffers, light);
            renderTower(launcher.padSize() == MissilePart.Size.SMALL ? SMALL_TOWER : LARGE_TOWER, missile, poseStack, buffers, light);
            poseStack.translate(0.0F, TABLE_MISSILE_Y, 0.0F);
        } else {
            COMPACT.render(poseStack, buffers, light);
            poseStack.translate(0.0F, COMPACT_MISSILE_Y, 0.0F);
        }
        if (missile != null) {
            MissileRenderer.renderModels(missile.models(), poseStack, buffers, light);
        }
        poseStack.popPose();
    }

    private static void renderTower(Tower tower, MissileAssembly missile, PoseStack poseStack, MultiBufferSource buffers, int light) {
        int height = missile == null ? TOWER_HEIGHT : (int) missile.height();
        int connector = (int) (height * CONNECTOR_HEIGHT);
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, tower.z());
        for (int y = 0; y <= height; y++) {
            MachinePart part = y > connector ? tower.top() : y == connector && missile != null ? tower.connector() : tower.base();
            part.render(poseStack, buffers, light);
            poseStack.translate(0.0F, 1.0F, 0.0F);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(CustomLauncherBlockEntity launcher) {
        return launcher.getBlockState().getBlock() instanceof AbstractMultiblockMachineBlock block
            ? block.boundsInWorld(launcher.getBlockState(), launcher.getBlockPos()).expandTowards(0.0D, RENDER_HEIGHT, 0.0D)
            : new AABB(launcher.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
