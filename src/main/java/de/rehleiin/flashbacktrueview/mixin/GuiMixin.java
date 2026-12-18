package de.rehleiin.flashbacktrueview.mixin;

import de.rehleiin.flashbacktrueview.TrueViewState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.client.gui.Gui", remap = false)
public abstract class GuiMixin {
    @ModifyVariable(method = "extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V", at = @At("STORE"), ordinal = 0, remap = false, require = 1)
    private GuiGraphicsExtractor flashbacktrueview$bars(GuiGraphicsExtractor graphics) {
        float percent = TrueViewState.barsPercent();
        if (percent > 0.0001f) {
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();
            int bar = Math.round(h * percent / 100f);
            if (bar > 0) {
                graphics.fill(0, 0, w, bar, 0xFF000000);
                graphics.fill(0, h - bar, w, h, 0xFF000000);
            }
        }
        return graphics;
    }
}
