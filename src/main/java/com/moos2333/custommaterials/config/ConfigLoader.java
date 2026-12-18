package com.moos2333.custommaterials.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.moos2333.custommaterials.CustomMaterials;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class ConfigLoader {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Pattern KEY = Pattern.compile("[a-z][a-z0-9_]*");
    private static final Set<String> ALLOWED_FORMS = new HashSet<>(Arrays.asList("block", "ingot", "nugget", "ore"));
    private static final int MAX_META = Short.MAX_VALUE;

    private ConfigLoader() {
    }

    public static Config load(File configDir) {
        File root = new File(configDir, CustomMaterials.MOD_ID);
        if (!root.exists() && !root.mkdirs()) {
            throw new IllegalStateException("Cannot create config directory: " + root);
        }
        File file = new File(root, "materials.json");
        if (!file.exists()) {
            write(file, defaultJson());
        }
        String json;
        try {
            json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
        Config config;
        try {
            config = GSON.fromJson(json, Config.class);
        } catch (JsonSyntaxException e) {
            throw new IllegalStateException("Invalid JSON in " + file, e);
        }
        validate(config, file);
        return config;
    }

    private static void validate(Config config, File file) {
        if (config == null) {
            throw fail(file, "config is empty");
        }
        if (config.schemaVersion != 3) {
            throw fail(file, "unsupported schemaVersion " + config.schemaVersion + ", expected 3");
        }
        if (config.settings == null) {
            config.settings = new Settings();
        }
        if (config.forms == null || config.forms.isEmpty()) {
            throw fail(file, "'forms' must list at least one form");
        }
        Set<String> forms = new HashSet<>();
        for (String form : config.forms) {
            if (form == null || !ALLOWED_FORMS.contains(form)) {
                throw fail(file, "form '" + form + "' is not enabled; allowed: block, ingot, nugget, ore");
            }
            if (!forms.add(form)) {
                throw fail(file, "duplicate form '" + form + "'");
            }
        }
        if (config.materials == null || config.materials.isEmpty()) {
            throw fail(file, "'materials' must contain at least one material");
        }
        Set<String> seen = new HashSet<>();
        int blockVariants = 0;
        for (MaterialDef material : config.materials) {
            if (material == null || material.key == null || !KEY.matcher(material.key).matches()) {
                throw fail(file, "material key must match " + KEY.pattern());
            }
            if (!seen.add(material.key)) {
                throw fail(file, "duplicate material key '" + material.key + "'");
            }
            if (material.displayName == null || material.displayName.trim().isEmpty()) {
                throw fail(file, "material '" + material.key + "' needs a displayName");
            }
            if (material.forms == null || material.forms.isEmpty()) {
                throw fail(file, "material '" + material.key + "' needs at least one form");
            }
            Set<String> materialForms = new HashSet<>();
            for (String form : material.forms) {
                if (!forms.contains(form)) {
                    throw fail(file, "material '" + material.key + "' uses form '" + form + "' not enabled globally");
                }
                if (!materialForms.add(form)) {
                    throw fail(file, "material '" + material.key + "' lists form '" + form + "' more than once");
                }
                if (isBlockForm(form)) {
                    blockVariants++;
                }
            }
            if (material.forms.contains("ore") && !material.forms.contains("ingot")) {
                throw fail(file, "material '" + material.key + "' has ore but no ingot; smelting needs an ingot output");
            }
            String output = material.smeltOutput();
            if (!forms.contains(output) || isBlockForm(output)) {
                throw fail(file, "material '" + material.key + "' has invalid smeltOutput '" + output
                        + "'; expected ingot or nugget");
            }
            if (material.meta != null && (material.meta < 0 || material.meta > MAX_META)) {
                throw fail(file, "material '" + material.key + "' has meta out of range [0, " + MAX_META + "]");
            }
            material.color();
        }
        if (blockVariants > 16) {
            throw fail(file, "more than 16 block variants (" + blockVariants
                    + "); one block ID can only expose 16 metadata slots");
        }
    }

    public static boolean isBlockForm(String form) {
        return "block".equals(form) || "ore".equals(form);
    }

    static int parseColor(Object value) {
        if (value == null) {
            return 0xFFFFFF;
        }
        if (value instanceof Number) {
            long number = ((Number) value).longValue();
            if (number < 0 || number > 0xFFFFFF) {
                throw new IllegalStateException("Invalid color '" + value + "'; expected 0..0xFFFFFF");
            }
            return (int) number;
        }
        String text = value.toString().trim();
        if (text.startsWith("#")) {
            text = text.substring(1);
        } else if (text.regionMatches(true, 0, "0x", 0, 2)) {
            text = text.substring(2);
        }
        try {
            if (text.length() != 6) {
                throw new NumberFormatException();
            }
            return (int) Long.parseLong(text, 16);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid color '" + value + "'; use #RRGGBB (6 hex digits)");
        }
    }

    private static IllegalStateException fail(File file, String message) {
        return new IllegalStateException("Invalid " + file + ": " + message);
    }

    private static void write(File file, String content) {
        try {
            Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write " + file, e);
        }
    }

    private static String defaultJson() {
        return "{\n"
                + "  \"schemaVersion\": 3,\n"
                + "  \"settings\": {\n"
                + "    \"generateCraftingRecipes\": true,\n"
                + "    \"generateSmeltingRecipes\": true\n"
                + "  },\n"
                + "  \"forms\": [\"ingot\", \"nugget\", \"block\", \"ore\"],\n"
                + "  \"materials\": [\n"
                + "    {\n"
                + "      \"key\": \"copper\",\n"
                + "      \"displayName\": \"Copper\",\n"
                + "      \"color\": \"#D98B5A\",\n"
                + "      \"forms\": [\"ingot\", \"nugget\", \"block\", \"ore\"],\n"
                + "      \"shiny\": false,\n"
                + "      \"smeltOutput\": \"ingot\",\n"
                + "      \"smeltXP\": 0.7,\n"
                + "      \"recipes\": { \"nugget\": true, \"storage\": true, \"smelt\": true }\n"
                + "    },\n"
                + "    {\n"
                + "      \"key\": \"titanium\",\n"
                + "      \"displayName\": \"Titanium\",\n"
                + "      \"color\": \"#B8BCC4\",\n"
                + "      \"forms\": [\"ingot\", \"nugget\", \"block\", \"ore\"],\n"
                + "      \"shiny\": true,\n"
                + "      \"smeltOutput\": \"ingot\",\n"
                + "      \"smeltXP\": 0.9,\n"
                + "      \"recipes\": { \"nugget\": true, \"storage\": true, \"smelt\": true }\n"
                + "    }\n"
                + "  ]\n"
                + "}\n";
    }

    public static final class Config {
        public int schemaVersion;
        public Settings settings;
        public List<String> forms;
        public List<MaterialDef> materials;
    }

    public static final class Settings {
        public Boolean generateCraftingRecipes = true;
        public Boolean generateSmeltingRecipes = true;

        public boolean generateCraftingRecipes() {
            return generateCraftingRecipes == null || generateCraftingRecipes;
        }

        public boolean generateSmeltingRecipes() {
            return generateSmeltingRecipes == null || generateSmeltingRecipes;
        }
    }

    public static final class MaterialDef {
        public String key;
        public String displayName;
        public Integer meta;
        public List<String> forms;
        public Object color;
        public Map<String, Boolean> recipes;
        public Boolean shiny;
        public String smeltOutput;
        public Float smeltXP;

        private transient Integer resolvedColor;

        public int color() {
            if (resolvedColor == null) {
                resolvedColor = ConfigLoader.parseColor(color);
            }
            return resolvedColor;
        }

        public String smeltOutput() {
            return smeltOutput == null || smeltOutput.trim().isEmpty() ? "ingot" : smeltOutput;
        }

        public float smeltXP() {
            return smeltXP == null ? 0.7F : smeltXP;
        }

        public boolean shiny() {
            return shiny != null && shiny;
        }

        public boolean recipe(String name) {
            Boolean value = recipes == null ? null : recipes.get(name);
            return value == null || value;
        }
    }
}
