package com.hakimen.hex_machina.client;
@net.neoforged.fml.common.EventBusSubscriber(modid=com.hakimen.hex_machina.HexMachina.MODID,value=net.neoforged.api.distmarker.Dist.CLIENT)
public class HexMachinaClient {
 @net.neoforged.bus.api.SubscribeEvent public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event){event.register(com.hakimen.hex_machina.common.registry.ContainerRegister.GUN_MENU.get(),com.hakimen.hex_machina.client.screen.GunScreen::new);}
 @net.neoforged.bus.api.SubscribeEvent public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(com.hakimen.hex_machina.common.registry.EntityRegister.BULLET_PROJECTILE.get(),com.hakimen.hex_machina.client.renderer.BulletRenderer::new);}
}
