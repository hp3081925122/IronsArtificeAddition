package com.hp.irons_artifice_addition.guide.data;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// 枪械图鉴的基础性能与查询数据。
public record FirearmGuideRecipe(
        Identifier itemId,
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
