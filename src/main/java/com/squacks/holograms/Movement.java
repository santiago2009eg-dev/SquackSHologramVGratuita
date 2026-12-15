package com.squacks.holograms;

import java.util.LinkedHashMap;
import java.util.Map;

/** Un movimiento aplicado a un holograma. Se pueden combinar varios a la vez. */
public class Movement {

    public MoveType type;
    public double speed = 1.0;
    public double amplitude;

    public Movement(MoveType type) {
        this.type = type;
        this.amplitude = type.defaultAmplitude();
    }

    private static void scaleAll(Motion m, double f) {
        f = Math.max(0.01, f);
        m.sx *= f;
        m.sy *= f;
        m.sz *= f;
    }

    /** Suma el efecto de este movimiento en el instante t (segundos). */
    public void apply(double t, Motion m) {
        double a = t * speed;
        double A = amplitude;
        switch (type) {
            case FLOAT -> m.y += A * Math.sin(a);
            case SWAY -> m.x += A * Math.sin(a);
            case CIRCLE -> {
                m.x += A * Math.cos(a);
                m.z += A * Math.sin(a);
            }
            case SPIN -> m.yaw += t * speed * 90;
            case PULSE -> scaleAll(m, 1 + A * Math.sin(a));
        }
    }

    public Map<String, Object> serialize() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type.name());
        m.put("speed", speed);
        m.put("amplitude", amplitude);
        return m;
    }

    public static Movement deserialize(Map<?, ?> m) {
        Object name = m.get("type");
        if (name == null) return null;
        MoveType t;
        try {
            t = MoveType.valueOf(name.toString());
        } catch (IllegalArgumentException e) {
            return null; // movimiento de la version completa: no existe aqui
        }
        Movement mv = new Movement(t);
        Object sp = m.get("speed");
        Object am = m.get("amplitude");
        if (sp instanceof Number n) mv.speed = n.doubleValue();
        if (am instanceof Number n) mv.amplitude = n.doubleValue();
        return mv;
    }
}
