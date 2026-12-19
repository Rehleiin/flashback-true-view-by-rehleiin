package de.rehleiin.flashbacktrueview.mixin;

import com.moulberry.flashback.record.Recorder;
import de.rehleiin.flashbacktrueview.BoatAction;
import de.rehleiin.flashbacktrueview.Rowing;
import de.rehleiin.flashbacktrueview.TrueViewAction;
import de.rehleiin.flashbacktrueview.TrueViewState;
import de.rehleiin.flashbacktrueview.ZoomBars;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.moulberry.flashback.record.Recorder", remap = false)
public abstract class RecorderMixin {
    @Inject(method = "endTick(Z)V",
        at = @At(value = "INVOKE", target = "Lcom/moulberry/flashback/record/Recorder;writeLocalData()V"),
        remap = false, require = 1)
    private void flashbacktrueview$writeView(boolean close, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        CameraType type = mc.options.getCameraType();
        final int camera = type == null ? 0 : type.ordinal();
        final float ratio = TrueViewState.liveFovRatio;
        final float bars = ZoomBars.current();
        final boolean[] oars = Rowing.current();
        ((Recorder) (Object) this).submitCustomTask(writer -> {
            TrueViewAction.write(writer, ratio, bars, camera);
            if (oars != null) BoatAction.write(writer, oars[0], oars[1]);
        });
    }
}
