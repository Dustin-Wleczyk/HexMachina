package com.hakimen.hex_machina.common.items;

import at.petrak.hexcasting.api.casting.eval.vm.LegacyContinuationNbt;
import at.petrak.hexcasting.api.casting.iota.BooleanIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.casting.iota.Vec3Iota;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.hakimen.hex_machina.common.items.bullets.AmethystBulletItem;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class LegacyGunData {
    private static final int MINECRAFT_1_20_1 = 3465;

    private LegacyGunData() {}

    public static void restoreGun(ItemStack gun, ServerLevel level) {
        var custom = gun.get(DataComponents.CUSTOM_DATA);
        if (!(gun.getItem() instanceof HexGunItem) || custom == null || gun.has(DataComponents.CONTAINER)) return;
        var original = custom.copyTag();
        var archive = original.getList(HexGunItem.GUN_DATA).orElse(null);
        if (archive == null) return;
        var chambers = new ArrayList<>(Collections.nCopies(HexGunItem.MAX_COUNT, ItemStack.EMPTY));
        var filledSlots = new ArrayList<Integer>();
        boolean allReadable = archive.size() <= HexGunItem.MAX_COUNT;
        for (int slot = 0; slot < Math.min(archive.size(), HexGunItem.MAX_COUNT); slot++) {
            var saved = archive.get(slot);
            if (!(saved instanceof CompoundTag oldStack)) {
                allReadable = false;
                continue;
            }
            if (oldStack.isEmpty() || oldStack.getStringOr("id", "").equals("minecraft:air")) continue;
            if (oldStack.getByte("Count").filter(count -> count > 0).isEmpty()) {
                allReadable = false;
                continue;
            }
            var decoded = restoreStack(oldStack, level);
            if (decoded.isEmpty() || !(decoded.getItem() instanceof AmethystBulletItem)) {
                allReadable = false;
                continue;
            }
            restoreAmmo(decoded, level);
            chambers.set(slot, decoded);
            filledSlots.add(slot);
        }
        GunData.bullets(gun, chambers);
        int selected = filledSlots.indexOf(original.getIntOr(HexGunItem.BULLET_SLOT, -1));
        if (selected < 0) {
            selected = filledSlots.isEmpty() ? 0 : Math.floorMod(original.getIntOr(HexGunItem.BULLET_INDEX_COUNTER, 0), filledSlots.size());
        }
        original.putInt(HexGunItem.BULLET_INDEX_COUNTER, selected);
        original.putInt(HexGunItem.BULLET_SLOT, filledSlots.isEmpty() ? 0 : filledSlots.get(selected));
        if (allReadable) original.remove(HexGunItem.GUN_DATA);
        gun.set(DataComponents.CUSTOM_DATA, CustomData.of(original));
    }

    public static void restoreAmmo(ItemStack stack, ServerLevel level) {
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null || stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get())) return;
        var original = custom.copyTag();
        var archive = original.getCompoundOrEmpty(AmethystBulletItem.TAG_DATA);
        if (!archive.getStringOr("hexcasting:type", "").equals("hexcasting:list")) return;
        var program = readProgram(archive.get("hexcasting:data"), level);
        if (program == null) return;
        stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), new ListIota(program));
        original.remove(AmethystBulletItem.TAG_DATA);
        if (original.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(original));
    }

    public static ItemStack restoreStack(CompoundTag original, ServerLevel level) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess());
        var fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<Tag>(NbtOps.INSTANCE, original),
            MINECRAFT_1_20_1, SharedConstants.getCurrentVersion().dataVersion().version());
        return ItemStack.CODEC.parse(ops, fixed.getValue()).result().orElse(ItemStack.EMPTY);
    }

    public static @Nullable List<Iota> readProgram(@Nullable Tag archive, ServerLevel level) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess());
        try {
            var program = new ProgramReader(ops).read(archive, 0);
            return IotaType.isTooLargeToSerialize(program) ? null : program;
        } catch (IllegalArgumentException unsupported) {
            return null;
        }
    }

    private static class ProgramReader {
        private final RegistryOps<Tag> ops;
        private int total;

        ProgramReader(RegistryOps<Tag> ops) {
            this.ops = ops;
        }

        List<Iota> read(Tag value, int depth) {
            if (depth >= IotaType.MAX_SERIALIZATION_DEPTH) throw new IllegalArgumentException("Deep bullet program");
            var result = new ArrayList<Iota>();
            for (Tag entry : LegacyContinuationNbt.requireList(value, "original bullet program")) {
                if (++total >= IotaType.MAX_SERIALIZATION_TOTAL || !(entry instanceof CompoundTag old)) {
                    throw new IllegalArgumentException("Invalid bullet instruction");
                }
                var data = old.get("hexcasting:data");
                result.add(switch (old.getStringOr("hexcasting:type", "")) {
                    case "hexcasting:double", "hexcasting:pattern" -> scalar(old);
                    case "hexcasting:vec3" -> vector(data);
                    case "hexcasting:list" -> new ListIota(read(data, depth + 1));
                    case "hexcasting:null" -> new NullIota();
                    case "hexcasting:boolean" -> {
                        if (!(data instanceof ByteTag bool)) throw new IllegalArgumentException("Invalid original boolean");
                        yield new BooleanIota(bool.byteValue() != 0);
                    }
                    default -> throw new IllegalArgumentException("Unsupported original bullet instruction");
                });
            }
            return result;
        }

        private Iota scalar(CompoundTag old) {
            var wrapper = new ListTag();
            wrapper.add(old);
            var converted = LegacyContinuationNbt.iotas(wrapper).get(0);
            return IotaType.TYPED_CODEC.parse(ops, converted).result()
                .orElseThrow(() -> new IllegalArgumentException("Invalid original bullet scalar"));
        }

        private Vec3Iota vector(Tag value) {
            Vec3 point;
            if (value instanceof LongArrayTag array && array.size() == 3) {
                long[] coords = array.getAsLongArray();
                point = new Vec3(Double.longBitsToDouble(coords[0]), Double.longBitsToDouble(coords[1]), Double.longBitsToDouble(coords[2]));
            } else if (value instanceof CompoundTag fields) {
                point = new Vec3(fields.getDoubleOr("x", Double.NaN), fields.getDoubleOr("y", Double.NaN), fields.getDoubleOr("z", Double.NaN));
            } else {
                throw new IllegalArgumentException("Invalid original bullet vector");
            }
            if (!Double.isFinite(point.x) || !Double.isFinite(point.y) || !Double.isFinite(point.z)) {
                throw new IllegalArgumentException("Non-finite original bullet vector");
            }
            return new Vec3Iota(point);
        }
    }
}
