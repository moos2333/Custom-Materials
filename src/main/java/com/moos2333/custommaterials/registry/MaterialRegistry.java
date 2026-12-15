package com.moos2333.custommaterials.registry;

import com.moos2333.custommaterials.CustomMaterials;
import com.moos2333.custommaterials.config.ConfigLoader;
import com.moos2333.custommaterials.config.ConfigLoader.Config;
import com.moos2333.custommaterials.config.ConfigLoader.MaterialDef;
import com.moos2333.custommaterials.config.MetaMap;
import com.moos2333.custommaterials.util.Names;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MaterialRegistry {

    public static Config config;
    public static MaterialItem item;
    public static Item itemBlock;
    public static MaterialBlock block;

    public static ItemStack[] itemStacks;
    public static ItemStack[] blockStacks;
    public static String[] itemNames;
    public static String[] itemKeys;
    public static String[] blockNames;
    public static int[] itemColors;
    public static int[] blockColors;
    public static String[] itemForms;
    public static String[] blockForms;
    public static int[] blockVariantAtSlot;
    public static int[] blockSlotOfVariant;
    public static boolean[] itemShiny;
    public static boolean[] blockShiny;

    private static final Map<String, Integer> META_BY_ID = new HashMap<>();

    private MaterialRegistry() {
    }

    public static void build(Config config, MetaMap metaMap) {
        MaterialRegistry.config = config;
        META_BY_ID.clear();

        int maxItem = -1;
        int maxBlock = -1;
        List<Integer> blockMetas = new ArrayList<>();
        for (MaterialDef material : config.materials) {
            for (String formName : material.forms) {
                boolean blockForm = ConfigLoader.isBlockForm(formName);
                int meta = metaMap.allocate(material.key, formName, material.meta, blockForm);
                META_BY_ID.put(material.key + "/" + formName, meta);
                if (blockForm) {
                    blockMetas.add(meta);
                    maxBlock = Math.max(maxBlock, meta);
                } else {
                    maxItem = Math.max(maxItem, meta);
                }
            }
        }
        if (blockMetas.size() > 16) {
            throw new IllegalStateException("More than 16 block variants for one block ID ("
                    + blockMetas.size() + "); split them across multiple block IDs");
        }
        blockVariantAtSlot = new int[16];
        Arrays.fill(blockVariantAtSlot, -1);
        blockSlotOfVariant = new int[maxBlock + 1];
        Arrays.fill(blockSlotOfVariant, -1);
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < blockMetas.size(); i++) {
            int variant = blockMetas.get(i);
            blockVariantAtSlot[i] = variant;
            blockSlotOfVariant[variant] = i;
            slots.add(i);
        }
        MaterialBlock.configureVariants(slots);
        item = new MaterialItem();
        block = new MaterialBlock();

        itemStacks = emptyStacks(maxItem);
        blockStacks = emptyStacks(maxBlock);
        itemNames = new String[maxItem + 1];
        itemKeys = new String[maxItem + 1];
        blockNames = new String[maxBlock + 1];
        itemColors = new int[maxItem + 1];
        blockColors = new int[maxBlock + 1];
        String[] itemOreNames = new String[maxItem + 1];
        String[] blockOreNames = new String[maxBlock + 1];
        itemForms = new String[maxItem + 1];
        blockForms = new String[maxBlock + 1];
        itemShiny = new boolean[maxItem + 1];
        blockShiny = new boolean[maxBlock + 1];

        for (MaterialDef material : config.materials) {
            for (String formName : material.forms) {
                int meta = META_BY_ID.get(material.key + "/" + formName);
                String oreName = Names.oreDictName(formName, material.key);
                String displayName = material.displayName + " " + Names.pascalCase(formName);
                if (ConfigLoader.isBlockForm(formName)) {
                    blockStacks[meta] = new ItemStack(block, 1, meta);
                    blockNames[meta] = displayName;
                    blockColors[meta] = material.color();
                    blockOreNames[meta] = oreName;
                    blockForms[meta] = formName;
                    blockShiny[meta] = material.shiny();
                } else {
                    itemStacks[meta] = new ItemStack(item, 1, meta);
                    itemNames[meta] = displayName;
                    itemKeys[meta] = "item." + CustomMaterials.MOD_ID + ".material." + meta;
                    itemColors[meta] = material.color();
                    itemOreNames[meta] = oreName;
                    itemForms[meta] = formName;
                    itemShiny[meta] = material.shiny();
                }
            }
        }

        GameRegistry.findRegistry(Item.class).register(item);
        GameRegistry.findRegistry(Block.class).register(block);
        itemBlock = new ItemMaterialBlock(block);
        GameRegistry.findRegistry(Item.class).register(itemBlock);

        for (ItemStack stack : itemStacks) {
            if (!stack.isEmpty()) {
                OreDictionary.registerOre(itemOreNames[stack.getItemDamage()], stack);
            }
        }
        for (ItemStack stack : blockStacks) {
            if (!stack.isEmpty()) {
                OreDictionary.registerOre(blockOreNames[stack.getItemDamage()], stack);
            }
        }
        metaMap.save();
    }

    public static int metaOf(String materialKey, String formName) {
        Integer meta = META_BY_ID.get(materialKey + "/" + formName);
        return meta == null ? -1 : meta;
    }

    public static boolean itemShiny(int meta) {
        return inBounds(itemShiny, meta) && itemShiny[meta];
    }

    public static boolean blockShiny(int variant) {
        return inBounds(blockShiny, variant) && blockShiny[variant];
    }

    public static int blockVariantAtSlot(int slot) {
        return inBounds(blockVariantAtSlot, slot) && blockVariantAtSlot[slot] >= 0 ? blockVariantAtSlot[slot] : 0;
    }

    public static int blockSlotOfVariant(int variant) {
        return inBounds(blockSlotOfVariant, variant) && blockSlotOfVariant[variant] >= 0 ? blockSlotOfVariant[variant] : 0;
    }

    public static boolean hasItemVariants() {
        return itemStacks != null && itemStacks.length > 0;
    }

    public static boolean hasBlockVariants() {
        return blockStacks != null && blockStacks.length > 0;
    }

    public static int firstItemMeta() {
        for (int i = 0; i < itemStacks.length; i++) {
            if (!itemStacks[i].isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public static int firstBlockMeta() {
        for (int i = 0; i < blockStacks.length; i++) {
            if (!blockStacks[i].isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public static String itemName(int meta) {
        return inBounds(itemNames, meta) ? itemNames[meta] : CustomMaterials.MOD_NAME;
    }

    public static String itemKey(int meta) {
        return inBounds(itemKeys, meta) ? itemKeys[meta] : CustomMaterials.MOD_NAME;
    }

    public static String blockName(int meta) {
        return inBounds(blockNames, meta) ? blockNames[meta] : CustomMaterials.MOD_NAME;
    }

    public static int itemColor(int meta) {
        return inBounds(itemColors, meta) ? itemColors[meta] : 0xFFFFFF;
    }

    public static int blockColor(int meta) {
        return inBounds(blockColors, meta) ? blockColors[meta] : 0xFFFFFF;
    }

    public static String itemForm(int meta) {
        return inBounds(itemForms, meta) ? itemForms[meta] : "ingot";
    }

    public static String blockForm(int meta) {
        return inBounds(blockForms, meta) ? blockForms[meta] : "block";
    }

    private static ItemStack[] emptyStacks(int maxMeta) {
        ItemStack[] stacks = new ItemStack[maxMeta + 1];
        Arrays.fill(stacks, ItemStack.EMPTY);
        return stacks;
    }

    private static boolean inBounds(Object[] array, int index) {
        return index >= 0 && index < array.length;
    }

    private static boolean inBounds(int[] array, int index) {
        return index >= 0 && index < array.length;
    }

    private static boolean inBounds(boolean[] array, int index) {
        return index >= 0 && index < array.length;
    }
}
