package com.moos2333.custommaterials.recipe;

import com.moos2333.custommaterials.CustomMaterials;
import com.moos2333.custommaterials.config.ConfigLoader.Config;
import com.moos2333.custommaterials.config.ConfigLoader.MaterialDef;
import com.moos2333.custommaterials.registry.MaterialRegistry;
import com.moos2333.custommaterials.util.Names;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class RecipeRegistrar {

    private RecipeRegistrar() {
    }

    public static void register(Config config) {
        if (config == null || config.settings == null) {
            return;
        }
        boolean crafting = config.settings.generateCraftingRecipes();
        boolean smelting = config.settings.generateSmeltingRecipes();
        for (MaterialDef material : config.materials) {
            int ingotMeta = MaterialRegistry.metaOf(material.key, "ingot");
            int nuggetMeta = MaterialRegistry.metaOf(material.key, "nugget");
            int blockMeta = MaterialRegistry.metaOf(material.key, "block");
            int oreMeta = MaterialRegistry.metaOf(material.key, "ore");

            if (crafting) {
                String ingotOre = Names.oreDictName("ingot", material.key);
                if (ingotMeta >= 0 && nuggetMeta >= 0 && material.recipe("nugget")) {
                    String nuggetOre = Names.oreDictName("nugget", material.key);
                    shapeless(id(material.key, "nuggets_to_ingot"), new ItemStack(MaterialRegistry.item, 1, ingotMeta),
                            repeat(nuggetOre, 9));
                    shapeless(id(material.key, "ingot_to_nuggets"), new ItemStack(MaterialRegistry.item, 9, nuggetMeta),
                            ingotOre);
                }
                if (ingotMeta >= 0 && blockMeta >= 0 && material.recipe("storage")) {
                    String blockOre = Names.oreDictName("block", material.key);
                    shapeless(id(material.key, "ingots_to_block"), new ItemStack(MaterialRegistry.block, 1, blockMeta),
                            repeat(ingotOre, 9));
                    shapeless(id(material.key, "block_to_ingots"), new ItemStack(MaterialRegistry.item, 9, ingotMeta),
                            blockOre);
                }
            }
            if (smelting && material.recipe("smelt") && oreMeta >= 0) {
                int outputMeta = MaterialRegistry.metaOf(material.key, material.smeltOutput());
                if (outputMeta < 0) {
                    outputMeta = ingotMeta;
                }
                if (outputMeta >= 0) {
                    GameRegistry.addSmelting(
                            new ItemStack(MaterialRegistry.block, 1, oreMeta),
                            new ItemStack(MaterialRegistry.item, 1, outputMeta),
                            material.smeltXP());
                }
            }
        }
    }

    private static void shapeless(ResourceLocation id, ItemStack output, Object... inputs) {
        Ingredient[] ingredients = new Ingredient[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            ingredients[i] = CraftingHelper.getIngredient(inputs[i]);
        }
        GameRegistry.addShapelessRecipe(id, null, output, ingredients);
    }

    private static Object[] repeat(String value, int count) {
        Object[] result = new Object[count];
        for (int i = 0; i < count; i++) {
            result[i] = value;
        }
        return result;
    }

    private static ResourceLocation id(String materialKey, String recipeName) {
        return new ResourceLocation(CustomMaterials.MOD_ID, materialKey + "." + recipeName);
    }
}
