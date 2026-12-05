package com.ptit.arena;

import static org.junit.jupiter.api.Assertions.*;

import com.ptit.arena.service.Elo;
import org.junit.jupiter.api.Test;

class EloTest {
  @Test
  void equalRatings() {
    assertArrayEquals(new int[]{1016, 984}, Elo.update(1000, 1000));
  }

  @Test
  void upsetGivesMore() {
    assertTrue(Elo.update(800, 1200)[0] - 800 > 16);
  }

  @Test
  void zeroSum() {
    int[] r = Elo.update(1100, 1000);
    assertEquals(2100, r[0] + r[1]);
  }

  @Test
  void rankTiers() {
    assertEquals("Đồng", Elo.rankTier(1000));
    assertEquals("Bạc", Elo.rankTier(1150));
    assertEquals("Vàng", Elo.rankTier(1400));
    assertEquals("Thách Đấu", Elo.rankTier(1650));
  }
}
