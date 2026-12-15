package com.moos2333.custommaterials.config;

import com.moos2333.custommaterials.CustomMaterials;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class MetaMap {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int MAX_META = Short.MAX_VALUE;

    private final File file;
    private final Map<String, Integer> entries = new LinkedHashMap<>();
    private final Set<Integer> itemMetas = new HashSet<>();
    private final Set<Integer> blockMetas = new HashSet<>();
    private int maxItem = -1;
    private int maxBlock = -1;
    private boolean dirty;

    private MetaMap(File file) {
        this.file = file;
    }

    public static MetaMap load(File configDir) {
        File root = new File(configDir, CustomMaterials.MOD_ID);
        if (!root.exists() && !root.mkdirs()) {
            throw new IllegalStateException("Cannot create config directory: " + root);
        }
        MetaMap map = new MetaMap(new File(root, "meta-map.json"));
        if (!map.file.exists()) {
            return map;
        }
        try {
            String json = new String(Files.readAllBytes(map.file.toPath()), StandardCharsets.UTF_8);
            JsonObject object = new JsonParser().parse(json).getAsJsonObject();
            for (Map.Entry<String, com.google.gson.JsonElement> entry : object.entrySet()) {
                int meta = entry.getValue().getAsInt();
                if (meta < 0 || meta > MAX_META) {
                    throw new IllegalStateException("Invalid metadata " + meta + " for " + entry.getKey());
                }
                map.entries.put(entry.getKey(), meta);
                map.updateMax(entry.getKey(), meta);
            }
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Cannot read " + map.file, e);
        }
        return map;
    }

    public int allocate(String key, String form, Integer explicitMeta, boolean isBlock) {
        String id = key + "/" + form;
        Integer existing = entries.get(id);
        if (existing != null) {
            if (explicitMeta != null && explicitMeta != existing) {
                throw new IllegalStateException("Metadata for " + id + " is frozen at " + existing
                        + ", config requests " + explicitMeta);
            }
            return existing;
        }
        int chosen = explicitMeta != null ? explicitMeta : (isBlock ? maxBlock : maxItem) + 1;
        if (chosen < 0 || chosen > MAX_META) {
            throw new IllegalStateException("No metadata slot left for " + id);
        }
        if ((isBlock ? blockMetas : itemMetas).contains(chosen)) {
            throw new IllegalStateException("Metadata " + chosen + " is already used, cannot assign it to " + id);
        }
        entries.put(id, chosen);
        dirty = true;
        updateMax(id, chosen);
        return chosen;
    }

    public void save() {
        if (!dirty && file.exists()) {
            return;
        }
        JsonObject object = new JsonObject();
        for (Map.Entry<String, Integer> entry : entries.entrySet()) {
            object.addProperty(entry.getKey(), entry.getValue());
        }
        try {
            Files.write(file.toPath(), GSON.toJson(object).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write " + file, e);
        }
        dirty = false;
    }

    private void updateMax(String id, int meta) {
        if (isBlockEntry(id)) {
            maxBlock = Math.max(maxBlock, meta);
            blockMetas.add(meta);
        } else {
            maxItem = Math.max(maxItem, meta);
            itemMetas.add(meta);
        }
    }

    private static boolean isBlockEntry(String id) {
        return id.endsWith("/block") || id.endsWith("/ore");
    }
}
