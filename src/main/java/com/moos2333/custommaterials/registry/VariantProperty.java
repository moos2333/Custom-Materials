package com.moos2333.custommaterials.registry;

import com.google.common.base.Optional;
import com.google.common.collect.ImmutableList;
import net.minecraft.block.properties.PropertyHelper;

import java.util.Collection;

public final class VariantProperty extends PropertyHelper<Integer> {

    private final ImmutableList<Integer> allowed;

    private VariantProperty(String name, Collection<Integer> values) {
        super(name, Integer.class);
        this.allowed = ImmutableList.copyOf(values);
    }

    public static VariantProperty create(String name, Collection<Integer> values) {
        return new VariantProperty(name, values);
    }

    @Override
    public Collection<Integer> getAllowedValues() {
        return allowed;
    }

    @Override
    public Optional<Integer> parseValue(String value) {
        try {
            int parsed = Integer.parseInt(value);
            return allowed.contains(parsed) ? Optional.of(parsed) : Optional.absent();
        } catch (NumberFormatException e) {
            return Optional.absent();
        }
    }

    @Override
    public String getName(Integer value) {
        return value.toString();
    }
}
