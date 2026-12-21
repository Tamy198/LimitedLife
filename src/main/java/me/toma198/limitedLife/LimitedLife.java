package me.toma198.limitedLife;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import me.toma198.limitedLife.commands.*;
import me.toma198.limitedLife.deadlyblocks.DeadlyItemPlacers;
import me.toma198.limitedLife.listeners.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.List;

public final class LimitedLife extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        System.out.println("Plugin enabled!");

        BukkitScheduler scheduler = this.getServer().getScheduler();

        DeadlyItemPlacers storage = new DeadlyItemPlacers();
        GameState gameState = new GameState(this);

        registerCommand("boogeyman", List.of("b"), new BoogeymanCommand(this, gameState));
        registerCommand("reveal", "reveal the boogeymen", new RevealCommand(gameState));
        registerCommand("pause", "pause the timers", new PauseCommand(gameState));

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(SetTimeCommand.create(gameState),
                    "Pass a player's username as the target argument and the hours your setting " +
                            "for them");
            event.registrar().register(AddTimeCommand.create(gameState),
                    "Pass a player's username as the target argument and the hours your adding " +
                            "(including negative for substraction) to their clock");
            event.registrar().register(StartCommand.create(scheduler, this, gameState),
                    "Start every player's timer with a default timer if they don't have any timer");
        });

        getServer().getPluginManager().registerEvents(new JoinListener(scheduler, this, gameState),
                this);
        getServer().getPluginManager().registerEvents(new DisconnectListener(gameState, this),
                this);

        getServer().getPluginManager().registerEvents(new DeathListener(gameState, storage), this);
        getServer().getPluginManager().registerEvents(new RespawnListener(this, gameState), this);

        getServer().getPluginManager().registerEvents(new JumpListener(gameState), this);
        getServer().getPluginManager().registerEvents(new MovementListener(gameState), this);

        getServer().getPluginManager().registerEvents(new PlacementListener(storage), this);
        getServer().getPluginManager().registerEvents(new DestroyListener(storage), this);
        getServer().getPluginManager().registerEvents(new TntIgnitionListener(storage), this);
        getServer().getPluginManager().registerEvents(new KillListener(gameState, storage), this);

        getServer().getPluginManager().registerEvents(new IllegalBehaviourListener(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        System.out.println("Plugin disabled!");
    }
}
