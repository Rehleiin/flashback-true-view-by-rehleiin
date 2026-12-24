package de.rehleiin.flashbacktrueview.mixin.seamlessrowing;

import de.rehleiin.flashbacktrueview.SeamlessRowing;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flashback works out the watched player's hands itself; applied after Flashback so its method is there. */
@Mixin(targets = "net.minecraft.client.player.RemotePlayer", priority = 1500, remap = false)
public abstract class RemotePlayerMixin {
    @Inject(method = "flashback$extractFirstPersonHandsAndItems", at = @At("RETURN"), remap = false, require = 0)
    private void flashbacktrueview$stowHands(float partialTick, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        SeamlessRowing.stowHands(this, state, partialTick);
    }
}
