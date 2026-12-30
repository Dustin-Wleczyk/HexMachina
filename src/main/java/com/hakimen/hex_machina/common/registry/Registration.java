package com.hakimen.hex_machina.common.registry;
public class Registration {
 public static void register(net.neoforged.bus.api.IEventBus bus){ItemRegister.ITEMS.registerBus(bus);ItemRegister.TABS.registerBus(bus);ContainerRegister.MENUS.registerBus(bus);PatternRegister.PATTERNS.registerBus(bus);EffectRegister.MOB_EFFECTS.registerBus(bus);EntityRegister.ENTITY_TYPES.registerBus(bus);}
}
