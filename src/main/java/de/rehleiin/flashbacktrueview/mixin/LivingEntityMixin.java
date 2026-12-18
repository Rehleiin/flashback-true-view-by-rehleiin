package de.rehleiin.flashbacktrueview.mixin;

import de.rehleiin.flashbacktrueview.TrueViewState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * In a replay, first-person hand mods ask the viewer what it is doing. While the viewer
 * follows the recording player, these answers come from the recording player instead.
 */
@Mixin(targets = "net.minecraft.world.entity.LivingEntity", remap = false)
public abstract class LivingEntityMixin {
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("HEAD"), remap = false, require = 1)
    private void flashbacktrueview$shareSwing(InteractionHand hand, SwingAnimation animation, boolean flag, CallbackInfoReturnable<Boolean> cir) {
        TrueViewState.onSwing((Entity) (Object) this, hand, animation, flag);
    }

    @Inject(method = "getMainHandItem()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$mainHand(CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getMainHandItem());
    }

    @Inject(method = "getOffhandItem()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$offhand(CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getOffhandItem());
    }

    @Inject(method = "getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$itemInHand(InteractionHand hand, CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getItemInHand(hand));
    }

    @Inject(method = "isUsingItem()Z", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$usingItem(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.isUsingItem());
    }

    @Inject(method = "getUsedItemHand()Lnet/minecraft/world/InteractionHand;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$usedHand(CallbackInfoReturnable<InteractionHand> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getUsedItemHand());
    }

    @Inject(method = "getUseItem()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$useItem(CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getUseItem());
    }

    @Inject(method = "getUseItemRemainingTicks()I", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void flashbacktrueview$useTicks(CallbackInfoReturnable<Integer> cir) {
        LivingEntity source = TrueViewState.handSource(this);
        if (source != null) cir.setReturnValue(source.getUseItemRemainingTicks());
    }
}
