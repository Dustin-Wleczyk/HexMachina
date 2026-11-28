package com.hakimen.hex_machina.mixin;
@org.spongepowered.asm.mixin.Mixin(net.minecraft.client.renderer.entity.player.AvatarRenderer.class)
public class GetArmPoseMixin {
 @org.spongepowered.asm.mixin.injection.Inject(method="getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",at=@org.spongepowered.asm.mixin.injection.At("RETURN"),cancellable=true)
 private static void gunPose(net.minecraft.world.entity.Avatar avatar,net.minecraft.world.item.ItemStack stack,net.minecraft.world.InteractionHand hand,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.client.model.HumanoidModel.ArmPose> cir){if(stack.is(com.hakimen.hex_machina.common.registry.ItemRegister.HEX_GUN.get())&&!avatar.isSwinging())cir.setReturnValue(net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD);}
}
