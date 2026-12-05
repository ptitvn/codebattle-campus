package com.ptit.arena.controller;

import com.ptit.arena.model.ArenaUser;
import com.ptit.arena.repository.ArenaUserRepo;
import com.ptit.arena.service.Elo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
  public record GuestReq(@NotBlank @Size(max = 32) String username, @Size(max = 24) String classTag) {}

  private final ArenaUserRepo users;

  public AuthController(ArenaUserRepo users) {
    this.users = users;
  }

  @PostMapping("/auth/guest")
  public ResponseEntity<Map<String, Object>> guest(@Valid @RequestBody GuestReq req) {
    String cleanUser = req.username().trim();
    String cleanClass = (req.classTag() == null || req.classTag().isBlank())
        ? "PTIT" : req.classTag().trim().toUpperCase();

    ArenaUser user = users.findByUsername(cleanUser).orElseGet(() -> {
      ArenaUser nu = new ArenaUser();
      nu.username = cleanUser;
      nu.classTag = cleanClass;
      nu.guestToken = UUID.randomUUID().toString();
      return users.save(nu);
    });
    if (!user.classTag.equals(cleanClass)) {
      user.classTag = cleanClass;
      users.save(user);
    }

    return ResponseEntity.ok(Map.of(
        "username", user.username,
        "classTag", user.classTag,
        "guestToken", user.guestToken,
        "elo", user.elo,
        "rankTier", Elo.rankTier(user.elo),
        "wins", user.wins,
        "losses", user.losses
    ));
  }

  @GetMapping("/me")
  public ResponseEntity<Map<String, Object>> me(@RequestParam String username) {
    return users.findByUsername(username).map(u -> ResponseEntity.ok(Map.<String, Object>of(
        "username", u.username,
        "classTag", u.classTag,
        "elo", u.elo,
        "rankTier", Elo.rankTier(u.elo),
        "wins", u.wins,
        "losses", u.losses
    ))).orElse(ResponseEntity.notFound().build());
  }
}
