package com.squacks.holograms;

import org.bukkit.Particle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Efectos prefabricados listos para usar. */
public final class EffectPresets {

    private EffectPresets() {
    }

    public static List<String> names() {
        return List.of("fuego", "corazon", "nieve", "magia", "estrella");
    }

    private static ParticleEffect e(String particle, EffectShape shape, int count,
                                    double rx, double ry, double rz,
                                    double speed, double y, double spin, String extra) {
        Particle p = ParticleCompat.find(particle);
        if (p == null) return null;
        ParticleEffect pe = new ParticleEffect(p);
        pe.shape = shape;
        pe.count = count;
        pe.rx = rx;
        pe.ry = ry;
        pe.rz = rz;
        pe.speed = speed;
        pe.yOffset = y;
        pe.spin = spin;
        pe.extra = extra;
        return pe;
    }

    private static List<ParticleEffect> list(ParticleEffect... arr) {
        List<ParticleEffect> l = new ArrayList<>();
        for (ParticleEffect p : arr) if (p != null) l.add(p);
        return l;
    }

    public static List<ParticleEffect> create(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "fuego", "fire" -> list(
                    e("FLAME", EffectShape.BOX, 40, 3, 2, 3, 0.02, 0, 1, null),
                    e("LAVA", EffectShape.BOX, 3, 3, 1, 3, 0, 0, 1, null));
            case "corazon", "heart" -> list(
                    e("DUST", EffectShape.HEART, 90, 5, 6, 5, 0, 0, 0.6, "#FF2060"));
            case "nieve", "snow" -> list(
                    e("SNOWFLAKE", EffectShape.RAIN, 80, 20, 15, 20, 0.08, 0, 1, null));
            case "magia", "magic" -> list(
                    e("ENCHANT", EffectShape.HELIX, 80, 3, 8, 3, 0, 0, 1.5, null),
                    e("WITCH", EffectShape.BOX, 12, 4, 3, 4, 0, 0, 1, null));
            case "estrella", "star" -> list(
                    e("END_ROD", EffectShape.STAR, 80, 5, 6, 5, 0, 0, 1, null));
            default -> null;
        };
    }
}
