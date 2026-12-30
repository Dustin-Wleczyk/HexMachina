package com.hakimen.hex_machina.common.actions.capsule
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.*
import at.petrak.hexcasting.api.casting.mishaps.*
import com.hakimen.hex_machina.common.items.*
import com.hakimen.hex_machina.common.registry.ItemRegister
import net.minecraft.world.item.ItemStack
object HasEntityAction:ConstMediaAction {
 override val argc=0
 override fun execute(args:List<Iota>,env:CastingEnvironment):List<Iota>{val info=env.getHeldItemToOperateOn { it.item is HexEntityHolder }?:throw MishapBadOffhandItem(ItemStack.EMPTY,ItemRegister.ENTITY_CAPSULE.get().defaultInstance.hoverName);return listOf(BooleanIota(HexEntityHolder.hasEntity(info.stack())))}
}
