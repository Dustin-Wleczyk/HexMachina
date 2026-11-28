package com.hakimen.hex_machina.client.screen;

import com.hakimen.hex_machina.HexMachina;
import com.hakimen.hex_machina.client.menus.GunMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class GunScreen extends AbstractContainerScreen<GunMenu> {
    private final Identifier GUI = Identifier.fromNamespaceAndPath(HexMachina.MODID, "textures/gui/hex_gun.png");
    private final Identifier SLOT_SELECTOR = Identifier.fromNamespaceAndPath(HexMachina.MODID, "textures/gui/selected_overlay.png");



    public GunScreen(GunMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component,176,120+6*18);
        this.inventoryLabelY = this.imageHeight - 98;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics,int i,int j,float f) {
        int relX = (this.width - this.imageWidth) / 2;
        int relY = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,GUI, relX, relY, 0, 0, this.imageWidth, this.imageHeight + 2,256,256);

        int slotIdx = menu.getCurrentBullet();

        Slot slot = menu.slots.get(slotIdx);

        guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,SLOT_SELECTOR, relX + slot.x - 2, relY + slot.y -2, 0,0, 20,20,20,20);
        super.extractContents(guiGraphics,i,j,f);
    }
}
