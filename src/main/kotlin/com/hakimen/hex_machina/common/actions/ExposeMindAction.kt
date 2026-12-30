package com.hakimen.hex_machina.common.actions

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getLivingEntityButNotArmorStand
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import com.hakimen.hex_machina.common.registry.EffectRegister
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity

object ExposeMindAction : SpellAction {
    override val argc = 1
    override fun awardsCastingStat(env: CastingEnvironment) = false

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val target = args.getLivingEntityButNotArmorStand(env.world, 0, argc)
        return SpellAction.Result(Expose(target), MediaConstants.SHARD_UNIT, emptyList())
    }

    private data class Expose(val target: LivingEntity) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if (!target.isAlive || target.level() !== env.world) return
            val effect = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(EffectRegister.EXPOSE_MIND.get())
            target.addEffect(MobEffectInstance(effect, if (env.castingEntity == target) 200 else -1, 0))
        }
    }
}
