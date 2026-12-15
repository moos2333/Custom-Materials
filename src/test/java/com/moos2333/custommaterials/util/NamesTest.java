package com.moos2333.custommaterials.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NamesTest {

    @Test
    void pascalCaseHandlesSeparators() {
        assertEquals("Copper", Names.pascalCase("copper"));
        assertEquals("CopperAlloy", Names.pascalCase("copper_alloy"));
        assertEquals("DeepIron", Names.pascalCase("deep-iron"));
    }

    @Test
    void oreDictNameFollowsForgeConvention() {
        assertEquals("ingotCopper", Names.oreDictName("ingot", "copper"));
        assertEquals("blockCopperAlloy", Names.oreDictName("block", "copper_alloy"));
    }
}
