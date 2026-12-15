package com.laplace.roguelike;

import com.laplace.roguelike.core.RoomGenerator;
import com.laplace.roguelike.entity.Enemy;
import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.room.*;
import java.util.Arrays;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoreTest {
    @Test
    void damageRespectsDefenseAndHealthBounds() {
        var enemy = new Enemy("Test", 1, 100, 10, 1000);
        enemy.takeDamage(41, false);
        assertEquals(80, enemy.getHp());
        enemy.takeDamage(41, true);
        assertEquals(39, enemy.getHp());
        enemy.takeDamage(-10, true);
        assertEquals(39, enemy.getHp());
        enemy.takeDamage(100, false);
        assertEquals(0, enemy.getHp());
        assertFalse(enemy.isAlive());
    }

    @Test
    void levelUpImprovesStatsHealsAndCarriesExcessExperience() {
        var player = new Player("Test");
        player.setHp(1);
        int maxHp = player.getMaxHp();
        int attack = player.getAtk();
        int defense = player.getDef();
        player.addExp(99);
        assertEquals(1, player.getLevel());
        player.addExp(2);
        assertEquals(2, player.getLevel());
        assertEquals((int) (maxHp * 1.04), player.getMaxHp());
        assertEquals((int) (attack * 1.03), player.getAtk());
        assertEquals((int) (defense * 1.02), player.getDef());
        assertEquals(1 + player.getMaxHp() / 4, player.getHp());
        player.addExp(148);
        assertEquals(2, player.getLevel());
        player.addExp(1);
        assertEquals(3, player.getLevel());
    }

    @Test
    void roomChoicesFollowEveryFloorAndSection() {
        var ordinary = Set.of(EnemyRoom.class, TrainingRoom.class, CampfireRoom.class,
                ShopRoom.class, TreasureRoom.class);
        for (int floor = 1; floor <= 3; floor++) {
            for (int section = 1; section <= floor + 5; section++) {
                String location = floor + ":" + section;
                Room[] rooms = RoomGenerator.generateChoices(floor, section);
                if (location.equals("3:8")) {
                    assertEquals(1, rooms.length, location);
                    assertInstanceOf(BossRoom.class, rooms[0], location);
                    continue;
                }
                assertEquals(3, rooms.length, location);
                for (Room room : rooms) {
                    assertNotNull(room, location);
                    assertTrue(ordinary.contains(room.getClass()), location);
                }
                Class<? extends Room> required = switch (location) {
                    case "1:6", "2:7" -> TreasureRoom.class;
                    case "2:4", "3:4" -> ShopRoom.class;
                    case "3:7" -> CampfireRoom.class;
                    default -> null;
                };
                if (required != null) {
                    assertTrue(Arrays.stream(rooms).anyMatch(required::isInstance),
                            location + " missing " + required.getSimpleName());
                }
            }
        }
    }
}
