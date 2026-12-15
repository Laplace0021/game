package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.enums.ItemRarity;
import com.laplace.roguelike.item.*;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

final class ItemVisuals {
    private static final Map<String, Icon> icons = new HashMap<>();

    private ItemVisuals() {}

    static Color color(ItemRarity rarity) {
        return switch (rarity) {
            case COMMON -> new Color(0xdee5f0);
            case UNCOMMON -> new Color(0x7ce6ad);
            case RARE -> new Color(0x79caff);
            case SUPERRARE -> new Color(0xd3a0ff);
            case SPECIAL -> DialogStyles.GOLD;
        };
    }

    static Icon icon(BaseItem item, int size) {
        String key = switch (item) {
            case Sword sword -> "item-sword";
            case Armor armor -> "item-armor";
            case HealingPotion potion -> "item-healing";
            case ExpBottle bottle -> "item-exp";
            case Book book -> "item-book";
            default -> "chest";
        };
        return icons.computeIfAbsent(key + size, k -> new ImageIcon(
                AssetManager.getImage(key).getScaledInstance(size, size, Image.SCALE_REPLICATE)));
    }

    static String stats(BaseItem item) {
        return switch (item) {
            case Sword sword -> "+" + sword.getAtk() + " ATK";
            case Armor armor -> "+" + armor.getDef() + " DEF";
            case HealingPotion potion -> "+" + potion.getHealAmount() + " HP";
            case ExpBottle bottle -> "+" + bottle.getExpAmount() + " EXP";
            case Book book -> {
                StringJoiner bonuses = new StringJoiner("  ");
                if (book.getHp() != 0) bonuses.add("+" + book.getHp() + " MAX HP");
                if (book.getAtk() != 0) bonuses.add("+" + book.getAtk() + " ATK");
                if (book.getDef() != 0) bonuses.add("+" + book.getDef() + " DEF");
                yield bonuses.toString();
            }
            default -> "";
        };
    }

    static boolean equipped(Player player, BaseItem item) {
        return item != null && (item == player.getEquippedSword() || item == player.getEquippedArmor());
    }

    static String preview(Player player, BaseItem item) {
        if (item instanceof Sword sword) {
            Sword old = player.getEquippedSword();
            return compare("ATK", player.getAtk(), sword.getAtk() - (old == null ? 0 : old.getAtk()));
        }
        if (item instanceof Armor armor) {
            Armor old = player.getEquippedArmor();
            return compare("DEF", player.getDef(), armor.getDef() - (old == null ? 0 : old.getDef()));
        }
        if (item instanceof HealingPotion potion) {
            return compare("HP", player.getHp(), Math.min(potion.getHealAmount(), player.getMaxHp() - player.getHp()));
        }
        if (item instanceof Book) return "Learned on pickup";
        return "";
    }

    private static String compare(String stat, int current, int delta) {
        if (delta == 0) return stat + "  " + current + "  (no change)";
        return "%s  %d → %d  (%+d)".formatted(stat, current, current + delta, delta);
    }
}
