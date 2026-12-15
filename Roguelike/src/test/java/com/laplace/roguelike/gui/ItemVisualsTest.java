package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.enums.ItemRarity;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static com.laplace.roguelike.item.ItemFactory.*;
import static org.junit.jupiter.api.Assertions.*;

class ItemVisualsTest {
    @Test
    void swappingGearShowsOnlyTheNetChange() {
        var player = new Player("Luna");
        var silver = silverSword();
        var gold = goldSword();
        player.equipSword(silver);
        player.equipArmor(ironArmor());
        assertTrue(ItemVisuals.equipped(player, silver));
        assertEquals("ATK  1180 → 1300  (+120)", ItemVisuals.preview(player, gold));
        player.equipSword(gold);
        assertFalse(ItemVisuals.equipped(player, silver));
        assertEquals("ATK  1300 → 1180  (-120)", ItemVisuals.preview(player, silver));
        var replacement = steelArmor();
        int before = player.getDef();
        String preview = ItemVisuals.preview(player, replacement);
        player.equipArmor(replacement);
        assertEquals("DEF  %d → %d  (%+d)".formatted(before, player.getDef(), player.getDef() - before), preview);
    }

    @Test
    void distinguishesHealingFromPermanentBonuses() {
        var player = new Player("Luna");
        player.takeDamage(500, true);
        assertEquals("+3000 HP", ItemVisuals.stats(mediumPotion()));
        assertEquals("HP  9500 → 10000  (+500)", ItemVisuals.preview(player, mediumPotion()));
        assertEquals("+1000 MAX HP", ItemVisuals.stats(militiaRationGuide()));
        assertEquals("+10 EXP", ItemVisuals.stats(smallExpBottle()));
        assertEquals(ItemRarity.values().length, Arrays.stream(ItemRarity.values())
                .map(ItemVisuals::color).distinct().count());
    }
}
