package com.hakimen.hex_machina.common.hex.mishaps
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.*
import at.petrak.hexcasting.api.casting.mishaps.*
import com.hakimen.hex_machina.common.items.*
import com.hakimen.hex_machina.common.registry.ItemRegister
import net.minecraft.world.item.ItemStack
class MishapEntityIsBrainswept:Mishap() {
 override fun accentColor(env:CastingEnvironment,errorCtx:Context)=env.pigment
 override fun execute(env:CastingEnvironment,errorCtx:Context,stack:at.petrak.hexcasting.api.utils.TreeList<Iota>)=stack
 override fun errorMessage(env:CastingEnvironment,errorCtx:Context)=net.minecraft.network.chat.Component.translatable("mishap.hex_machina.entity_is_brainswept")
}
