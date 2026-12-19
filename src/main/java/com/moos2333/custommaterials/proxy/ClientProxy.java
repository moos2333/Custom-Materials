package com.moos2333.custommaterials.proxy;

import com.moos2333.custommaterials.CustomMaterials;
import com.moos2333.custommaterials.registry.MaterialBlock;
import com.moos2333.custommaterials.registry.MaterialRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraftforge.client.model.ModelLoader;

public final class ClientProxy extends ServerProxy {

    private static final ModelResourceLocation INGOT = new ModelResourceLocation(CustomMaterials.MOD_ID + ":ingot", "inventory");
    private static final ModelResourceLocation INGOT_SHINY = new ModelResourceLocation(CustomMaterials.MOD_ID + ":ingot_shiny", "inventory");
    private static final ModelResourceLocation NUGGET = new ModelResourceLocation(CustomMaterials.MOD_ID + ":nugget", "inventory");
    private static final ModelResourceLocation STORAGE = new ModelResourceLocation(CustomMaterials.MOD_ID + ":storage", "normal");
    private static final ModelResourceLocation STORAGE_SHINY = new ModelResourceLocation(CustomMaterials.MOD_ID + ":storage_shiny", "normal");
    private static final ModelResourceLocation ORE = new ModelResourceLocation(CustomMaterials.MOD_ID + ":ore", "normal");
    private static final ModelResourceLocation ORE_SHINY = new ModelResourceLocation(CustomMaterials.MOD_ID + ":ore_shiny", "normal");
    private static final ModelResourceLocation STORAGE_ITEM = new ModelResourceLocation(CustomMaterials.MOD_ID + ":storage", "inventory");
    private static final ModelResourceLocation STORAGE_SHINY_ITEM = new ModelResourceLocation(CustomMaterials.MOD_ID + ":storage_shiny", "inventory");
    private static final ModelResourceLocation ORE_ITEM = new ModelResourceLocation(CustomMaterials.MOD_ID + ":ore", "inventory");
    private static final ModelResourceLocation ORE_SHINY_ITEM = new ModelResourceLocation(CustomMaterials.MOD_ID + ":ore_shiny", "inventory");

    @Override
    public void preInit() {
        if (MaterialRegistry.item == null || MaterialRegistry.itemBlock == null || MaterialRegistry.block == null) {
            return;
        }
        ModelLoader.registerItemVariants(MaterialRegistry.item, INGOT, INGOT_SHINY, NUGGET);
        for (int meta = 0; meta < MaterialRegistry.itemStacks.length; meta++) {
            if (MaterialRegistry.itemStacks[meta].isEmpty()) {
                continue;
            }
            ModelResourceLocation model;
            if ("nugget".equals(MaterialRegistry.itemForm(meta))) {
                model = NUGGET;
            } else {
                model = MaterialRegistry.itemShiny(meta) ? INGOT_SHINY : INGOT;
            }
            ModelLoader.setCustomModelResourceLocation(MaterialRegistry.item, meta, model);
        }

        ModelLoader.registerItemVariants(MaterialRegistry.itemBlock, STORAGE_ITEM, STORAGE_SHINY_ITEM, ORE_ITEM, ORE_SHINY_ITEM);
        for (int meta = 0; meta < MaterialRegistry.blockStacks.length; meta++) {
            if (MaterialRegistry.blockStacks[meta].isEmpty()) {
                continue;
            }
            ModelResourceLocation model;
            if ("ore".equals(MaterialRegistry.blockForm(meta))) {
                model = MaterialRegistry.blockShiny(meta) ? ORE_SHINY_ITEM : ORE_ITEM;
            } else {
                model = MaterialRegistry.blockShiny(meta) ? STORAGE_SHINY_ITEM : STORAGE_ITEM;
            }
            ModelLoader.setCustomModelResourceLocation(MaterialRegistry.itemBlock, meta, model);
        }

        ModelLoader.setCustomStateMapper(MaterialRegistry.block, new StateMapperBase() {
            @Override
            protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                int slot = state.getValue(MaterialBlock.VARIANT);
                int variant = MaterialRegistry.blockVariantAtSlot(slot);
                if ("ore".equals(MaterialRegistry.blockForm(variant))) {
                    return MaterialRegistry.blockShiny(variant) ? ORE_SHINY : ORE;
                }
                return MaterialRegistry.blockShiny(variant) ? STORAGE_SHINY : STORAGE;
            }
        });
    }

    @Override
    public void init() {
        if (MaterialRegistry.item == null || MaterialRegistry.itemBlock == null || MaterialRegistry.block == null) {
            return;
        }
        Minecraft.getMinecraft().getItemColors().registerItemColorHandler(
                (stack, tintIndex) -> tintIndex == 1
                        ? 0xFFFFFF
                        : MaterialRegistry.itemColor(stack.getItemDamage()),
                MaterialRegistry.item);
        Minecraft.getMinecraft().getItemColors().registerItemColorHandler(
                (stack, tintIndex) -> tintIndex == 1
                        && "ore".equals(MaterialRegistry.blockForm(stack.getItemDamage()))
                        ? 0xFFFFFF
                        : MaterialRegistry.itemColor(stack.getItemDamage()),
                MaterialRegistry.itemBlock);
        Minecraft.getMinecraft().getBlockColors().registerBlockColorHandler(
                (state, world, pos, tintIndex) -> tintIndex == 1
                        ? 0xFFFFFF
                        : MaterialRegistry.blockColor(MaterialRegistry.blockVariantAtSlot(state.getValue(MaterialBlock.VARIANT))),
                MaterialRegistry.block);
    }
}
