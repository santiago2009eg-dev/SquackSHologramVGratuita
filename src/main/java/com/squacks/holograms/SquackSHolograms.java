package com.squacks.holograms;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * SquackSHologramVGratuita - version gratuita de SquackSHolograms.
 * Hologramas de texto gigantes con 5 movimientos y 5 efectos de particulas.
 */
public class SquackSHolograms extends JavaPlugin {

    private HologramManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        manager = new HologramManager(this);
        manager.load();
        manager.spawnAll();
        manager.startTask();

        HologramCommand handler = new HologramCommand(this);
        PluginCommand command = getCommand("sqh");
        if (command != null) {
            command.setExecutor(handler);
            command.setTabCompleter(handler);
        }
        getLogger().info("SquackSHologramVGratuita " + getDescription().getVersion() + " activado con "
                + manager.all().size() + " hologramas.");
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.stopTask();
            manager.save();
            manager.despawnAll();
        }
    }

    public HologramManager getManager() {
        return manager;
    }
}
