package com.hakimen.hex_machina.common.actions.capsule

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getLivingEntityButNotArmorStand
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadEntity
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.misc.MediaConstants
import com.hakimen.hex_machina.common.hex.mishaps.MishapEntityIsBrainswept
import com.hakimen.hex_machina.common.items.HexEntityHolder
import com.hakimen.hex_machina.common.registry.ItemRegister
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import kotlin.math.floor

object ContainAction : SpellAction {
    override val argc = 1
    override fun hasCastingSound(env: CastingEnvironment) = false
    override fun awardsCastingStat(env: CastingEnvironment) = false

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val target = args.getLivingEntityButNotArmorStand(env.world, 0, argc)
        if (!HexEntityHolder.canCapture(target)) {
            throw MishapBadEntity(target, Component.literal("Any entity excluding Player, Wither and Ender Dragon"))
        }
        if (isBrainswept(target)) throw MishapEntityIsBrainswept()
        val held = env.getHeldItemToOperateOn { it.item is HexEntityHolder }
            ?: throw MishapBadOffhandItem(ItemStack.EMPTY, ItemRegister.ENTITY_CAPSULE.get().defaultInstance.hoverName)
        if (HexEntityHolder.hasEntity(held.stack())) {
            throw MishapBadOffhandItem(ItemStack.EMPTY,
                Component.translatable("mishap.hex_machina.entity_capsule.expect_empty", held.stack().hoverName))
        }
        val price = floor(MediaConstants.DUST_UNIT * target.maxHealth.toDouble()).toLong()
        val particles = ParticleSpray(env.castingEntity?.position() ?: target.position(),
            Vec3(0.0, 1.5, 0.0), 0.4, Math.PI / 3, 30)
        return SpellAction.Result(Store(target, held.stack()), price, listOf(particles))
    }

    private fun isBrainswept(target: LivingEntity) = target is Mob && HexAPI.instance().isBrainswept(target)

    private data class Store(val target: LivingEntity, val capsule: ItemStack) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if (!target.isAlive || target.level() !== env.world || isBrainswept(target)
                || env.getHeldItemToOperateOn { it === capsule } == null || HexEntityHolder.hasEntity(capsule)
            ) return
            HexEntityHolder.capture(capsule, target)
            target.discard()
        }
    }
}
