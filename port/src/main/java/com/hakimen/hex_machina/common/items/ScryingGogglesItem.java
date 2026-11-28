package com.hakimen.hex_machina.common.items;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
public class ScryingGogglesItem extends Item {
 public static final AttributeModifier GRID_ZOOM=new AttributeModifier(Identifier.parse("hex_machina:f3ebeff0-a2ce-4a29-b05a-34ddf01df6b6"),.5,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
 public static final AttributeModifier SCRY_SIGHT=new AttributeModifier(Identifier.parse("hex_machina:e94ff98b-c64a-4638-801f-ad4bec1c9cc1"),1,AttributeModifier.Operation.ADD_VALUE);
 public ScryingGogglesItem(Properties properties){super(properties.stacksTo(1).equippable(EquipmentSlot.HEAD).attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder().add(at.petrak.hexcasting.common.lib.HexAttributes.GRID_ZOOM,GRID_ZOOM,EquipmentSlotGroup.HEAD).add(at.petrak.hexcasting.common.lib.HexAttributes.SCRY_SIGHT,SCRY_SIGHT,EquipmentSlotGroup.HEAD).build()));}
}
