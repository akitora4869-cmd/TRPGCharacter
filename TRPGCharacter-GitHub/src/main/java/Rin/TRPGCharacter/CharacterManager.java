package Rin.TRPGCharacter;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

public class CharacterManager {

    private final Plugin plugin;
    private final File file;
    private YamlConfiguration data;

    private static final String[] STATS = {
            "STR", "CON", "POW", "DEX", "APP", "SIZ", "INT", "EDU"
    };

    public CharacterManager(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public String[] getStats() {
        return STATS.clone();
    }

    public int getStat(Player player, String stat) {
        String normalized = stat.toUpperCase(Locale.ROOT);
        int fallback = plugin.getConfig().getInt("default-stat-value", 0);
        return data.getInt(path(player.getUniqueId(), "stats." + normalized), fallback);
    }

    public void setStat(Player player, String stat, int value) {
        String normalized = stat.toUpperCase(Locale.ROOT);
        data.set(path(player.getUniqueId(), "name"), player.getName());
        data.set(path(player.getUniqueId(), "stats." + normalized), value);
        save();
    }

    public boolean isValidStat(String stat) {
        String normalized = stat.toUpperCase(Locale.ROOT);
        for (String s : STATS) {
            if (s.equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    public Integer getStoredSkill(Player player, String skillId) {
        String p = path(player.getUniqueId(), "skills." + skillId);
        if (!data.contains(p)) {
            return null;
        }
        return data.getInt(p);
    }

    public void setSkill(Player player, String skillId, int value) {
        data.set(path(player.getUniqueId(), "name"), player.getName());
        data.set(path(player.getUniqueId(), "skills." + skillId), value);
        save();
    }

    public int getHp(Player player) {
        int con = getStat(player, "CON");
        int siz = getStat(player, "SIZ");
        return (con + siz + 1) / 2;
    }

    public int getMp(Player player) {
        return getStat(player, "POW");
    }

    public int getSan(Player player) {
        return getStat(player, "POW") * 5;
    }

    public int getIdea(Player player) {
        return getStat(player, "INT") * 5;
    }

    public int getLuck(Player player) {
        return getStat(player, "POW") * 5;
    }

    public int getKnowledge(Player player) {
        return getStat(player, "EDU") * 5;
    }

    public int getDerived(Player player, String id) {
        return switch (id.toLowerCase(Locale.ROOT)) {
            case "idea" -> getIdea(player);
            case "luck" -> getLuck(player);
            case "knowledge" -> getKnowledge(player);
            default -> 0;
        };
    }

    public String getDerivedName(String id) {
        return switch (id.toLowerCase(Locale.ROOT)) {
            case "idea" -> "アイデア";
            case "luck" -> "幸運";
            case "knowledge" -> "知識";
            default -> id;
        };
    }

    private String path(UUID uuid, String suffix) {
        return "players." + uuid + "." + suffix;
    }

    public void reload() {
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("players.yml の保存に失敗しました: " + e.getMessage());
        }
    }
}
