package de.rehleiin.flashbacktrueview.mixin;

import de.rehleiin.flashbacktrueview.Rowing;
import de.rehleiin.flashbacktrueview.TrueViewState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.Minecraft", remap = false)
public abstract class MinecraftMixin {
    @Inject(method = "tick()V", at = @At("HEAD"), remap = false, require = 1)
    private void flashbacktrueview$tick(CallbackInfo ci) {
        TrueViewState.clientTick();
        Rowing.clientTick();
    }
}
