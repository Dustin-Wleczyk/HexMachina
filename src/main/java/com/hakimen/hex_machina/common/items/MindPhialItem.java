package com.hakimen.hex_machina.common.items;

import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

import java.text.DecimalFormat;
import java.util.List;

public class MindPhialItem extends ItemMediaHolder {
    private static final String ORIGINAL_BALANCE = "hexcasting:media";
    public MindPhialItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public boolean canProvideMedia(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canRecharge(ItemStack stack) {
        return false;
    }

    @Override
    public long getMaxMedia(ItemStack stack) {
        return Long.MAX_VALUE;
    }

    @Override
    public long getMedia(ItemStack stack) {
        if (stack.has(HexDataComponents.MEDIA.get())) return super.getMedia(stack);
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        return custom == null ? 0 : Math.max(0, custom.copyTag().getLongOr(ORIGINAL_BALANCE, 0));
    }

    public boolean isFull(ItemStack stack) {
        return getMedia(stack) == getMaxMedia(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack pStack) {
        return false;
    }

    @Override public void appendHoverText(ItemStack stack,net.minecraft.world.item.Item.TooltipContext context,net.minecraft.world.item.component.TooltipDisplay display,java.util.function.Consumer<Component> text,TooltipFlag flag){var amount=new DecimalFormat("###,###.##").format(getMedia(stack)/(float)MediaConstants.DUST_UNIT);text.accept(Component.translatable("hex_machina.tooltip.mind_media.amount",Component.literal(amount).withStyle(Style.EMPTY.withColor(HEX_COLOR))).withStyle(Style.EMPTY.withColor(HEX_COLOR)));}

    @Override
    public void setMedia(ItemStack stack, long media) {
        super.setMedia(stack, media);
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
            new CustomModelData(List.of(getMedia(stack) > 0 ? 1f : 0f), List.of(), List.of(), List.of()));
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) return;
        var retained = custom.copyTag();
        if (retained.getLong(ORIGINAL_BALANCE).filter(value -> value >= 0).isEmpty()) return;
        retained.remove(ORIGINAL_BALANCE);
        if (retained.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(retained));
    }
    public void addMindMedia(float health, ItemStack stack) {
        if (!Float.isFinite(health) || health <= 0) return;
        long oldMedia = getMedia(stack);
        float healthMedia = health * MediaConstants.DUST_UNIT;
        double correction = Math.log10((oldMedia == 0 ? health : oldMedia) + healthMedia) / healthMedia;
        long offered = (long) ((1.25 - correction) * health * MediaConstants.DUST_UNIT);
        if (offered > 0) setMedia(stack, oldMedia + Math.min(offered, Long.MAX_VALUE - oldMedia));
    }
}
