package me.toma198.limitedLife.listeners;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class IllegalBehaviourListener implements Listener {
    private static final int TICKS_PER_SECOND = 20;
    private static final int DURATION = 300;

    private static final int PADDING_LENGTH = 12;

    @EventHandler
    public void onBookshelfPlacement(BlockPlaceEvent event) {
        Block block = event.getBlock();
        Material material = block.getBlockData().getMaterial();

        if (material.toString().equals("BOOKSHELF")) {
            event.setCancelled(true);

            Player player = event.getPlayer();
            player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,
                    TICKS_PER_SECOND * DURATION, 255, true, true));
            player.sendMessage(Component.text("That is illegal. Your location is revealed:)"));
        }
    }

    @EventHandler
    public void onNetheriteMined(BlockBreakEvent event) {
        Block block = event.getBlock();
        Material material = block.getBlockData().getMaterial();

        if (material.toString().equals("ANCIENT_DEBRIS")) {
            event.setCancelled(true);

            Player player = event.getPlayer();
            player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,
                    TICKS_PER_SECOND * DURATION, 255, true, true));
            player.sendMessage(Component.text("That is illegal. Your location is revealed:)"));
        }
    }

    @EventHandler
    public void onStrengthTwoBrew(BrewEvent event) {
        for (ItemStack itemStack : event.getResults()) {
            System.out.println(itemStack.getItemMeta());

            if (itemStack.getItemMeta() == null) {
                // No potion in that slot
                continue;
            }

            String potionInfo = itemStack.getItemMeta().toString();
            String potionName = potionInfo.substring(potionInfo.indexOf("potion-type="))
                    .substring(PADDING_LENGTH);

            if (potionName.equals("minecraft:strong_strength}")
                    || potionName.equals("minecraft:poison}")
                    || potionName.equals("minecraft:strong_poison}")
                    || potionName.equals("minecraft:harming}")
                    || potionName.equals("minecraft:strong_harming}")) {
                event.setCancelled(true);

                Audience audience = Audience.audience(Bukkit.getOnlinePlayers());
                audience.sendMessage(Component.text("SOMEONE is trying TO brew AN illegal potion, " +
                                "slime them out").color(NamedTextColor.RED));
            }
        }
    }

    @EventHandler
    public void onZombieVillagerTransformation(EntityTransformEvent event) {
        if (event.getTransformedEntity().getType().toString().equals("VILLAGER")
                && event.getTransformReason().toString().equals("CURED")) {
            event.setCancelled(true);

            Audience audience = Audience.audience(Bukkit.getOnlinePlayers());
            audience.sendMessage(Component.text("SOMEONE is TRYING to cure a villager, " +
                    "slime them out").color(NamedTextColor.RED));
        }
    }
}
