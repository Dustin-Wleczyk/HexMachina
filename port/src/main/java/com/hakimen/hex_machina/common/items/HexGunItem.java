package com.hakimen.hex_machina.common.items;
import net.minecraft.world.item.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.hakimen.hex_machina.common.items.bullets.AmethystBulletItem;
import com.hakimen.hex_machina.client.menus.GunMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
public class HexGunItem extends Item implements at.petrak.hexcasting.api.item.IotaHolderItem {
 public static final String GUN_DATA="GunData",BULLET_INDEX_COUNTER="Index",BULLET_SLOT="CurrentBulletSlot";
 public static final Integer MAX_COUNT=6,RELOAD_COOLDOWN=5,SHOT_DELAY=5;
 public HexGunItem(Properties properties){super(properties.stacksTo(1));}
 @Override public InteractionResult use(Level level,Player player,InteractionHand hand){var stack=player.getItemInHand(hand);if(level instanceof ServerLevel server)LegacyGunData.restoreGun(stack,server);if(player.isShiftKeyDown()){player.openMenu(new SimpleMenuProvider((id,inventory,p)->new GunMenu(id,inventory,p,hand),net.minecraft.network.chat.Component.empty()));return InteractionResult.CONSUME;}
  var bullets=GunData.bullets(stack);var slots=new java.util.ArrayList<Integer>();for(int i=0;i<6;i++)if(!bullets.get(i).isEmpty())slots.add(i);if(slots.isEmpty())return InteractionResult.FAIL;
  int before=GunData.number(stack,BULLET_INDEX_COUNTER);int index=Math.floorMod(before,slots.size());var bullet=bullets.get(slots.get(index));GunData.bullets(stack,bullets);GunData.number(stack,BULLET_INDEX_COUNTER,(index+1)%slots.size());GunData.number(stack,BULLET_SLOT,slots.get((index+1)%slots.size()));
  if(bullet.getItem() instanceof AmethystBulletItem){var supplier=com.hakimen.hex_machina.common.handlers.BulletHandler.HANDLERS.get(bullet.getItem());if(supplier!=null){var result=supplier.get().handleBullet(stack,bullet,player,level,hand);if(result!=null)return result;}level.playSound(player,player.getOnPos(),at.petrak.hexcasting.common.lib.HexSounds.CAST_SPELL.value(),net.minecraft.sounds.SoundSource.PLAYERS,1,1);player.getCooldowns().addCooldown(stack,before==GunData.number(stack,BULLET_INDEX_COUNTER)?SHOT_DELAY:(GunData.number(stack,BULLET_INDEX_COUNTER)==0?RELOAD_COOLDOWN*slots.size():SHOT_DELAY));}return InteractionResult.FAIL;
 }
 @Override public void inventoryTick(ItemStack stack,ServerLevel level,Entity entity,EquipmentSlot slot){LegacyGunData.restoreGun(stack,level);}
 @Override public ItemUseAnimation getUseAnimation(ItemStack stack){return ItemUseAnimation.CROSSBOW;}
 @Override public Iota readIota(ItemStack stack){var bullet=GunData.selected(stack);return bullet.getItem() instanceof AmethystBulletItem item?item.readIota(bullet):null;}
 @Override public boolean writeable(ItemStack stack){return GunData.selected(stack).getItem() instanceof AmethystBulletItem;}
 @Override public boolean canWrite(ItemStack stack,Iota iota){var bullet=GunData.selected(stack);return bullet.getItem() instanceof AmethystBulletItem item&&item.canWrite(bullet,iota);}
 @Override public void writeDatum(ItemStack stack,Iota iota){int slot=GunData.slot(stack);var bullets=GunData.bullets(stack);if(slot>=0&&slot<6&&bullets.get(slot).getItem() instanceof AmethystBulletItem item){item.writeDatum(bullets.get(slot),iota);GunData.bullets(stack,bullets);}}
 @Override public void appendHoverText(ItemStack stack,Item.TooltipContext context,net.minecraft.world.item.component.TooltipDisplay display,java.util.function.Consumer<net.minecraft.network.chat.Component> lines,TooltipFlag flag){var bullet=GunData.selected(stack);if(bullet.getItem() instanceof AmethystBulletItem item){lines.accept(bullet.getHoverName().copy().withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));item.appendHoverText(bullet,context,display,lines,flag);}super.appendHoverText(stack,context,display,lines,flag);}
}
