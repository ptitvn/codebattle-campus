package com.ptit.arena.judge;

import com.ptit.arena.model.Problem;
import com.ptit.arena.model.ProblemTestCase;
import com.ptit.arena.model.Submission;
import com.ptit.arena.queue.RedisSubmissionQueue;
import com.ptit.arena.repository.ProblemRepo;
import com.ptit.arena.repository.ProblemTestCaseRepo;
import com.ptit.arena.repository.SubmissionRepo;
import com.ptit.arena.service.ArenaEvents;
import com.ptit.arena.service.LeaderboardService;
import com.ptit.arena.service.MatchService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.worker.enabled", havingValue = "true")
public class JudgeWorker {
  private static final Logger log = LoggerFactory.getLogger(JudgeWorker.class);
  private final Optional<RedisSubmissionQueue> redisQueue;
  private final SubmissionRepo subs;
  private final ProblemRepo probs;
  private final ProblemTestCaseRepo testCases;
  private final DockerSandbox sandbox;
  private final LeaderboardService board;
  private final MatchService match;
  private final ArenaEvents events;

  public JudgeWorker(
      Optional<RedisSubmissionQueue> redisQueue,
      SubmissionRepo subs,
      ProblemRepo probs,
      ProblemTestCaseRepo testCases,
      DockerSandbox sandbox,
      LeaderboardService board,
      MatchService match,
      ArenaEvents events) {
    this.redisQueue = redisQueue;
    this.subs = subs;
    this.probs = probs;
    this.testCases = testCases;
    this.sandbox = sandbox;
    this.board = board;
    this.match = match;
    this.events = events;
  }

  @EventListener(ApplicationReadyEvent.class)
  void startRedisLoop() {
    if (redisQueue.isEmpty()) return;
    RedisSubmissionQueue q = redisQueue.get();
    Thread t = new Thread(() -> {
      while (true) {
        try {
          Long id = q.pop();
          if (id != null) judge(id);
        } catch (Exception e) {
          log.error("judge loop error", e);
        }
      }
    }, "judge-loop");
    t.setDaemon(true);
    t.start();
  }

  public void judge(Long id) throws Exception {
    Submission s = subs.findById(id).orElseThrow();
    Problem p = probs.findById(s.problemId).orElseThrow();
    List<ProblemTestCase> cases = testCases.findByProblemIdOrderByIdAsc(p.id);
    if (cases.isEmpty()) {
      s.status = Submission.Status.RUNTIME_ERROR;
      s.message = "No test cases configured";
      subs.save(s);
      return;
    }

    s.status = Submission.Status.RUNNING;
    s.totalCases = cases.size();
    s.passedCases = 0;
    subs.save(s);
    publishUpdate(s);

    int passed = 0;
    int maxTimeMs = 0;
    Submission.Status finalStatus = Submission.Status.ACCEPTED;
    String msg = "Passed " + cases.size() + "/" + cases.size() + " test cases";

    for (int i = 0; i < cases.size(); i++) {
      ProblemTestCase tc = cases.get(i);
      var r = sandbox.run(s.language, s.code, tc.inputData);
      maxTimeMs = Math.max(maxTimeMs, r.execTimeMs());
      if (r.timeout()) {
        finalStatus = Submission.Status.TIME_LIMIT;
        msg = "Time Limit Exceeded on test #" + (i + 1);
        break;
      }
      if (r.exit() != 0) {
        finalStatus = (s.language == Submission.Language.JAVA && r.err().contains("error:"))
            ? Submission.Status.COMPILE_ERROR
            : Submission.Status.RUNTIME_ERROR;
        String errSnippet = r.err().isBlank() ? "Exit code " + r.exit() : r.err().strip();
        msg = "Error on test #" + (i + 1) + ": " + errSnippet.substring(0, Math.min(200, errSnippet.length()));
        break;
      }
      if (!r.out().strip().equals(tc.expectedOutput.strip())) {
        finalStatus = Submission.Status.WRONG_ANSWER;
        msg = "Wrong Answer on test #" + (i + 1);
        break;
      }
      passed++;
    }

    s.passedCases = passed;
    s.execTimeMs = maxTimeMs;
    s.status = finalStatus;
    s.message = msg;
    subs.save(s);

    if (s.status == Submission.Status.ACCEPTED) {
      if (s.matchId != null) {
        match.finish(s.matchId, s.username);
      } else {
        board.addScore(s.username, p.subject, 10);
      }
    }
    publishUpdate(s);
    log.info("submission {} ({}) -> {} [{}/{}]", id, s.language, s.status, passed, cases.size());
  }

  private void publishUpdate(Submission s) {
    events.publish("submission", Map.of(
        "id", s.id,
        "username", s.username,
        "status", s.status.name(),
        "passedCases", s.passedCases,
        "totalCases", s.totalCases,
        "execTimeMs", s.execTimeMs,
        "message", s.message == null ? "" : s.message
    ));
  }
}
