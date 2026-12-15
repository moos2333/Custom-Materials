package com.moos2333.custommaterials;

import com.moos2333.custommaterials.config.ConfigLoader.Config;
import com.moos2333.custommaterials.config.ConfigLoader;
import com.moos2333.custommaterials.config.MetaMap;
import com.moos2333.custommaterials.proxy.ClientProxy;
import com.moos2333.custommaterials.proxy.ServerProxy;
import com.moos2333.custommaterials.registry.MaterialRegistry;
import com.moos2333.custommaterials.recipe.RecipeRegistrar;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = CustomMaterials.MOD_ID, name = CustomMaterials.MOD_NAME, version = CustomMaterials.VERSION)
public final class CustomMaterials {

    public static final String MOD_ID = "custommaterials";
    public static final String MOD_NAME = "Custom Materials";
    public static final String VERSION = "0.1.1";

    @Mod.Instance(MOD_ID)
    public static CustomMaterials instance;

    @SidedProxy(clientSide = "com.moos2333.custommaterials.proxy.ClientProxy", serverSide = "com.moos2333.custommaterials.proxy.ServerProxy")
    public static ServerProxy proxy;

    public static final CreativeTabs TAB = new CreativeTabs(MOD_ID) {
        @Override
        public ItemStack createIcon() {
            if (MaterialRegistry.hasItemVariants()) {
                int meta = MaterialRegistry.firstItemMeta();
                if (meta >= 0) {
                    return new ItemStack(MaterialRegistry.item, 1, meta);
                }
            }
            if (MaterialRegistry.hasBlockVariants()) {
                int meta = MaterialRegistry.firstBlockMeta();
                if (meta >= 0) {
                    return new ItemStack(MaterialRegistry.block, 1, meta);
                }
            }
            return new ItemStack(Items.IRON_INGOT);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        java.io.File configDir = event.getSuggestedConfigurationFile().getParentFile();
        Config config = ConfigLoader.load(configDir);
        MetaMap metaMap = MetaMap.load(configDir);
        MaterialRegistry.build(config, metaMap);
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        RecipeRegistrar.register(MaterialRegistry.config);
        proxy.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit();
    }
}
