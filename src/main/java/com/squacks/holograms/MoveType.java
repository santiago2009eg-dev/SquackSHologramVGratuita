package com.squacks.holograms;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public enum MoveType {
    FLOAT("flotar", 0.5, "Sube y baja suave"),
    SWAY("balanceo", 1.0, "Va de lado a lado"),
    CIRCLE("orbitar", 3.0, "Gira en un circulo horizontal"),
    SPIN("girar", 0.0, "Gira sobre si mismo (velocidad = vueltas)"),
    PULSE("pulso", 0.2, "Se agranda y se encoge");

    private final String es;
    private final double defaultAmplitude;
    private final String description;

    MoveType(String es, double defaultAmplitude, String description) {
        this.es = es;
        this.defaultAmplitude = defaultAmplitude;
        this.description = description;
    }

    public String es() { return es; }
    public double defaultAmplitude() { return defaultAmplitude; }
    public String description() { return description; }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
    }

    public static MoveType parse(String s) {
        String k = norm(s);
        for (MoveType t : values()) {
            if (norm(t.name()).equals(k) || t.es.equals(k)) return t;
        }
        return null;
    }

    public static List<String> spanishNames() {
        List<String> l = new ArrayList<>();
        for (MoveType t : values()) l.add(t.es);
        return l;
    }
}
