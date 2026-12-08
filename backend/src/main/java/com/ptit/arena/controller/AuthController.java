package com.ptit.arena.controller;
import com.ptit.arena.model.ArenaUser;
import com.ptit.arena.repository.ArenaUserRepo;
import com.ptit.arena.service.Elo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api")
public class AuthController {
 private final ArenaUserRepo users; private final PasswordEncoder encoder;
 public AuthController(ArenaUserRepo users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 public record Register(@NotBlank @Pattern(regexp="[a-zA-Z0-9_]{3,32}") String username,@NotBlank @Size(min=10,max=64) String password,@Size(max=24) String classTag){}
 @GetMapping("/auth/csrf") public Map<String,String> csrf(CsrfToken token){return Map.of("token",token.getToken());}
 @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED) public void register(@Valid @RequestBody Register req){
 if(users.findByUsername(req.username()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT);
 if(req.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 ArenaUser u=new ArenaUser();u.username=req.username();u.passwordHash=encoder.encode(req.password());u.guestToken=UUID.randomUUID().toString();u.classTag=req.classTag()==null||req.classTag().isBlank()?"PTIT":req.classTag();users.save(u);}
 @GetMapping("/me") public Map<String,Object> me(Principal principal){ArenaUser u=users.findByUsername(principal.getName()).orElseThrow();return Map.of("username",u.username,"classTag",u.classTag,"role",u.role,"elo",u.elo,"rankTier",Elo.rankTier(u.elo),"wins",u.wins,"losses",u.losses);}
}
