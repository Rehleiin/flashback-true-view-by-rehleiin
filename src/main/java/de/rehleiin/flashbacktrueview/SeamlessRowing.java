package de.rehleiin.flashbacktrueview;

import com.moulberry.flashback.Flashback;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Seamless Rowing draws first-person hands on the oars only for the player at the keyboard. In a replay that is
 * the invisible viewer, so it is pointed at the player being watched here. All drawing stays with Seamless Rowing.
 * It is optional and reached by reflection; if a future version looks different, this simply switches itself off.
 */
public final class SeamlessRowing {
    private static final Logger LOGGER = LoggerFactory.getLogger("Flashback True View");
    private static final String PACKAGE = "io.github.derkottersberg.seamlessrowing.client.";

    private static boolean looked, usable;
    private static Method capture, owns, setPose, setHandsOnly, setOwnership;

    private SeamlessRowing() {}

    /** The player whose eyes the replay looks through while steering a boat, or null. */
    public static AbstractClientPlayer watchedRower() {
        if (!Flashback.isInReplay() || !TrueViewConfig.handAnimations()) return null;
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson()) return null;
        AbstractClientPlayer watched = Flashback.getSpectatingPlayer();
        if (watched == null || watched == mc.player || mc.getCameraEntity() != watched) return null;
        return watched.getVehicle() instanceof AbstractBoat boat && boat.getControllingPassenger() == watched ? watched : null;
    }

    /** The arms to draw on the oars of this boat, or null when it is not the boat being watched from inside. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static AvatarRenderState hands(AbstractBoat boat, float partialTick) {
        AbstractClientPlayer rower = watchedRower();
        if (rower == null || rower.getVehicle() != boat || !available()) return null;
        try {
            Object pose = capture.invoke(null, rower, partialTick, true);
            if (pose == null || !(owns(pose, true) || owns(pose, false))) return null;
            AvatarRenderer renderer = (AvatarRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(rower);
            AvatarRenderState state = (AvatarRenderState) renderer.createRenderState();
            renderer.extractRenderState(rower, state, partialTick);
            setPose.invoke(state, pose);
            setHandsOnly.invoke(state, true);
            // Only the arms are wanted, nothing that is worn or stuck elsewhere on the body.
            state.nameTag = null;
            state.scoreText = null;
            state.displayFireAnimation = false;
            state.showCape = false;
            state.parrotOnLeftShoulder = null;
            state.parrotOnRightShoulder = null;
            state.arrowCount = 0;
            state.stingerCount = 0;
            state.headEquipment = ItemStack.EMPTY;
            state.heldOnHead.clear();
            state.legsEquipment = ItemStack.EMPTY;
            state.feetEquipment = ItemStack.EMPTY;
            return state;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            giveUp(e);
            return null;
        }
    }

    /** Puts the normal hand (and the item in it) away while that hand is on an oar. */
    public static void stowHands(Object player, Object handsState, float partialTick) {
        AbstractClientPlayer rower = watchedRower();
        if (!available()) return;
        try {
            Object pose = rower == null || rower != player ? null : capture.invoke(null, rower, partialTick, true);
            boolean leftHanded = pose != null && rower.getMainArm() == HumanoidArm.LEFT;
            setOwnership.invoke(handsState, pose != null && owns(pose, leftHanded), pose != null && owns(pose, !leftHanded));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            giveUp(e);
        }
    }

    private static boolean owns(Object pose, boolean left) throws ReflectiveOperationException {
        return (boolean) owns.invoke(pose, left);
    }

    private static boolean available() {
        if (looked) return usable;
        looked = true;
        try {
            Class<?> pose = Class.forName(PACKAGE + "RowingPose");
            Class<?> avatar = Class.forName(PACKAGE + "RowingState");
            capture = Class.forName(PACKAGE + "RowingClient").getMethod("capture", AbstractClientPlayer.class, float.class, boolean.class);
            owns = pose.getMethod("owns", boolean.class);
            setPose = avatar.getMethod("rowingPose", pose);
            setHandsOnly = avatar.getMethod("rowingHandsOnly", boolean.class);
            setOwnership = Class.forName(PACKAGE + "HandsState").getMethod("rowingOwnership", boolean.class, boolean.class);
            owns.setAccessible(true);
            usable = true;
        } catch (ReflectiveOperationException | LinkageError e) {
            giveUp(e);
        }
        return usable;
    }

    private static void giveUp(Throwable e) {
        usable = false;
        LOGGER.warn("This version of Seamless Rowing is not supported, its hands stay hidden in replays", e);
    }
}
