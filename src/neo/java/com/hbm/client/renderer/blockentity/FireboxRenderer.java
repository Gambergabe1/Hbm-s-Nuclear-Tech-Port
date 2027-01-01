package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.heater.FireboxBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/** Draws a firebox or a heating oven, whose door opens and whose fire glows. */
public final class FireboxRenderer implements BlockEntityRenderer<FireboxBlockEntity> {
    private final boolean slidingDoor;
    private final MachinePart body;
    private final MachinePart door;
    private final MachinePart cold;
    private final MachinePart burning;

    private FireboxRenderer(String name, String coldPart, boolean slidingDoor) {
        this.slidingDoor = slidingDoor;
        body = part(name, "Main");
        door = part(name, "Door");
        cold = part(name, coldPart);
        burning = part(name, "InnerBurning");
    }

    public static FireboxRenderer firebox() {
        return new FireboxRenderer("firebox", "InnerEmpty", false);
    }

    public static FireboxRenderer oven() {
        return new FireboxRenderer("heating_oven", "Inner", true);
    }

    private static MachinePart part(String name, String object) {
        return new MachinePart("machines/" + name, object, name);
    }

    @Override
    public void render(FireboxBlockEntity firebox, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (firebox.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(firebox.getLevel(), firebox.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (firebox.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            case EAST -> 0.0F;
            default -> 90.0F;
        }));
        body.render(poseStack, buffers, light);
        if (firebox.isActive()) {
            burning.render(poseStack, buffers, LightTexture.FULL_BRIGHT);
        } else {
            cold.render(poseStack, buffers, light);
        }
        float angle = firebox.doorAngle(partialTick);
        if (slidingDoor) {
            poseStack.translate(0.0D, 0.0D, angle / FireboxBlockEntity.DOOR_OPEN * 0.75D);
        } else {
            poseStack.translate(1.375D, 0.0D, 0.375D);
            poseStack.mulPose(Axis.YN.rotationDegrees(angle));
            poseStack.translate(-1.375D, 0.0D, -0.375D);
        }
        door.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FireboxBlockEntity firebox) {
        return new AABB(firebox.getBlockPos()).inflate(2.0D, 1.0D, 2.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
