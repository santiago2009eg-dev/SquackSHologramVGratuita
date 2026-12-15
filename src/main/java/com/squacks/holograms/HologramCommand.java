package com.squacks.holograms;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class HologramCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static final List<String> SUBS = List.of(
            "create", "delete", "list", "info", "tp", "movehere", "addline", "setline", "removeline",
            "scale", "billboard", "bg", "shadow", "seethrough", "align", "viewrange", "linewidth",
            "rotate", "effect", "move", "presets", "reload", "help");

    private final SquackSHolograms plugin;
    private final HologramManager mgr;

    public HologramCommand(SquackSHolograms plugin) {
        this.plugin = plugin;
        this.mgr = plugin.getManager();
    }

    // ---------- Utilidades ----------

    private static String esc(String s) {
        return MM.escapeTags(s);
    }

    private void msg(CommandSender s, String m) {
        s.sendMessage(MM.deserialize("<gradient:#ff5555:#ffaa00><bold>SquackS</bold></gradient> <dark_gray>»</dark_gray> " + m));
    }

    private void raw(CommandSender s, String m) {
        s.sendMessage(MM.deserialize(m));
    }

    private static String join(String[] a, int from) {
        return String.join(" ", Arrays.copyOfRange(a, from, a.length));
    }

    private static void need(String[] a, int n) {
        if (a.length < n) throw new IllegalArgumentException("uso");
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static List<String> indexList(int size) {
        List<String> l = new ArrayList<>();
        for (int i = 1; i <= size; i++) l.add(String.valueOf(i));
        return l;
    }

    private static int parseBg(String s) {
        if (s.equalsIgnoreCase("none")) return 0;
        String hex = s.startsWith("#") ? s.substring(1) : s;
        if (hex.length() == 6) return (0x80 << 24) | Integer.parseInt(hex, 16);
        if (hex.length() == 8) return (int) Long.parseLong(hex, 16);
        throw new IllegalArgumentException("bg");
    }

    private static List<String> filter(List<String> options, String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        return options.stream().filter(o -> o.toLowerCase(Locale.ROOT).startsWith(p)).collect(Collectors.toList());
    }

    // ---------- Comandos ----------

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (a.length == 0) {
            help(s);
            return true;
        }
        String sub = a[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help", "ayuda" -> help(s);
            case "list", "lista" -> list(s);
            case "presets", "efectos" -> presets(s);
            case "reload" -> {
                mgr.reload();
                msg(s, "<green>Configuración y hologramas recargados.");
            }
            case "create", "crear" -> create(s, a);
            case "effect", "efecto" -> effect(s, a);
            case "move", "mover", "movimiento" -> move(s, a);
            default -> edit(s, sub, a);
        }
        return true;
    }

    private void help(CommandSender s) {
        msg(s, "<yellow>SquackSHologramVGratuita <gray>- versión gratuita");
        String[] lines = {
                "/sqh create <nombre> [texto]",
                "/sqh delete|info|tp|movehere <nombre>",
                "/sqh addline <nombre> <texto>",
                "/sqh setline <nombre> <n> <texto>",
                "/sqh removeline <nombre> <n>",
                "/sqh scale <nombre> <tamaño>  (ej: 30)",
                "/sqh viewrange <nombre> <x64 bloques>",
                "/sqh billboard <nombre> center|fixed|vertical|horizontal",
                "/sqh bg <nombre> none|#RRGGBB|#AARRGGBB",
                "/sqh shadow|seethrough <nombre> true|false",
                "/sqh align <nombre> center|left|right",
                "/sqh rotate <nombre> <yaw> <pitch>",
                "/sqh effect preset <nombre> <efecto>   (5 efectos, ver /sqh presets)",
                "/sqh effect remove <nombre> <n> | clear | list",
                "/sqh move add <nombre> <tipo> [velocidad] [amplitud]   (5 movimientos)",
                "/sqh move types | remove <nombre> <n> | clear | list",
                "/sqh list | reload"
        };
        for (String l : lines) raw(s, "<gray> " + esc(l));
        raw(s, "<dark_gray> Texto: acepta &c, &l, &#ff8800 y MiniMessage.");
    }

    private void list(CommandSender s) {
        if (mgr.all().isEmpty()) {
            msg(s, "<gray>No hay hologramas. Crea uno con <white>/sqh create <nombre>");
            return;
        }
        msg(s, "<yellow>Hologramas (" + mgr.all().size() + "):");
        for (Hologram h : mgr.all()) {
            String w = h.location.getWorld() == null ? "?" : h.location.getWorld().getName();
            raw(s, "<gray> - <white>" + esc(h.name) + " <dark_gray>[" + w + " "
                    + h.location.getBlockX() + " " + h.location.getBlockY() + " " + h.location.getBlockZ() + "]");
        }
    }

    private void presets(CommandSender s) {
        msg(s, "<yellow>Efectos disponibles (/sqh effect preset <holograma> <efecto>):");
        raw(s, "<gray>" + esc(String.join(", ", EffectPresets.names())));
    }

    private void moveTypes(CommandSender s) {
        msg(s, "<yellow>Movimientos (/sqh move add <holograma> <tipo> [velocidad] [amplitud]):");
        for (MoveType t : MoveType.values()) {
            raw(s, "<white> " + t.es() + " <gray>- " + esc(t.description()));
        }
        raw(s, "<dark_gray> Puedes combinar varios a la vez. Velocidad negativa = al revés.");
    }

    private void create(CommandSender s, String[] a) {
        if (!(s instanceof Player p)) {
            msg(s, "<red>Solo un jugador puede crear hologramas.");
            return;
        }
        if (a.length < 2) {
            msg(s, "<red>Uso: <white>/sqh create <nombre> [texto]");
            return;
        }
        if (!a[1].matches("[a-zA-Z0-9_-]+")) {
            msg(s, "<red>El nombre solo puede tener letras, números, _ y -");
            return;
        }
        if (mgr.get(a[1]) != null) {
            msg(s, "<red>Ya existe un holograma con ese nombre.");
            return;
        }
        String text = a.length > 2 ? join(a, 2) : "&6&lSquackS";
        mgr.create(a[1], p.getLocation(), text);
        msg(s, "<green>Holograma <white>" + esc(a[1].toLowerCase(Locale.ROOT)) + "<green> creado. Prueba <white>/sqh scale " + esc(a[1]) + " 30");
    }

    private void info(CommandSender s, Hologram h) {
        msg(s, "<yellow>Holograma <white>" + esc(h.name));
        raw(s, "<gray> Escala: <white>" + h.scale + " <gray>| Alcance: <white>" + h.viewRange
                + " <gray>(" + Math.round(h.viewRange * 64) + " bloques) | Billboard: <white>" + h.billboard);
        int i = 1;
        for (String l : h.lines) {
            raw(s, "<dark_gray> " + (i++) + ". <white>" + esc(l));
        }
        raw(s, "<gray> Efectos: <white>" + h.effects.size() + " <gray>| Movimientos: <white>" + h.movements.size());
    }

    // ---------- Efectos ----------

    private void effect(CommandSender s, String[] a) {
        if (a.length < 3) {
            msg(s, "<red>Uso: <white>/sqh effect <preset|remove|clear|list> <nombre> ...");
            return;
        }
        String action = a[1].toLowerCase(Locale.ROOT);
        Hologram h = mgr.get(a[2]);
        if (h == null) {
            msg(s, "<red>No existe el holograma <white>" + esc(a[2]));
            return;
        }
        try {
            switch (action) {
                case "preset", "add" -> {
                    need(a, 4);
                    List<ParticleEffect> list = EffectPresets.create(a[3]);
                    if (list == null || list.isEmpty()) {
                        msg(s, "<red>Efecto desconocido. Mira <white>/sqh presets");
                        return;
                    }
                    h.effects.addAll(list);
                    msg(s, "<green>Efecto <white>" + esc(a[3]) + "<green> añadido.");
                }
                case "remove" -> {
                    need(a, 4);
                    int i = Integer.parseInt(a[3]);
                    if (i < 1 || i > h.effects.size()) throw new IllegalArgumentException("idx");
                    h.effects.remove(i - 1);
                    msg(s, "<green>Efecto eliminado.");
                }
                case "clear" -> {
                    h.effects.clear();
                    msg(s, "<green>Todos los efectos eliminados.");
                }
                case "list" -> {
                    if (h.effects.isEmpty()) {
                        msg(s, "<gray>Este holograma no tiene efectos.");
                    }
                    int i = 1;
                    for (ParticleEffect e : h.effects) {
                        raw(s, "<dark_gray> " + (i++) + ". <white>" + ParticleCompat.name(e.particle).toLowerCase(Locale.ROOT)
                                + " <gray>forma " + e.shape.es() + " x" + e.count + " r " + e.rx + "/" + e.ry + "/" + e.rz
                                + " vel " + e.speed + " y+" + e.yOffset + (e.extra == null ? "" : " extra " + esc(e.extra)));
                    }
                    return;
                }
                default -> {
                    msg(s, "<red>Acción desconocida. Usa preset, remove, clear o list.");
                    return;
                }
            }
        } catch (IllegalArgumentException ex) {
            msg(s, "<red>Valor o uso inválido. Escribe <white>/sqh help");
            return;
        }
        mgr.save();
    }

    // ---------- Movimiento ----------

    private void move(CommandSender s, String[] a) {
        if (a.length < 2) {
            msg(s, "<red>Uso: <white>/sqh move <add|remove|clear|list|types> <nombre> ...");
            return;
        }
        String action = a[1].toLowerCase(Locale.ROOT);
        if (action.equals("types") || action.equals("tipos")) {
            moveTypes(s);
            return;
        }
        if (a.length < 3) {
            msg(s, "<red>Uso: <white>/sqh move " + esc(action) + " <nombre> ...");
            return;
        }
        Hologram h = mgr.get(a[2]);
        if (h == null) {
            msg(s, "<red>No existe el holograma <white>" + esc(a[2]));
            return;
        }
        try {
            switch (action) {
                case "add", "agregar" -> {
                    need(a, 4);
                    MoveType t = MoveType.parse(a[3]);
                    if (t == null) {
                        msg(s, "<red>Tipo desconocido. Mira <white>/sqh move types");
                        return;
                    }
                    Movement mv = new Movement(t);
                    if (a.length > 4) mv.speed = Double.parseDouble(a[4]);
                    if (a.length > 5) mv.amplitude = Double.parseDouble(a[5]);
                    h.movements.add(mv);
                    msg(s, "<green>Movimiento <white>" + t.es() + "<green> añadido.");
                }
                case "remove", "quitar" -> {
                    need(a, 4);
                    int i = Integer.parseInt(a[3]);
                    if (i < 1 || i > h.movements.size()) throw new IllegalArgumentException("idx");
                    h.movements.remove(i - 1);
                    msg(s, "<green>Movimiento eliminado.");
                }
                case "clear", "limpiar" -> {
                    h.movements.clear();
                    msg(s, "<green>Movimientos eliminados. El holograma vuelve a su sitio.");
                }
                case "list", "lista" -> {
                    if (h.movements.isEmpty()) {
                        msg(s, "<gray>Este holograma no tiene movimientos.");
                    }
                    int i = 1;
                    for (Movement mv : h.movements) {
                        raw(s, "<dark_gray> " + (i++) + ". <white>" + mv.type.es()
                                + " <gray>vel " + mv.speed + " amplitud " + mv.amplitude);
                    }
                    return;
                }
                default -> {
                    msg(s, "<red>Acción desconocida. Usa add, remove, clear, list o types.");
                    return;
                }
            }
        } catch (IllegalArgumentException ex) {
            msg(s, "<red>Valor o uso inválido. Escribe <white>/sqh help");
            return;
        }
        h.update();
        mgr.save();
    }

    // ---------- Edicion general ----------

    private void edit(CommandSender s, String sub, String[] a) {
        if (a.length < 2) {
            help(s);
            return;
        }
        Hologram h = mgr.get(a[1]);
        if (h == null) {
            msg(s, "<red>No existe el holograma <white>" + esc(a[1]) + "<red>. Usa <white>/sqh list");
            return;
        }
        try {
            switch (sub) {
                case "delete", "remove", "borrar" -> {
                    mgr.remove(h.name);
                    msg(s, "<green>Holograma <white>" + esc(h.name) + "<green> eliminado.");
                    return;
                }
                case "info" -> {
                    info(s, h);
                    return;
                }
                case "tp" -> {
                    if (!(s instanceof Player p)) {
                        msg(s, "<red>Solo jugadores.");
                        return;
                    }
                    p.teleport(h.location);
                    return;
                }
                case "movehere" -> {
                    if (!(s instanceof Player p)) {
                        msg(s, "<red>Solo jugadores.");
                        return;
                    }
                    mgr.move(h, p.getLocation());
                    mgr.save();
                    msg(s, "<green>Holograma movido a tu posición.");
                    return;
                }
                case "addline" -> {
                    need(a, 3);
                    h.lines.add(join(a, 2));
                }
                case "setline" -> {
                    need(a, 4);
                    int i = Integer.parseInt(a[2]);
                    if (i < 1 || i > h.lines.size()) throw new IllegalArgumentException("idx");
                    h.lines.set(i - 1, join(a, 3));
                }
                case "removeline" -> {
                    need(a, 3);
                    int i = Integer.parseInt(a[2]);
                    if (i < 1 || i > h.lines.size() || h.lines.size() <= 1) throw new IllegalArgumentException("idx");
                    h.lines.remove(i - 1);
                }
                case "scale" -> {
                    need(a, 3);
                    h.scale = clamp(Float.parseFloat(a[2]), 0.05f, 1000f);
                }
                case "viewrange" -> {
                    need(a, 3);
                    h.viewRange = clamp(Float.parseFloat(a[2]), 0.1f, 128f);
                }
                case "billboard" -> {
                    need(a, 3);
                    h.billboard = Display.Billboard.valueOf(a[2].toUpperCase(Locale.ROOT));
                }
                case "bg" -> {
                    need(a, 3);
                    h.bgArgb = parseBg(a[2]);
                }
                case "shadow" -> {
                    need(a, 3);
                    h.shadow = Boolean.parseBoolean(a[2]);
                }
                case "seethrough" -> {
                    need(a, 3);
                    h.seeThrough = Boolean.parseBoolean(a[2]);
                }
                case "align" -> {
                    need(a, 3);
                    h.alignment = TextDisplay.TextAlignment.valueOf(a[2].toUpperCase(Locale.ROOT));
                }
                case "linewidth" -> {
                    need(a, 3);
                    h.lineWidth = Math.max(1, Math.min(100000, Integer.parseInt(a[2])));
                }
                case "rotate" -> {
                    need(a, 4);
                    h.yaw = Float.parseFloat(a[2]);
                    h.pitch = Float.parseFloat(a[3]);
                }
                default -> {
                    help(s);
                    return;
                }
            }
        } catch (IllegalArgumentException ex) {
            msg(s, "<red>Valor o uso inválido. Escribe <white>/sqh help");
            return;
        }
        h.update();
        mgr.save();
        msg(s, "<green>Holograma actualizado.");
    }

    // ---------- Tab completion ----------

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String label, String[] a) {
        if (a.length == 1) return filter(SUBS, a[0]);
        String sub = a[0].toLowerCase(Locale.ROOT);

        if (sub.equals("effect") || sub.equals("efecto")) {
            if (a.length == 2) return filter(List.of("preset", "remove", "clear", "list"), a[1]);
            if (a.length == 3) return filter(mgr.names(), a[2]);
            if (a.length == 4 && (a[1].equalsIgnoreCase("preset") || a[1].equalsIgnoreCase("add"))) {
                return filter(EffectPresets.names(), a[3]);
            }
            if (a.length == 4 && a[1].equalsIgnoreCase("remove")) {
                Hologram th = mgr.get(a[2]);
                return th == null ? List.of() : filter(indexList(th.effects.size()), a[3]);
            }
            return List.of();
        }
        if (sub.equals("move") || sub.equals("mover") || sub.equals("movimiento")) {
            if (a.length == 2) return filter(List.of("add", "remove", "clear", "list", "types"), a[1]);
            if (a.length == 3 && !a[1].equalsIgnoreCase("types")) return filter(mgr.names(), a[2]);
            if (a.length == 4 && a[1].equalsIgnoreCase("add")) return filter(MoveType.spanishNames(), a[3]);
            if (a.length == 4 && a[1].equalsIgnoreCase("remove")) {
                Hologram th = mgr.get(a[2]);
                return th == null ? List.of() : filter(indexList(th.movements.size()), a[3]);
            }
            return List.of();
        }
        if (a.length == 2) {
            if (sub.equals("create") || sub.equals("crear") || sub.equals("list")
                    || sub.equals("help") || sub.equals("presets") || sub.equals("reload")) {
                return List.of();
            }
            return filter(mgr.names(), a[1]);
        }
        if (a.length == 3) {
            return switch (sub) {
                case "billboard" -> filter(List.of("center", "fixed", "vertical", "horizontal"), a[2]);
                case "align" -> filter(List.of("center", "left", "right"), a[2]);
                case "shadow", "seethrough" -> filter(List.of("true", "false"), a[2]);
                case "bg" -> filter(List.of("none", "#000000", "#80000000"), a[2]);
                case "scale" -> filter(List.of("10", "30", "60", "100"), a[2]);
                case "viewrange" -> filter(List.of("8", "16", "32", "64"), a[2]);
                default -> List.of();
            };
        }
        return List.of();
    }
}
