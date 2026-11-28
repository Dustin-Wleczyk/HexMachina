package com.hakimen.hex_machina.common.actions.gun
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.*
import at.petrak.hexcasting.api.casting.mishaps.*
import com.hakimen.hex_machina.common.items.*
import com.hakimen.hex_machina.common.registry.ItemRegister
import net.minecraft.world.item.ItemStack
object CycleBulletWithArgsAction:ConstMediaAction {
 override val argc=1
 override fun execute(args:List<Iota>,env:CastingEnvironment):List<Iota>{CycleBulletAction(args.getInt(0,argc)).execute(listOf(),env);return listOf()}
}
