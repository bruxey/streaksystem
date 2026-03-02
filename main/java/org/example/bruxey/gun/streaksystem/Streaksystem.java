package org.example.bruxey.gun.streaksystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class StreakSystem extends JavaPlugin implements Listener, CommandExecutor {

    private final Map<UUID, Integer> streaks = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getCommand("streak").setExecutor(this);
        getLogger().info("StreakSystem enabled.");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {

        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        // Opfer Reset
        streaks.remove(victim.getUniqueId());
        victim.sendMessage(ChatColor.RED + "Deine Killstreak wurde zurückgesetzt.");

        if (killer == null) return;

        UUID id = killer.getUniqueId();
        int newStreak = streaks.getOrDefault(id, 0) + 1;
        streaks.put(id, newStreak);

        killer.sendMessage(ChatColor.GREEN + "Killstreak: " + ChatColor.YELLOW + newStreak);

        if (newStreak == 5) {
            Bukkit.broadcastMessage(ChatColor.GOLD + killer.getName() + " hat 5 Kills in Folge!");
        }

        if (newStreak == 10) {
            Bukkit.broadcastMessage(ChatColor.RED + killer.getName() + " IST UNSTOPPABLE! (10 Kills)");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler können das benutzen.");
            return true;
        }

        Player player = (Player) sender;
        int streak = streaks.getOrDefault(player.getUniqueId(), 0);

        player.sendMessage(ChatColor.GREEN + "Deine aktuelle Killstreak: " + ChatColor.YELLOW + streak);

        return true;
    }
}