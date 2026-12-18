package de.rehleiin.flashbacktrueview.mixin;

import de.rehleiin.flashbacktrueview.TrueViewState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** LocalPlayer answers "using an item?" itself, so it needs the same treatment. */
@Mixin(targets = "net.minecraft.client.player.LocalPlayer", remap = false)
public abstract class LocalPlayerMixin {
    @Inject(method = "isUsingItem()Z", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$usingItem(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.isUsingItem());
    }

    @Inject(method = "getUsedItemHand()Lnet/minecraft/world/InteractionHand;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$usedHand(CallbackInfoReturnable<InteractionHand> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getUsedItemHand());
    }
}
