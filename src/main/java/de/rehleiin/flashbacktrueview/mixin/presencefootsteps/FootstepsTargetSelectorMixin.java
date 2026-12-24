package de.rehleiin.flashbacktrueview.mixin.presencefootsteps;

import com.moulberry.flashback.Flashback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Presence Footsteps makes steps for everyone within 16 blocks of the player at the keyboard. In a replay that is the
 * viewer, who stays where spectating began on the client, so the steps stop once the watched player walks away.
 * This measures from the watched entity instead.
 */
@Mixin(targets = "eu.ha3.presencefootsteps.sound.FootstepsTargetSelector", remap = false)
public abstract class FootstepsTargetSelectorMixin {
    @Redirect(method = "test", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D"), remap = false, require = 0)
    private double flashbacktrueview$distanceFromWatched(Entity entity, Entity listener) {
        return entity.distanceToSqr(flashbacktrueview$watched(listener));
    }

    @Redirect(method = "getTargets", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"), remap = false, require = 0)
    private AABB flashbacktrueview$areaAroundWatched(Entity listener) {
        return flashbacktrueview$watched(listener).getBoundingBox();
    }

    @Unique
    private static Entity flashbacktrueview$watched(Entity listener) {
        if (!Flashback.isInReplay()) return listener;
        Entity watched = Minecraft.getInstance().getCameraEntity();
        return watched != null && watched.level() == listener.level() ? watched : listener;
    }
}
