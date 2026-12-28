package com.hp.irons_artifice_addition.compat.curios;

import io.redspace.irons_artifice.item.BulletContainerContents;
import io.redspace.irons_artifice.item.BulletContainerItem;
import io.redspace.irons_artifice.registry.DataComponentRegistry;
import io.redspace.irons_artifice.utils.IronsArtificeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Optional;

// Curios 弹药栏位实际读写实现，仅在 Curios 已加载时由 CuriosCompat 触发加载。
final class CuriosAmmoHandler {
    private CuriosAmmoHandler() {
    }

    static int countAmmo(Player player) {
        Optional<ICuriosItemHandler> opt = CuriosApi.getCuriosInventory(player);
        if (opt.isEmpty()) {
            return 0;
        }
        ICuriosItemHandler handler = opt.get();
        int total = 0;
        for (var entry : handler.getCurios().entrySet()) {
            String slotId = entry.getKey();
            IDynamicStackHandler stacks = entry.getValue().getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                if (!handler.isSlotActive(slotId, i)) {
                    continue;
                }
                ItemStack stack = stacks.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (stack.is(IronsArtificeTags.AMMO)) {
                    total += stack.getCount();
                } else if (stack.getItem() instanceof BulletContainerItem) {
                    total += BulletContainerItem.count(stack);
                }
            }
        }
        return total;
    }

    static int consumeAmmo(Player player, int amount) {
        Optional<ICuriosItemHandler> opt = CuriosApi.getCuriosInventory(player);
        if (opt.isEmpty() || amount <= 0) {
            return 0;
        }
        ICuriosItemHandler handler = opt.get();
        int remaining = amount;

        // 优先消耗饰品栏中的散装子弹，保持与原模组背包装填顺序一致。
        for (var entry : handler.getCurios().entrySet()) {
            if (remaining <= 0) {
                break;
            }
            String slotId = entry.getKey();
            IDynamicStackHandler stacks = entry.getValue().getStacks();
            for (int i = 0; i < stacks.getSlots() && remaining > 0; i++) {
                if (!handler.isSlotActive(slotId, i)) {
                    continue;
                }
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.is(IronsArtificeTags.AMMO)) {
                    int take = Math.min(remaining, stack.getCount());
                    stack.shrink(take);
                    remaining -= take;
                    stacks.setStackInSlot(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
                }
            }
        }

        // 其次从饰品栏中的弹药盒、弹药袋与发条弹药带中抽取子弹。
        for (var entry : handler.getCurios().entrySet()) {
            if (remaining <= 0) {
                break;
            }
            String slotId = entry.getKey();
            IDynamicStackHandler stacks = entry.getValue().getStacks();
            for (int i = 0; i < stacks.getSlots() && remaining > 0; i++) {
                if (!handler.isSlotActive(slotId, i)) {
                    continue;
                }
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.getItem() instanceof BulletContainerItem) {
                    int drained = BulletContainerItem.drain(stack, remaining);
                    if (drained > 0) {
                        remaining -= drained;
                        stacks.setStackInSlot(i, stack);
                    }
                }
            }
        }

        return amount - remaining;
    }

    static int storeInPouches(Player player, ItemStack incoming) {
        Optional<ICuriosItemHandler> opt = CuriosApi.getCuriosInventory(player);
        if (opt.isEmpty() || incoming.isEmpty() || !BulletContainerContents.accepts(incoming)) {
            return 0;
        }
        ICuriosItemHandler handler = opt.get();
        int storedTotal = 0;
        for (var entry : handler.getCurios().entrySet()) {
            if (incoming.isEmpty()) {
                break;
            }
            String slotId = entry.getKey();
            ICurioStacksHandler stacksHandler = entry.getValue();
            IDynamicStackHandler stacks = stacksHandler.getStacks();
            for (int i = 0; i < stacks.getSlots() && !incoming.isEmpty(); i++) {
                if (!handler.isSlotActive(slotId, i)) {
                    continue;
                }
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.getCount() == 1 && stack.getItem() instanceof BulletContainerItem) {
                    BulletContainerContents.Mutable mutable =
                            new BulletContainerContents.Mutable(BulletContainerItem.contents(stack));
                    int inserted = mutable.insert(incoming);
                    if (inserted > 0) {
                        stack.set(DataComponentRegistry.BULLET_POUCH.get(), mutable.toImmutable());
                        stacks.setStackInSlot(i, stack);
                        storedTotal += inserted;
                    }
                }
            }
        }
        return storedTotal;
    }
}
