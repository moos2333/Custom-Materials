package com.moos2333.custommaterials.util;

public final class Names {

    private Names() {
    }

    public static String pascalCase(String key) {
        StringBuilder result = new StringBuilder(key.length());
        boolean capitalizeNext = true;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c == '_' || c == '-' || c == '.' || c == ' ') {
                capitalizeNext = true;
                continue;
            }
            result.append(capitalizeNext ? Character.toUpperCase(c) : c);
            capitalizeNext = false;
        }
        return result.toString();
    }

    public static String oreDictName(String prefix, String materialKey) {
        return prefix + pascalCase(materialKey);
    }
}
