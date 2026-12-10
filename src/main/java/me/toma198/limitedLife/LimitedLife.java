package me.toma198.limitedLife;

import me.toma198.limitedLife.commands.BoogeymanCommand;
import me.toma198.limitedLife.commands.StartCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.List;

public final class LimitedLife extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        System.out.println("Plugin enabled!");

        BukkitScheduler scheduler = this.getServer().getScheduler();

        registerCommand("boogeyman", List.of("b"), new BoogeymanCommand(this));
        registerCommand("start", new StartCommand(scheduler, this));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        System.out.println("Plugin disabled!");
    }
}
