package com.moos2333.custommaterials.registry;

import net.minecraft.init.Bootstrap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VariantPropertyTest {

    @Test
    void onlyConfiguredMetadataValuesAreAllowed() {
        VariantProperty property = VariantProperty.create("variant", Arrays.asList(0, 5, 9));
        assertEquals(3, property.getAllowedValues().size());
        assertTrue(property.getAllowedValues().contains(5));
        assertFalse(property.getAllowedValues().contains(1));
        assertEquals("5", property.getName(5));
        assertTrue(property.parseValue("5").isPresent());
        assertFalse(property.parseValue("1").isPresent());
    }

    @Test
    @Timeout(30)
    void blockStateConstructionIsFastWithSparseVariants() {
        if (!Bootstrap.isRegistered()) {
            Bootstrap.register();
        }
        MaterialBlock.configureVariants(Arrays.asList(0, 1));
        MaterialBlock block = new MaterialBlock();
        assertEquals(1, block.getMetaFromState(block.getStateFromMeta(1)));
        assertEquals(0, block.getMetaFromState(block.getStateFromMeta(99)));
    }
}
