package com.ptit.arena.repository;

import com.ptit.arena.model.Duel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DuelRepo extends JpaRepository<Duel, Long> {
  List<Duel> findTop20ByPlayer1OrPlayer2OrderByCreatedAtDesc(String player1, String player2);
}
