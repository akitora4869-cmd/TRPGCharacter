package Rin.TRPGCharacter;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InputManager {

    private final Plugin plugin;
    private final CharacterManager characterManager;
    private final SkillManager skillManager;
    private final Map<UUID, PendingInput> pending = new ConcurrentHashMap<>();

    public InputManager(Plugin plugin,
                        CharacterManager characterManager,
                        SkillManager skillManager) {
        this.plugin = plugin;
        this.characterManager = characterManager;
        this.skillManager = skillManager;
    }

    public void beginStat(Player player, String stat) {
        pending.put(
                player.getUniqueId(),
                new PendingInput(PendingInput.Type.STAT, stat, stat)
        );

        player.sendMessage(color("&6[TRPG] &f" + stat
                + " の新しい値をチャットに入力してください。"));
        player.sendMessage(color("&7キャンセルする場合は &fcancel &7と入力してください。"));
    }

    public void beginSkill(Player player, String skillId) {
        SkillDefinition skill = skillManager.getSkill(skillId);
        if (skill == null) {
            player.sendMessage(color("&c技能が見つかりません。"));
            return;
        }

        pending.put(
                player.getUniqueId(),
                new PendingInput(PendingInput.Type.SKILL, skillId, skill.getName())
        );

        player.sendMessage(color("&6[TRPG] &f" + skill.getName()
                + " の新しい値をチャットに入力してください。"));
        player.sendMessage(color("&7キャンセルする場合は &fcancel &7と入力してください。"));
    }

    public boolean hasPending(Player player) {
        return pending.containsKey(player.getUniqueId());
    }

    public void handleInput(Player player, String message) {
        PendingInput input = pending.get(player.getUniqueId());
        if (input == null) {
            return;
        }

        if (message.equalsIgnoreCase("cancel")) {
            pending.remove(player.getUniqueId());
            player.sendMessage(color("&7入力をキャンセルしました。"));
            return;
        }

        int value;
        try {
            value = Integer.parseInt(message.trim());
        } catch (NumberFormatException e) {
            player.sendMessage(color("&c数字を入力してください。キャンセルは cancel です。"));
            return;
        }

        int min = plugin.getConfig().getInt("input.min", 0);
        int max = plugin.getConfig().getInt("input.max", 999);

        if (value < min || value > max) {
            player.sendMessage(color("&c" + min + "～" + max + " の範囲で入力してください。"));
            return;
        }

        switch (input.type()) {
            case STAT -> characterManager.setStat(player, input.id(), value);
            case SKILL -> characterManager.setSkill(player, input.id(), value);
        }

        pending.remove(player.getUniqueId());

        player.sendMessage(color("&a" + input.displayName()
                + " を " + value + " に設定しました。"));

        plugin.getServer().getScheduler().runTaskLater(
                plugin,
                () -> plugin.getBookManager().openSheet(player),
                2L
        );
    }

    private String color(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }
}
