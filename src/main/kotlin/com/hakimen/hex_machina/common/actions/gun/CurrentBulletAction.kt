package com.hakimen.hex_machina.common.actions.gun
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.*
import at.petrak.hexcasting.api.casting.mishaps.*
import com.hakimen.hex_machina.common.items.*
import com.hakimen.hex_machina.common.registry.ItemRegister
import net.minecraft.world.item.ItemStack
object CurrentBulletAction:ConstMediaAction {
 override val argc=0
 override fun execute(args:List<Iota>,env:CastingEnvironment):List<Iota>{val p=env.castingEntity as? net.minecraft.world.entity.player.Player?:return listOf();val gun=p.getItemInHand(env.castingHand);if(gun.item !is HexGunItem)throw com.hakimen.hex_machina.common.hex.mishaps.MishapNotGun();return listOf(DoubleIota((if(env is com.hakimen.hex_machina.common.hex.envs.BulletProjectileEnv)env.slot else GunData.slot(gun)).toDouble()))}
}
