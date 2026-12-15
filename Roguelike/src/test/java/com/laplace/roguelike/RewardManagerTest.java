package com.laplace.roguelike;

import com.laplace.roguelike.core.RewardManager;
import com.laplace.roguelike.entity.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RewardManagerTest {
    @Test
    void battleReceiptIncludesExpSpentOnLevels() {
        Player player = new Player("Luna");
        var reward = RewardManager.giveEnemyRoomReward(player, 1);
        assertEquals(1, reward.drops().size());
        assertEquals(player.getGold(), reward.gold());
        assertEquals(player.getLevel() - 1, reward.levels());
        Player expected = new Player("Expected");
        expected.addExp(reward.exp());
        assertEquals(expected.getLevel(), player.getLevel());
        assertEquals(expected.getExp(), player.getExp());
    }

    @Test
    void treasureReceiptsMatchInventoryAndGold() {
        Player player = new Player("Luna");
        player.addGold(50);
        var chest = RewardManager.giveTreasureRoomReward(player, 1, false);
        assertEquals(0, chest.exp());
        assertEquals(1, chest.drops().size());
        assertEquals(50 + chest.gold(), player.getGold());

        var mimic = RewardManager.giveTreasureRoomReward(player, 1, true);
        assertEquals(2, mimic.drops().size());
        assertTrue(mimic.exp() > 0);
        assertEquals(50 + chest.gold() + mimic.gold(), player.getGold());
        int baseGold = mimic.gold();
        for (var drop : mimic.drops()) {
            assertTrue(player.getInventory().hasItem(drop.item().getName()));
            baseGold -= drop.convertedGold();
        }
        assertTrue(baseGold >= 140 && baseGold <= 260);
    }
}
