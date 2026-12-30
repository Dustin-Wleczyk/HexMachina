package com.hakimen.hex_machina.common.actions.capsule

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.misc.MediaConstants
import com.hakimen.hex_machina.common.items.HexEntityHolder
import com.hakimen.hex_machina.common.registry.ItemRegister
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.phys.Vec3

object ReleaseAction : SpellAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val pos = args.getVec3(0, argc)
        env.assertVecInWorld(pos)
        val held = env.getHeldItemToOperateOn { it.item is HexEntityHolder && HexEntityHolder.hasEntity(it) }
            ?: throw MishapBadOffhandItem(ItemStack.EMPTY,
                ItemRegister.ENTITY_CAPSULE.get().defaultInstance.hoverName.copy().append(" with an entity"))
        val payload = held.stack().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
        return SpellAction.Result(Deploy(held.stack(), payload, pos), MediaConstants.SHARD_UNIT, emptyList())
    }

    private data class Deploy(val capsule: ItemStack, val payload: CustomData, val pos: Vec3) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if (!matches(env)) return
            val entity = HexEntityHolder.decodeEntity(env.world, payload.copyTag()) ?: return
            if (env.world.getEntity(entity.uuid) != null) return
            entity.setPos(pos)
            if (!env.world.addFreshEntity(entity)) return
            if (matches(env)) HexEntityHolder.clear(capsule)
            else entity.discard()
        }

        private fun matches(env: CastingEnvironment): Boolean =
            capsule.get(DataComponents.CUSTOM_DATA) == payload && env.getHeldItemToOperateOn { it === capsule } != null
    }
}
