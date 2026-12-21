package com.example.danteinfernus;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Sin implements StringRepresentable {
    LIMBO, LUST, GLUTTONY, GREED, WRATH, HERESY, VIOLENCE, FRAUD, TREACHERY;

    public static final Codec<Sin> CODEC = StringRepresentable.fromEnum(Sin::values);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
