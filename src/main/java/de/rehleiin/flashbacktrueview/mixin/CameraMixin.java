package de.rehleiin.flashbacktrueview.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.visuals.AccurateEntityPositionHandler;
import de.rehleiin.flashbacktrueview.TrueViewState;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.Camera", priority = 2000, remap = false)
public abstract class CameraMixin {
    @Shadow(remap = false) protected abstract void setRotation(float yRot, float xRot);
    @Shadow(remap = false) public abstract Entity entity();
    @Shadow(remap = false) public abstract boolean isDetached();

    @Inject(method = "update(Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), remap = false, require = 1)
    private void flashbacktrueview$perspective(DeltaTracker delta, CallbackInfo ci) {
        TrueViewState.updateCameraType();
    }

    /** Flashback points the replay camera where the player looked, even in front view. Turn it back around. */
    @Inject(method = "update(Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"), remap = false, require = 1)
    private void flashbacktrueview$fixFrontView(DeltaTracker delta, CallbackInfo ci) {
        if (!Flashback.isInReplay() || !this.isDetached()) return;
        CameraType type = Minecraft.getInstance().options.getCameraType();
        if (type == null || !type.isMirrored()) return;
        Entity entity = this.entity();
        if (entity == null) return;
        Vector2f rotation = AccurateEntityPositionHandler.getAccurateRotation(entity, delta.getGameTimeDeltaPartialTick(false));
        if (rotation == null) return;
        this.setRotation(rotation.y + 180f, -rotation.x);
    }

    @WrapMethod(method = "calculateFov(F)F", remap = false, require = 1)
    private float flashbacktrueview$fov(float partialTick, Operation<Float> original) {
        float fov = original.call(partialTick);
        TrueViewState.lastPartialTick = partialTick;
        if (Flashback.isInReplay()) {
            return fov * TrueViewState.fovRatio(partialTick);
        }
        Minecraft mc = Minecraft.getInstance();
        Integer base = mc.options.fov().get();
        if (base != null && base > 0) TrueViewState.liveFovRatio = fov / base.floatValue();
        return fov;
    }
}
