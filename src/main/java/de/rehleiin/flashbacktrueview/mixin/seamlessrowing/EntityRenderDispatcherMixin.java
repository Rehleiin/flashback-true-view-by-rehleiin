package de.rehleiin.flashbacktrueview.mixin.seamlessrowing;

import de.rehleiin.flashbacktrueview.SeamlessRowing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The hands are drawn with the viewer's player model, which can have wide arms where the watched player has slim ones. */
@Mixin(value = EntityRenderDispatcher.class, remap = false)
public abstract class EntityRenderDispatcherMixin {
    @Shadow
    public abstract <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T entity);

    @Inject(method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void flashbacktrueview$watchedModel(Entity entity, CallbackInfoReturnable<EntityRenderer<?, ?>> cir) {
        if (entity == null || entity != Minecraft.getInstance().player) return;
        AbstractClientPlayer rower = SeamlessRowing.watchedRower();
        if (rower != null) cir.setReturnValue(this.getRenderer(rower));
    }
}
