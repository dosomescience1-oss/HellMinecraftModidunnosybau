package com.example.danteinfernus.layer;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/** The nine circles. The dimension of each one is danteinfernus:<id>. */
public enum Layer {
    LIMBO("Circle of wandering, longing souls", 0xE8F0F2, 0xA9C7D1, Style.MIST),
    LUST("Circle of eternal, howling storms", 0xF3D1FF, 0xB04BFF, Style.SWIRL),
    GLUTTONY("Circle of endless, freezing mire", 0xC9D6A8, 0x7E9A4A, Style.FALL),
    GREED("Circle of crushing, gilded weight", 0xFFF2A0, 0xFFC21F, Style.RISE),
    WRATH("Circle of boiling, savage blood", 0xC9D9C0, 0x4D6B45, Style.RISE),
    HERESY("Circle of burning, iron tombs", 0xFFD0D0, 0xE02A2A, Style.RISE),
    VIOLENCE("Circle of weeping, crimson rivers", 0xFFB3A0, 0xC22A1A, Style.FALL),
    FRAUD("Circle of shadowed, shifting pits", 0xE3FFB0, 0x8CCB2E, Style.MIST),
    TREACHERY("Circle of silent, frozen lake", 0xF0FBFF, 0x66B8FF, Style.FALL);

    /** How the particles of the arrival effect move. */
    public enum Style { MIST, SWIRL, RISE, FALL }

    public final String subtitle;
    public final int titleColor;   // RGB colour of the name on screen
    public final int effectColor;  // RGB colour of the particles and light
    public final Style style;

    Layer(String subtitle, int titleColor, int effectColor, Style style) {
        this.subtitle = subtitle;
        this.titleColor = titleColor;
        this.effectColor = effectColor;
        this.style = style;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The name shown on screen: "Limbo", "Lust", ... */
    public String displayName() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }

    public static Optional<Layer> ofDimension(ResourceLocation dimension) {
        if (!"danteinfernus".equals(dimension.getNamespace())) return Optional.empty();
        for (Layer l : values()) if (l.id().equals(dimension.getPath())) return Optional.of(l);
        return Optional.empty();
    }

    public static Optional<Layer> byName(String name) {
        try {
            return Optional.of(valueOf(name.toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
