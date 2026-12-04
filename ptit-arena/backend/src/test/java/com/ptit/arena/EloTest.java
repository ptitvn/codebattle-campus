package com.ptit.arena;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class EloTest {
  @Test void equalRatings() { assertArrayEquals(new int[]{1016, 984}, Elo.update(1000, 1000)); }
  @Test void upsetGivesMore() { assertTrue(Elo.update(800, 1200)[0] - 800 > 16); }
  @Test void zeroSum() { int[] r = Elo.update(1100, 1000); assertEquals(2100, r[0] + r[1]); }
}
