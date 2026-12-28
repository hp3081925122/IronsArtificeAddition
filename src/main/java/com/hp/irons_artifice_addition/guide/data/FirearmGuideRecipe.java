package com.hp.irons_artifice_addition.guide.data;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// 枪械基础性能速查数据模型，由 JEI 与 EMI 共用。
public record FirearmGuideRecipe(
        ResourceLocation itemId,
        ItemStack gunStack,
        Component displayName,
        Component fireModeName,
        int modifierSlots,
        int magazineCapacity,
        List<Component> statLines
) {
    public List<ItemStack> lookupIngredients() {
        return List.of(gunStack);
    }
}
