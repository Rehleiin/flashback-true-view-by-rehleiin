package de.rehleiin.flashbacktrueview.mixin;

import de.rehleiin.flashbacktrueview.TrueViewState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In a replay, "is the player mining?" answers for the recorded player instead of the viewer. */
@Mixin(targets = "net.minecraft.client.multiplayer.MultiPlayerGameMode", remap = false)
public abstract class GameModeMixin {
    @Inject(method = "isDestroying()Z", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$recorderMining(CallbackInfoReturnable<Boolean> cir) {
        if (TrueViewState.shareHandAnimations()) cir.setReturnValue(TrueViewState.recorderMining());
    }
}
