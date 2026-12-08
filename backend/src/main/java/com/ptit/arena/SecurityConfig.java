package com.ptit.arena;

import com.ptit.arena.model.ArenaUser;
import com.ptit.arena.repository.ArenaUserRepo;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {
  @Bean
  PasswordEncoder encoder() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  UserDetailsService users(ArenaUserRepo repo) {
    return name -> repo.findByUsername(name)
        .filter(u -> u.passwordHash != null)
        .map(u -> User.withUsername(u.username).password(u.passwordHash).roles(u.role).build())
        .orElseThrow(() -> new UsernameNotFoundException("Invalid account"));
  }

  @Bean
  ApplicationRunner adminBootstrap(
      ArenaUserRepo repo,
      PasswordEncoder encoder,
      @Value("${app.admin.username:admin}") String adminUser,
      @Value("${app.admin.password:}") String adminPass) {
    return args -> {
      if (adminPass == null || adminPass.isBlank() || repo.findByUsername(adminUser).isPresent()) {
        return;
      }
      ArenaUser admin = new ArenaUser();
      admin.username = adminUser;
      admin.passwordHash = encoder.encode(adminPass);
      admin.guestToken = UUID.randomUUID().toString();
      admin.classTag = "ADMIN";
      admin.role = "ADMIN";
      repo.save(admin);
    };
  }

  @Bean
  SecurityFilterChain security(HttpSecurity h) throws Exception {
    return h
        .csrf(c -> c
            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
        .authorizeHttpRequests(a -> a
            .requestMatchers("/api/auth/csrf", "/api/auth/register", "/api/auth/login", "/actuator/health", "/actuator/prometheus")
            .permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated())
        .formLogin(f -> f
            .loginProcessingUrl("/api/auth/login")
            .successHandler((q, s, a) -> s.setStatus(204))
            .failureHandler((q, s, e) -> s.setStatus(401)))
        .logout(l -> l
            .logoutUrl("/api/auth/logout")
            .logoutSuccessHandler((q, s, a) -> s.setStatus(204)))
        .exceptionHandling(e -> e
            .authenticationEntryPoint((q, s, x) -> s.setStatus(401)))
        .build();
  }
}
