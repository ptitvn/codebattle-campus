package com.ptit.arena;
final class Elo {
  static final int K = 32;
  static double expected(int a, int b) { return 1.0 / (1 + Math.pow(10, (b - a) / 400.0)); }
  /** @return {newWinnerRating, newLoserRating} */
  static int[] update(int winner, int loser) {
    int d = (int) Math.round(K * (1 - expected(winner, loser)));
    return new int[] { winner + d, loser - d };
  }
}
