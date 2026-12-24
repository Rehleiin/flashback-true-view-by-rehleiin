package de.rehleiin.flashbacktrueview.mixin.seamlessrowing;

import de.rehleiin.flashbacktrueview.SeamlessRowing;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Treats the player watched from inside in a replay like the player at the keyboard. */
@Mixin(targets = "io.github.derkottersberg.seamlessrowing.client.RowingClient", remap = false)
public abstract class RowingClientMixin {
    @ModifyVariable(method = "capture", at = @At("HEAD"), argsOnly = true, remap = false, require = 0)
    private static boolean flashbacktrueview$firstPerson(boolean firstPerson, AbstractClientPlayer player) {
        return firstPerson || (player != null && player == SeamlessRowing.watchedRower());
    }

    @Inject(method = "firstPersonState", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void flashbacktrueview$hands(AbstractBoat boat, float partialTick, CallbackInfoReturnable<AvatarRenderState> cir) {
        AvatarRenderState hands = SeamlessRowing.hands(boat, partialTick);
        if (hands != null) cir.setReturnValue(hands);
    }
}
