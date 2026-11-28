package com.hakimen.hex_machina.common.container;
public class NonEmptyContainer extends net.minecraft.world.SimpleContainer {
 public NonEmptyContainer(int size){super(size);}
 public void fromGun(net.minecraft.world.item.ItemStack gun){var list=com.hakimen.hex_machina.common.items.GunData.bullets(gun);for(int i=0;i<getContainerSize();i++)setItem(i,list.get(i));}
 public void toGun(net.minecraft.world.item.ItemStack gun){var list=new java.util.ArrayList<net.minecraft.world.item.ItemStack>();for(int i=0;i<getContainerSize();i++)list.add(getItem(i));com.hakimen.hex_machina.common.items.GunData.bullets(gun,list);}
}
