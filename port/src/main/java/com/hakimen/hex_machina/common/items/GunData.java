package com.hakimen.hex_machina.common.items;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.*;
import net.minecraft.nbt.CompoundTag;
import java.util.*;
public final class GunData {
 public static int number(ItemStack stack,String key){return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getIntOr(key,0);}
 public static void number(ItemStack stack,String key,int value){CustomData.update(DataComponents.CUSTOM_DATA,stack,tag->tag.putInt(key,value));}
 public static java.util.List<ItemStack> bullets(ItemStack gun){var data=gun.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY);var stored=data.itemCopies().toList();var list=new ArrayList<ItemStack>();for(int i=0;i<6;i++)list.add(i<stored.size()?stored.get(i):ItemStack.EMPTY);return list;}
 public static void bullets(ItemStack gun,List<ItemStack> items){gun.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(items));}
 public static int slot(ItemStack gun){return number(gun,HexGunItem.BULLET_SLOT);}
 public static ItemStack selected(ItemStack gun){var i=slot(gun);return i>=0&&i<6?bullets(gun).get(i):ItemStack.EMPTY;}
 public static void cycle(ItemStack gun,int step){var list=bullets(gun);var slots=new ArrayList<Integer>();for(int i=0;i<6;i++)if(!list.get(i).isEmpty())slots.add(i);if(slots.isEmpty())return;int index=Math.floorMod(number(gun,HexGunItem.BULLET_INDEX_COUNTER)+step,slots.size());number(gun,HexGunItem.BULLET_INDEX_COUNTER,index);number(gun,HexGunItem.BULLET_SLOT,slots.get(index));}
}
