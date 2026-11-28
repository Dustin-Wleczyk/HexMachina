package com.hakimen.hex_machina.client.menus;

import com.hakimen.hex_machina.common.container.NonEmptyContainer;
import com.hakimen.hex_machina.common.items.GunData;
import com.hakimen.hex_machina.common.items.bullets.AmethystBulletItem;
import com.hakimen.hex_machina.common.registry.ContainerRegister;
import com.hakimen.hex_machina.common.registry.ItemRegister;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import static com.hakimen.hex_machina.common.items.HexGunItem.*;

public class GunMenu extends AbstractContainerMenu {

    private final Player owner;
    private final NonEmptyContainer gunContainer = new NonEmptyContainer(MAX_COUNT);
    private InteractionHand hand;
    private ItemStack gun;
    private ItemContainerContents observedContents;
    private int currentBullet;

    public GunMenu(int pContainerId, Inventory pInventory, Player pPlayer) {
        this(pContainerId, pInventory, pPlayer, pPlayer.getMainHandItem().is(ItemRegister.HEX_GUN.get())
            ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    public GunMenu(int pContainerId, Inventory pInventory, Player pPlayer, InteractionHand hand) {
        super(ContainerRegister.GUN_MENU.get(), pContainerId);
        owner = pPlayer;
        var held = owner.getItemInHand(hand);
        bind(hand, held.is(ItemRegister.HEX_GUN.get()) ? held : ItemStack.EMPTY);
        addSlot(new GunSlot(gunContainer, 0, 80, 19));
        addSlot(new GunSlot(gunContainer, 1, 113, 39));
        addSlot(new GunSlot(gunContainer, 2, 113, 77));
        addSlot(new GunSlot(gunContainer, 3, 80, 97));
        addSlot(new GunSlot(gunContainer, 4, 47, 77));
        addSlot(new GunSlot(gunContainer, 5, 47, 39));

        layoutPlayerInventorySlots(pInventory, 8, 140);

        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return currentBullet;
            }

            @Override
            public void set(int i) {
                currentBullet = i;
            }
        });

        setData(0, currentBullet);
    }

    public ItemStack getGun() {
        return gun;
    }

    public GunMenu setGun(ItemStack gun) {
        if (gun.is(ItemRegister.HEX_GUN.get())) {
            for (var candidate : InteractionHand.values()) {
                if (owner.getItemInHand(candidate) == gun) {
                    bind(candidate, gun);
                    break;
                }
            }
        }
        return this;
    }

    private void bind(InteractionHand hand, ItemStack gun) {
        this.hand = hand;
        this.gun = gun;
        observedContents = contents(gun);
        gunContainer.fromGun(gun);
        currentBullet = Math.clamp(GunData.slot(gun), 0, MAX_COUNT - 1);
    }

    private static ItemContainerContents contents(ItemStack gun) {
        return gun.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    public int getCurrentBullet() {
        return currentBullet;
    }

    private int addSlotRange(Container handler, int index, int x, int y, int amount, int dx) {
        for (int i = 0; i < amount; i++) {
            addSlot(new Slot(handler, index, x, y));
            x += dx;
            index++;
        }
        return index;
    }

    private int addSlotBox(Container handler, int index, int x, int y, int horAmount, int dx, int verAmount, int dy) {
        for (int j = 0; j < verAmount; j++) {
            index = addSlotRange(handler, index, x, y, horAmount, dx);
            y += dy;
        }
        return index;
    }

    private void layoutPlayerInventorySlots(Container playerInventory, int leftCol, int topRow) {
        // Player inventory
        addSlotBox(playerInventory, 9, leftCol, topRow, 9, 18, 3, 18);

        // Hotbar
        topRow += 58;
        addSlotRange(playerInventory, 0, leftCol, topRow, 9, 18);
    }

    @Override
    public void clicked(int slot, int button, ContainerInput type, Player player) {
        if (stillValid(player)) super.clicked(slot, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        var slot = slots.get(index);
        var moving = slot.getItem();
        if (moving.isEmpty() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        if (index >= MAX_COUNT && !(moving.getItem() instanceof AmethystBulletItem)) return ItemStack.EMPTY;
        var before = moving.copy();
        boolean moved = index < MAX_COUNT
            ? moveItemStackTo(moving, MAX_COUNT, slots.size(), true)
            : moveItemStackTo(moving, 0, MAX_COUNT, false);
        if (!moved || moving.getCount() == before.getCount()) return ItemStack.EMPTY;
        if (moving.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, before);
        else slot.setChanged();
        slot.onTake(player, moving);
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == owner && player.isAlive() && (player.level().isClientSide()
            || (!gun.isEmpty() && player.getItemInHand(hand) == gun && observedContents.equals(contents(gun))));
    }

    private void saveContents() {
        if (owner.level().isClientSide() || !stillValid(owner)) return;
        gunContainer.toGun(gun);
        var current = contents(gun);
        if (observedContents.equals(current)) return;
        observedContents = current;
        currentBullet = 0;
        for (int i = 0; i < MAX_COUNT; i++) {
            if (!gunContainer.getItem(i).isEmpty()) {
                currentBullet = i;
                break;
            }
        }
        GunData.number(gun, BULLET_INDEX_COUNTER, 0);
        GunData.number(gun, BULLET_SLOT, currentBullet);
    }

    class GunSlot extends Slot {

        public GunSlot(Container container, int i, int j, int k) {
            super(container, i, j, k);
        }

        @Override
        public boolean mayPlace(ItemStack itemStack) {
            return itemStack.getItem() instanceof AmethystBulletItem;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            saveContents();
        }
    }

}
