package de.rehleiin.flashbacktrueview.mixin;

import com.moulberry.flashback.Flashback;
import de.rehleiin.flashbacktrueview.TrueViewConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps Xaero's minimap and info display out of exported videos. */
@Mixin(targets = "xaero.hud.render.HudRenderer", remap = false)
public abstract class XaeroHudMixin {
    @Inject(method = "render(Lxaero/hud/Hud;Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void flashbacktrueview$hideOnExport(CallbackInfo ci) {
        if (TrueViewConfig.hideMinimap() && Flashback.isExporting()) ci.cancel();
    }
}
