package com.ptit.arena.judge;

import com.ptit.arena.model.Submission;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DockerSandbox {
  public record Result(boolean timeout, int exit, String out, String err, int execTimeMs) {}

  @Value("${app.worker.timeout-sec:5}")
  long timeoutSec;

  @Value("${app.worker.java-timeout-sec:8}")
  long javaTimeoutSec;

  public Result run(Submission.Language language, String code, String stdin) throws Exception {
    return switch (language) {
      case PYTHON -> runPython(code, stdin);
      case JAVA -> runJava(code, stdin);
    };
  }

  public Result runPython(String code, String stdin) throws Exception {
    String name = "sbx-py-" + UUID.randomUUID();
    Process p = new ProcessBuilder(
        "docker", "run", "--rm", "-i", "--name", name,
        "--network", "none", "--memory", "128m", "--memory-swap", "128m", "--cpus", "0.5",
        "--pids-limit", "64", "--read-only", "--cap-drop", "ALL",
        "--security-opt", "no-new-privileges", "--user", "65534",
        "python:3.11-alpine", "python", "-c", code
    ).start();
    return executeProcess(p, name, stdin, timeoutSec);
  }

  public Result runJava(String code, String stdin) throws Exception {
    String name = "sbx-java-" + UUID.randomUUID();
    String b64 = Base64.getEncoder().encodeToString(code.getBytes(StandardCharsets.UTF_8));
    String cmd = "echo " + b64 + " | base64 -d > /tmp/Main.java && javac /tmp/Main.java -d /tmp && java -Xmx96m -cp /tmp Main";
    Process p = new ProcessBuilder(
        "docker", "run", "--rm", "-i", "--name", name,
        "--network", "none", "--memory", "192m", "--memory-swap", "192m", "--cpus", "0.5",
        "--pids-limit", "64", "--read-only", "--tmpfs", "/tmp:rw,noexec,nosuid,size=32m",
        "--cap-drop", "ALL", "--security-opt", "no-new-privileges", "--user", "65534",
        "eclipse-temurin:21-jdk-alpine", "sh", "-c", cmd
    ).start();
    return executeProcess(p, name, stdin, javaTimeoutSec);
  }

  private Result executeProcess(Process p, String name, String stdin, long limitSec) throws Exception {
    long start = System.nanoTime();
    try (var w = p.getOutputStream()) {
      w.write(stdin.getBytes(StandardCharsets.UTF_8));
    } catch (Exception ignored) {}

    var out = CompletableFuture.supplyAsync(() -> read(p.getInputStream()));
    var err = CompletableFuture.supplyAsync(() -> read(p.getErrorStream()));
    if (!p.waitFor(limitSec, TimeUnit.SECONDS)) {
      new ProcessBuilder("docker", "kill", name).start().waitFor();
      p.destroyForcibly();
      int elapsed = (int) ((System.nanoTime() - start) / 1_000_000);
      return new Result(true, -1, "", "Time limit exceeded", elapsed);
    }
    int elapsed = (int) ((System.nanoTime() - start) / 1_000_000);
    return new Result(false, p.exitValue(), out.get(), err.get(), elapsed);
  }

  private static String read(InputStream in) {
    try {
      return new String(in.readNBytes(65536), StandardCharsets.UTF_8);
    } catch (Exception e) {
      return "";
    }
  }
}
