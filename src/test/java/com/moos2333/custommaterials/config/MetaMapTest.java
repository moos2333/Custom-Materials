package com.moos2333.custommaterials.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MetaMapTest {

    @TempDir
    Path tempDir;

    @Test
    void allocationsAreFrozenAcrossReload() {
        MetaMap map = MetaMap.load(tempDir.toFile());
        assertEquals(0, map.allocate("copper", "ingot", null, false));
        assertEquals(0, map.allocate("copper", "block", null, true));
        assertEquals(1, map.allocate("copper", "ore", null, true));
        assertEquals(1, map.allocate("copper", "nugget", null, false));
        map.save();

        MetaMap reloaded = MetaMap.load(tempDir.toFile());
        assertEquals(0, reloaded.allocate("copper", "ingot", null, false));
        assertEquals(1, reloaded.allocate("copper", "nugget", null, false));
        assertEquals(0, reloaded.allocate("copper", "block", null, true));
        assertEquals(1, reloaded.allocate("copper", "ore", null, true));
        assertEquals(2, reloaded.allocate("tin", "ingot", null, false));
        assertEquals(2, reloaded.allocate("tin", "ore", null, true));
    }

    @Test
    void explicitMetaConflictIsRejected() {
        MetaMap map = MetaMap.load(tempDir.toFile());
        map.allocate("copper", "ingot", 5, false);
        assertThrows(IllegalStateException.class, () -> map.allocate("tin", "ingot", 5, false));
    }

    @Test
    void explicitMetaCannotOverrideFrozenValue() {
        MetaMap map = MetaMap.load(tempDir.toFile());
        map.allocate("copper", "ingot", null, false);
        map.save();

        MetaMap reloaded = MetaMap.load(tempDir.toFile());
        assertThrows(IllegalStateException.class, () -> reloaded.allocate("copper", "ingot", 7, false));
    }
}
