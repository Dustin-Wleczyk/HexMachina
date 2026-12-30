package com.hakimen.hex_machina.common.items;

import com.mojang.serialization.Dynamic;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jspecify.annotations.Nullable;

public class HexEntityHolder extends Item {
    public static final String TAG_ENTITY = "Entity";
    public static final String TAG_ENTITY_TYPE = "Type";
    public static final String TAG_CC_DATA = "CC";
    private static final String ENTITY_DATA_VERSION = "EntityDataVersion";
    private static final int MINECRAFT_1_20_1 = 3465;

    public HexEntityHolder(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean canCapture(LivingEntity entity) {
        return !(entity instanceof Player) && !(entity instanceof WitherBoss) && !(entity instanceof EnderDragon);
    }

    public static void writeEntityToNBT(CompoundTag tag, LivingEntity entity) {
        if (!canCapture(entity)) return;
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        tag.put(TAG_ENTITY, output.buildResult());
        tag.putString(TAG_ENTITY_TYPE, BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        tag.putInt(ENTITY_DATA_VERSION, SharedConstants.getCurrentVersion().dataVersion().version());
    }

    public static void capture(ItemStack stack, LivingEntity entity) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> writeEntityToNBT(tag, entity));
    }

    private static @Nullable EntityType<?> findType(CompoundTag tag) {
        var id = Identifier.tryParse(tag.getStringOr(TAG_ENTITY_TYPE, ""));
        return id == null ? null : BuiltInRegistries.ENTITY_TYPE.get(id).map(holder -> holder.value()).orElse(null);
    }

    public static @Nullable LivingEntity readEntityFromNBT(Level level, CompoundTag tag) {
        var living = decodeEntity(level, tag);
        if (living != null) clearEntity(tag);
        return living;
    }

    public static @Nullable LivingEntity decodeEntity(Level level, CompoundTag tag) {
        var type = findType(tag);
        var payload = tag.getCompound(TAG_ENTITY).orElse(null);
        if (type == null || payload == null) return null;
        int current = SharedConstants.getCurrentVersion().dataVersion().version();
        // The original capsule used Entity.save, which includes the entity ID in the nested tag.
        int version = tag.getIntOr(ENTITY_DATA_VERSION, payload.contains("id") ? MINECRAFT_1_20_1 : current);
        if (version > current || version < 0) return null;
        if (version < current) {
            var fixed = DataFixers.getDataFixer().update(References.ENTITY_TREE, new Dynamic<Tag>(NbtOps.INSTANCE, payload), version, current);
            if (!(fixed.getValue() instanceof CompoundTag converted)) return null;
            payload = converted;
        }
        if (!(type.create(level, EntitySpawnReason.LOAD) instanceof LivingEntity living) || !canCapture(living)) return null;
        living.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), payload));
        return living;
    }

    public static @Nullable LivingEntity release(ItemStack stack, Level level) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var entity = readEntityFromNBT(level, tag);
        if (entity != null) saveData(stack, tag);
        return entity;
    }

    public static void clear(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        clearEntity(tag);
        saveData(stack, tag);
    }

    private static void clearEntity(CompoundTag tag) {
        tag.remove(TAG_ENTITY);
        tag.remove(TAG_ENTITY_TYPE);
        tag.remove(ENTITY_DATA_VERSION);
    }

    private static void saveData(ItemStack stack, CompoundTag tag) {
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static boolean hasEntity(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(TAG_ENTITY);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> lines, TooltipFlag flag) {
        if (hasEntity(stack)) {
            var type = findType(stack.get(DataComponents.CUSTOM_DATA).copyTag());
            if (type != null) lines.accept(type.getDescription().copy().withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        super.appendHoverText(stack, context, display, lines, flag);
    }
}
