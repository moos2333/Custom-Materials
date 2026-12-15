package com.moos2333.custommaterials.config;

import com.google.gson.Gson;
import com.moos2333.custommaterials.config.ConfigLoader.MaterialDef;
import com.moos2333.custommaterials.util.Names;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigColorTest {

    private final Gson gson = new Gson();

    @Test
    void colorAcceptsHexStringsAndIntegers() {
        assertEquals(0xD98B5A, parse("#D98B5A"));
        assertEquals(0x12AB34, parse("0x12AB34"));
        assertEquals(0xFF0000, parse(16711680));
        assertEquals(0xFFFFFF, parse(null));
    }

    @Test
    void malformedColorIsRejected() {
        MaterialDef material = gson.fromJson("{\"color\":\"#GGG000\"}", MaterialDef.class);
        assertThrows(IllegalStateException.class, material::color);
        MaterialDef tooLong = gson.fromJson("{\"color\":\"0x12345678\"}", MaterialDef.class);
        assertThrows(IllegalStateException.class, tooLong::color);
    }

    @Test
    void oreDictNameIsDerivedFromFormName() {
        assertEquals("ingotCopper", Names.oreDictName("ingot", "copper"));
        assertEquals("nuggetCopper", Names.oreDictName("nugget", "copper"));
        assertEquals("blockCopper", Names.oreDictName("block", "copper"));
        assertEquals("oreCopper", Names.oreDictName("ore", "copper"));
    }

    private int parse(Object color) {
        MaterialDef material = gson.fromJson(color == null
                ? "{}"
                : "{\"color\":" + (color instanceof String ? "\"" + color + "\"" : color) + "}",
                MaterialDef.class);
        return material.color();
    }
}
