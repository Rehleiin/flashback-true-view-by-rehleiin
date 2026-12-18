package de.rehleiin.flashbacktrueview;

import com.moulberry.flashback.action.Action;
import com.moulberry.flashback.io.ReplayWriter;
import com.moulberry.flashback.playback.ReplayServer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

/** One entry per recorded tick: FOV ratio, letterbox amount and perspective. */
public final class TrueViewAction implements Action {
    public static final TrueViewAction INSTANCE = new TrueViewAction();
    private static final Identifier NAME = Identifier.fromNamespaceAndPath("flashback_true_view", "action/true_view_optional");
    private static final int VERSION = 1;

    private TrueViewAction() {}

    @Override
    public Identifier name() { return NAME; }

    @Override
    public void handle(ReplayServer server, RegistryFriendlyByteBuf buf) {
        int version = buf.readByte();
        if (version < 1) return;
        float ratio = buf.readFloat();
        float bars = buf.readFloat();
        int camera = buf.readByte();
        if (!(ratio > 0.01f && ratio < 10f)) ratio = 1f;
        if (!(bars >= 0f && bars <= 50f)) bars = 0f;
        TrueViewState.receive(ratio, bars, camera);
    }

    public static void write(ReplayWriter writer, float ratio, float bars, int camera) {
        writer.startAction(INSTANCE);
        RegistryFriendlyByteBuf buf = writer.friendlyByteBuf();
        buf.writeByte(VERSION);
        buf.writeFloat(ratio);
        buf.writeFloat(bars);
        buf.writeByte(camera);
        writer.finishAction(INSTANCE);
    }
}
