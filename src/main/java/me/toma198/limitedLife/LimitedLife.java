package me.toma198.limitedLife;

import me.toma198.limitedLife.commands.BoogeymanCommand;
import me.toma198.limitedLife.commands.StartCommand;
import me.toma198.limitedLife.listeners.Deathlistener;
import me.toma198.limitedLife.listeners.JumpListener;
import me.toma198.limitedLife.listeners.MovementListener;
import me.toma198.limitedLife.listeners.RespawnListener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.List;

public final class LimitedLife extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        System.out.println("Plugin enabled!");

        BukkitScheduler scheduler = this.getServer().getScheduler();

        GameState gameState = new GameState(this);

        registerCommand("boogeyman", List.of("b"), new BoogeymanCommand(this, gameState));
        registerCommand("start", new StartCommand(scheduler, this, gameState));

        getServer().getPluginManager().registerEvents(new Deathlistener(gameState), this);
        getServer().getPluginManager().registerEvents(new RespawnListener(this), this);
        getServer().getPluginManager().registerEvents(new JumpListener(gameState), this);
        getServer().getPluginManager().registerEvents(new MovementListener(gameState), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        System.out.println("Plugin disabled!");
    }
}
