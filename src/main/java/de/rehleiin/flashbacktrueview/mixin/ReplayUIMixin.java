package de.rehleiin.flashbacktrueview.mixin;

import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * While spectating, the invisible replay viewer stands around in the world and catches clicks,
 * so its menu (with "Set Audio Source") opens by accident. Clicks now pass through it.
 */
@Mixin(targets = "com.moulberry.flashback.editor.ui.ReplayUI", remap = false)
public abstract class ReplayUIMixin {
    @ModifyArg(method = "getLookTarget()Lnet/minecraft/world/phys/HitResult;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"),
        index = 4, remap = false, require = 0)
    private static Predicate<Entity> flashbacktrueview$clickThroughViewer(Predicate<Entity> clickable) {
        return clickable.and(entity -> entity != Minecraft.getInstance().player);
    }
}
