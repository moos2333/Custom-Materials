package com.moos2333.custommaterials.registry;

import com.moos2333.custommaterials.CustomMaterials;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.NonNullList;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class MaterialBlock extends Block {

    public static IProperty<Integer> VARIANT = VariantProperty.create("variant", Collections.singletonList(0));
    private static Set<Integer> allowedVariants = Collections.singleton(0);
    private static int defaultVariant = 0;

    public static void configureVariants(Collection<Integer> metas) {
        Collection<Integer> values = metas.isEmpty() ? Collections.singletonList(0) : metas;
        VARIANT = VariantProperty.create("variant", values);
        allowedVariants = new HashSet<>(values);
        defaultVariant = values.iterator().next();
    }

    private static int firstVariant() {
        return defaultVariant;
    }

    public MaterialBlock() {
        super(Material.IRON);
        setRegistryName(CustomMaterials.MOD_ID, "material_block");
        setTranslationKey(CustomMaterials.MOD_ID + ".material_block");
        setCreativeTab(CustomMaterials.TAB);
        setHardness(3.0F);
        setResistance(5.0F);
        setSoundType(SoundType.METAL);
        setDefaultState(blockState.getBaseState().withProperty(VARIANT, firstVariant()));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, VARIANT);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        if (!allowedVariants.contains(meta)) {
            meta = firstVariant();
        }
        return getDefaultState().withProperty(VARIANT, meta);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(VARIANT);
    }

    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return MaterialRegistry.blockVariantAtSlot(state.getValue(VARIANT));
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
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
