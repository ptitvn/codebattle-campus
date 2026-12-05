package com.ptit.arena.service;

public final class Elo {
  public static final int K = 32;

  private Elo() {}

  public static double expected(int a, int b) {
    return 1.0 / (1 + Math.pow(10, (b - a) / 400.0));
  }

  /** @return {newWinnerRating, newLoserRating} */
  public static int[] update(int winner, int loser) {
    int d = (int) Math.round(K * (1 - expected(winner, loser)));
    return new int[] { winner + d, Math.max(100, loser - d) };
  }

  public static String rankTier(int elo) {
    if (elo >= 1600) return "Thách Đấu";
    if (elo >= 1300) return "Vàng";
    if (elo >= 1100) return "Bạc";
    return "Đồng";
  }
}
