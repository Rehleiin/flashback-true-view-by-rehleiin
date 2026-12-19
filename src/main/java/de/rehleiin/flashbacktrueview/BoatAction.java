package de.rehleiin.flashbacktrueview;

import com.moulberry.flashback.action.Action;
import com.moulberry.flashback.io.ReplayWriter;
import com.moulberry.flashback.playback.ReplayServer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

/** Which oars the recording player was pulling, recorded every tick while steering a boat. */
public final class BoatAction implements Action {
    public static final BoatAction INSTANCE = new BoatAction();
    private static final Identifier NAME = Identifier.fromNamespaceAndPath("flashback_true_view", "action/boat_optional");

    private BoatAction() {}

    @Override
    public Identifier name() { return NAME; }

    @Override
    public void handle(ReplayServer server, RegistryFriendlyByteBuf buf) {
        int flags = buf.readByte();
        Rowing.receive((flags & 1) != 0, (flags & 2) != 0);
    }

    public static void write(ReplayWriter writer, boolean left, boolean right) {
        writer.startAction(INSTANCE);
        RegistryFriendlyByteBuf buf = writer.friendlyByteBuf();
        buf.writeByte((left ? 1 : 0) | (right ? 2 : 0));
        writer.finishAction(INSTANCE);
    }
}
