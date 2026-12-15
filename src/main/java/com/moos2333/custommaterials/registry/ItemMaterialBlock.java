package com.moos2333.custommaterials.registry;

import com.moos2333.custommaterials.CustomMaterials;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public final class ItemMaterialBlock extends ItemBlock {

    public ItemMaterialBlock(Block block) {
        super(block);
        setRegistryName(block.getRegistryName());
        setTranslationKey(block.getTranslationKey());
        setCreativeTab(CustomMaterials.TAB);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return MaterialRegistry.blockName(stack.getItemDamage());
    }

    @Override
    public int getMetadata(int damage) {
        return MaterialRegistry.blockSlotOfVariant(damage);
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab != CustomMaterials.TAB && tab != CreativeTabs.SEARCH) {
            return;
        }
        for (ItemStack stack : MaterialRegistry.blockStacks) {
            if (!stack.isEmpty()) {
                items.add(stack.copy());
            }
        }
    }
}
