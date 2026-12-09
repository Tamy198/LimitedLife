package me.toma198.limitedLife;

import me.toma198.limitedLife.commands.BoogeymanCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class LimitedLife extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        System.out.println("Plugin enabled!");

        registerCommand("boogeyman", List.of("b"), new BoogeymanCommand(this));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        System.out.println("Plugin disabled!");
    }
}
