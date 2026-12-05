package com.ptit.arena.repository;

import com.ptit.arena.model.ArenaUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArenaUserRepo extends JpaRepository<ArenaUser, Long> {
  Optional<ArenaUser> findByUsername(String username);
  Optional<ArenaUser> findByGuestToken(String guestToken);
  List<ArenaUser> findTop20ByClassTagOrderByEloDesc(String classTag);
  List<ArenaUser> findTop20ByOrderByEloDesc();
}
