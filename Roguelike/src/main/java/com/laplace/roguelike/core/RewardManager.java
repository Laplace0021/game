package com.laplace.roguelike.core;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.item.ItemPool;
import com.laplace.roguelike.utils.RandomUtils;
import java.util.ArrayList;
import java.util.List;

public class RewardManager {
    public record Drop(BaseItem item, int convertedGold) {}
    public record Reward(int gold, int exp, int levels, List<Drop> drops) {}

    public static Reward giveEnemyRoomReward(Player player, int floor) {
        int gold = (int) (RandomUtils.randomInt(20, 40) * getMultiplier(floor));
        int exp = RandomUtils.randomInt(100, 300);
        return grant(player, floor, gold, exp, false, 1);
    }

    public static Reward giveTreasureRoomReward(Player player, int floor, boolean mimic) {
        int gold = (int) (RandomUtils.randomInt(70, 130) * getMultiplier(floor));
        if (mimic) return grant(player, floor, gold * 2, RandomUtils.randomInt(100, 300), true, 2);
        return grant(player, floor, gold, 0, true, 1);
    }

    private static Reward grant(Player player, int floor, int gold, int exp, boolean treasure, int rolls) {
        int initialLevel = player.getLevel();
        int initialGold = player.getGold();
        player.addGold(gold);
        if (exp > 0) player.addExp(exp);
        List<Drop> drops = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            BaseItem item = treasure ? ItemPool.randomItem(floor, 45, 30, 15, 7, 3) : enemyDrop(floor);
            if (item == null) continue;
            int before = player.getGold();
            player.getInventory().addItem(item, 1, player);
            drops.add(new Drop(item, player.getGold() - before));
        }
        int totalGold = player.getGold() - initialGold;
        System.out.println(player.getName() + " received " + totalGold + " gold and " + exp + " EXP");
        return new Reward(totalGold, exp, player.getLevel() - initialLevel, List.copyOf(drops));
    }

    private static BaseItem enemyDrop(int floor) {
        return switch (floor) {
            case 1 -> ItemPool.randomItem(floor, 60, 35, 15, 5, 1);
            case 2 -> ItemPool.randomItem(floor, 50, 40, 17, 7, 2);
            case 3 -> ItemPool.randomItem(floor, 40, 45, 20, 10, 4);
            default -> throw new IllegalArgumentException("Invalid floor: " + floor);
        };
    }

    private static double getMultiplier(int floor) {
        return switch (floor) {
            case 1 -> 1.0;
            case 2 -> 1.2;
            case 3 -> 1.5;
            default -> throw new IllegalArgumentException("Invalid floor: " + floor);
        };
    }
}
