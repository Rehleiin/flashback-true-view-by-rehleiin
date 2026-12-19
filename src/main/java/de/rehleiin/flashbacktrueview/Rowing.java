package de.rehleiin.flashbacktrueview;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.playback.ReplayServer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

/** Flashback does not keep the oar state of your own boat, so it is recorded and handed back here. */
public final class Rowing {
    private static boolean wasRowing;

    private static volatile boolean received, left, right;
    private static int ticksSinceData = 100;
    private static AbstractBoat driven;

    private Rowing() {}

    /** Recording side: what to write for this tick, or null when not steering a boat. */
    public static boolean[] current() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof AbstractBoat boat
                && boat.getControllingPassenger() == mc.player) {
            boolean l = boat.getPaddleState(0), r = boat.getPaddleState(1);
            wasRowing = true;
            return new boolean[]{l, r};
        }
        if (wasRowing) {
            wasRowing = false;
            return new boolean[]{false, false};
        }
        return null;
    }

    /** Replay server thread. */
    static void receive(boolean l, boolean r) {
        left = l;
        right = r;
        received = true;
    }

    /** Client tick: puts the recorded oar state back onto the boat the recording player sits in. */
    public static void clientTick() {
        if (!Flashback.isInReplay()) {
            driven = null;
            received = false;
            ticksSinceData = 100;
            return;
        }
        if (received) {
            received = false;
            ticksSinceData = 0;
        } else if (ticksSinceData < 100) {
            ticksSinceData++;
        }
        Minecraft mc = Minecraft.getInstance();
        ReplayServer server = Flashback.getReplayServer();
        if (mc.level == null || server == null) return;
        Entity recorder = mc.level.getEntity(server.getLocalPlayerId());
        AbstractBoat boat = recorder != null && recorder.getVehicle() instanceof AbstractBoat b ? b : null;
        if (driven != null && driven != boat) {
            driven.setPaddleState(false, false);
            driven = null;
        }
        if (boat == null) return;
        if (ticksSinceData <= 2) {
            boat.setPaddleState(left, right);
            driven = boat;
        } else if (driven == boat) {
            boat.setPaddleState(false, false);
            driven = null;
        }
    }
}
