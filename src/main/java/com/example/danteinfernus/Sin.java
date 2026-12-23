package com.example.danteinfernus;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Sin implements StringRepresentable {
    LIMBO("No regeneration from totems or beacons", "+25% XP"),
    LUST("+50% knockback taken", "Constant Speed I"),
    GLUTTONY("Hunger drains 50% faster", "Eat with a full hunger bar; +10% speed for 10s per 2 saturation of the food"),
    GREED("Five inventory slots are sealed", "Your held pickaxe gets +1 Fortune"),
    WRATH("-12.5% damage dealt", "+4 damage while below a third of your health"),
    HERESY("No enchanting and no brewing", "Fire resistance"),
    VIOLENCE("You take 10% of the damage you deal", "Your hits poison (level 1, 3s)"),
    FRAUD("Villagers charge double; neutral mobs may turn on you", "Mobs notice you from half as far"),
    TREACHERY("Constant frost; 1 HP of damage at night in the overworld", "Your hits freeze; +2 damage to frozen targets");

    public static final Codec<Sin> CODEC = StringRepresentable.fromEnum(Sin::values);

    public final String punishment;
    public final String reward;

    Sin(String punishment, String reward) {
        this.punishment = punishment;
        this.reward = reward;
    }

    public String displayName() {
        String name = name();
        return name.charAt(0) + name.substring(1).toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
