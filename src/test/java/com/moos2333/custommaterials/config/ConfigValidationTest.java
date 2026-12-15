package com.moos2333.custommaterials.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigValidationTest {

    @TempDir
    Path tempDir;

    @Test
    void duplicateFormInMaterialIsRejected() throws IOException {
        String json = "{\n"
                + "  \"schemaVersion\": 3,\n"
                + "  \"settings\": {},\n"
                + "  \"forms\": [\"ingot\", \"nugget\"],\n"
                + "  \"materials\": [\n"
                + "    {\n"
                + "      \"key\": \"copper\",\n"
                + "      \"displayName\": \"Copper\",\n"
                + "      \"color\": \"#D98B5A\",\n"
                + "      \"forms\": [\"ingot\", \"ingot\"]\n"
                + "    }\n"
                + "  ]\n"
                + "}";
        Path dir = tempDir.resolve("custommaterials");
        assertTrue(dir.toFile().mkdirs());
        Files.write(dir.resolve("materials.json"), json.getBytes(StandardCharsets.UTF_8));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> ConfigLoader.load(tempDir.toFile()));
        assertTrue(error.getMessage().contains("more than once"));
    }
}
