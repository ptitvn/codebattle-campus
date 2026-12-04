package com.ptit.arena;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class DockerSandbox {
  record Result(boolean timeout, int exit, String out, String err) {}
  @Value("${app.worker.timeout-sec}") long timeoutSec;

  Result runPython(String code, String stdin) throws Exception {
    String name = "sbx-" + UUID.randomUUID();
    // Code truyền qua argv (không qua shell) => không có shell injection, không cần mount thư mục host.
    Process p = new ProcessBuilder("docker", "run", "--rm", "-i", "--name", name,
        "--network", "none", "--memory", "128m", "--memory-swap", "128m", "--cpus", "0.5",
        "--pids-limit", "64", "--read-only", "--cap-drop", "ALL",
        "--security-opt", "no-new-privileges", "--user", "65534",
        "python:3.11-alpine", "python", "-c", code).start();
    try (var w = p.getOutputStream()) { w.write(stdin.getBytes()); } catch (Exception ignored) {}
    var out = CompletableFuture.supplyAsync(() -> read(p.getInputStream()));
    var err = CompletableFuture.supplyAsync(() -> read(p.getErrorStream()));
    if (!p.waitFor(timeoutSec, TimeUnit.SECONDS)) {
      new ProcessBuilder("docker", "kill", name).start().waitFor();
      p.destroyForcibly();
      return new Result(true, -1, "", "");
    }
    return new Result(false, p.exitValue(), out.get(), err.get());
  }
  private static String read(InputStream in) {
    try { return new String(in.readNBytes(65536)); } catch (Exception e) { return ""; }
  }
}
