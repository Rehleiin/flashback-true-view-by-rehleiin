package de.rehleiin.flashbacktrueview;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.playback.ReplayServer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;

/** Holds what was recorded and what is currently being played back. */
public final class TrueViewState {
    // recording side
    public static volatile float liveFovRatio = 1f;

    // playback side
    private static volatile boolean pending;
    private static volatile float pendingRatio = 1f, pendingBars = 0f;
    private static volatile int pendingCamera = 0;

    private static boolean hasData;
    private static float prevRatio = 1f, curRatio = 1f, prevBars = 0f, curBars = 0f;
    private static int camera = 0;

    private static CameraType savedCameraType;

    private static long clientTicks;
    private static final long[] recentSwings = new long[4];
    private static int swingIndex;
    private static boolean mirroring;
    public static float lastPartialTick;

    private TrueViewState() {}

    /** Called from the replay server thread when our action is played. */
    public static void receive(float ratio, float bars, int cameraIndex) {
        pendingRatio = ratio;
        pendingBars = bars;
        pendingCamera = cameraIndex;
        pending = true;
    }

    /** Called at the start of every client tick. */
    public static void clientTick() {
        clientTicks++;
        if (!Flashback.isInReplay()) {
            if (hasData) reset();
            return;
        }
        prevRatio = curRatio;
        prevBars = curBars;
        if (pending) {
            pending = false;
            if (!hasData) { prevRatio = pendingRatio; prevBars = pendingBars; }
            curRatio = pendingRatio;
            curBars = pendingBars;
            camera = pendingCamera;
            hasData = true;
        }
    }

    private static void reset() {
        restoreCameraType();
        hasData = false;
        pending = false;
        prevRatio = curRatio = 1f;
        prevBars = curBars = 0f;
        camera = 0;
    }

    /** True while the replay camera follows the player who recorded the replay. */
    public static boolean followingRecorder() {
        if (!hasData || !Flashback.isInReplay()) return false;
        AbstractClientPlayer spectating = Flashback.getSpectatingPlayer();
        if (spectating == null) return false;
        ReplayServer server = Flashback.getReplayServer();
        return server == null || spectating.getId() == server.getLocalPlayerId();
    }

    public static float fovRatio(float partialTick) {
        if (!TrueViewConfig.zoom() || !followingRecorder()) return 1f;
        return prevRatio + (curRatio - prevRatio) * clamp01(partialTick);
    }

    public static float barsPercent() {
        if (!TrueViewConfig.zoom() || !followingRecorder()) return 0f;
        return prevBars + (curBars - prevBars) * clamp01(lastPartialTick);
    }

    /** Applies the recorded perspective, or gives the viewer's own back. */
    public static void updateCameraType() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        if (TrueViewConfig.perspective() && followingRecorder()) {
            CameraType[] types = CameraType.values();
            CameraType wanted = types[Math.max(0, Math.min(types.length - 1, camera))];
            if (savedCameraType == null) savedCameraType = mc.options.getCameraType();
            if (mc.options.getCameraType() != wanted) mc.options.setCameraType(wanted);
        } else {
            restoreCameraType();
        }
    }

    private static void restoreCameraType() {
        if (savedCameraType == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null) mc.options.setCameraType(savedCameraType);
        savedCameraType = null;
    }

    /** True while the first-person replay view follows the recording player and hand animations should be shared. */
    public static boolean shareHandAnimations() {
        if (!TrueViewConfig.handAnimations() || !followingRecorder()) return false;
        Minecraft mc = Minecraft.getInstance();
        CameraType type = mc.options.getCameraType();
        return type != null && type.isFirstPerson();
    }

    /** Called when an entity swings; hands the swing on to the viewer so first-person animations see it. */
    public static void onSwing(Entity entity, InteractionHand hand, SwingAnimation animation, boolean flag) {
        if (mirroring || !shareHandAnimations()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || entity == mc.player || entity != Flashback.getSpectatingPlayer()) return;
        recentSwings[swingIndex] = clientTicks;
        swingIndex = (swingIndex + 1) % recentSwings.length;
        mirroring = true;
        try {
            mc.player.swing(hand, animation, flag);
        } finally {
            mirroring = false;
        }
    }

    /**
     * While the replay viewer looks through the recording player's eyes, questions about
     * "what is the viewer holding/using" are answered for the recording player instead.
     */
    public static LivingEntity handSource(Object entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || entity != mc.player || mirroring) return null;
        if (!shareHandAnimations()) return null;
        AbstractClientPlayer spectating = Flashback.getSpectatingPlayer();
        return spectating == entity ? null : spectating;
    }

    /** The recording player counts as mining while swings keep coming in close succession. */
    public static boolean recorderMining() {
        int recent = 0;
        long newest = Long.MIN_VALUE;
        for (long t : recentSwings) {
            if (t > 0 && clientTicks - t <= 16) recent++;
            if (t > newest) newest = t;
        }
        return recent >= 2 && clientTicks - newest <= 8;
    }

    private static float clamp01(float f) { return f < 0f ? 0f : (f > 1f ? 1f : f); }
}
