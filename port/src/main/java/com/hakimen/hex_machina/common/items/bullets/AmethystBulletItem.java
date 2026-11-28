package com.hakimen.hex_machina.common.items.bullets;
import net.minecraft.world.item.*;
import at.petrak.hexcasting.api.casting.iota.*;
import com.hakimen.hex_machina.common.items.LegacyGunData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
public class AmethystBulletItem extends Item implements at.petrak.hexcasting.api.item.IotaHolderItem {
 public static final String TAG_DATA="data";
 public AmethystBulletItem(Properties properties){super(properties.stacksTo(1));}
 @Override public boolean writeable(ItemStack stack){return true;}
 @Override public boolean canWrite(ItemStack stack,Iota iota){return iota instanceof ListIota;}
 @Override public void writeDatum(ItemStack stack,Iota iota){stack.set(at.petrak.hexcasting.common.lib.HexDataComponents.IOTA_HOLDER_IOTA.get(),iota);}
 public boolean hasData(ItemStack stack){return stack.has(at.petrak.hexcasting.common.lib.HexDataComponents.IOTA_HOLDER_IOTA.get());}
 @Override public void inventoryTick(ItemStack stack,ServerLevel level,Entity entity,EquipmentSlot slot){LegacyGunData.restoreAmmo(stack,level);}
 public java.util.List<Iota> getAsListOfIotas(ItemStack stack,ServerLevel level){LegacyGunData.restoreAmmo(stack,level);var i=readIota(stack);return i instanceof ListIota list?new java.util.ArrayList<>(list.getList()):null;}
 @Override public void appendHoverText(ItemStack stack,Item.TooltipContext context,net.minecraft.world.item.component.TooltipDisplay display,java.util.function.Consumer<net.minecraft.network.chat.Component> text,TooltipFlag flag){var lines=new java.util.ArrayList<net.minecraft.network.chat.Component>();at.petrak.hexcasting.api.item.IotaHolderItem.appendHoverText(this,stack,lines,flag);lines.forEach(text);super.appendHoverText(stack,context,display,text,flag);}
}
