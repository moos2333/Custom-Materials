package com.moos2333.custommaterials.registry;

import com.moos2333.custommaterials.CustomMaterials;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public final class MaterialItem extends Item {

    public MaterialItem() {
        setHasSubtypes(true);
        setRegistryName(CustomMaterials.MOD_ID, "material");
        setTranslationKey(CustomMaterials.MOD_ID + ".material");
        setCreativeTab(CustomMaterials.TAB);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return MaterialRegistry.itemName(stack.getItemDamage());
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return MaterialRegistry.itemKey(stack.getItemDamage());
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab != CustomMaterials.TAB && tab != CreativeTabs.SEARCH) {
            return;
        }
        for (ItemStack stack : MaterialRegistry.itemStacks) {
            if (!stack.isEmpty()) {
                items.add(stack.copy());
            }
        }
    }
}
