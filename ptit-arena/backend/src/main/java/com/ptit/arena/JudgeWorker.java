package com.ptit.arena;
import org.slf4j.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.worker.enabled", havingValue = "true")
class JudgeWorker {
  private static final Logger log = LoggerFactory.getLogger(JudgeWorker.class);
  private final SubmissionQueue queue; private final SubmissionRepo subs; private final ProblemRepo probs;
  private final DockerSandbox sandbox; private final Leaderboard board; private final MatchService match;
  JudgeWorker(SubmissionQueue q, SubmissionRepo s, ProblemRepo p, DockerSandbox d, Leaderboard b, MatchService m) {
    queue = q; subs = s; probs = p; sandbox = d; board = b; match = m; }

  @EventListener(ApplicationReadyEvent.class)
  void start() {
    Thread t = new Thread(() -> { while (true) {
      try { Long id = queue.pop(); if (id != null) judge(id); }
      catch (Exception e) { log.error("judge loop error", e); }
    }}, "judge-loop");
    t.setDaemon(true); t.start();
  }

  void judge(Long id) throws Exception {
    Submission s = subs.findById(id).orElseThrow();
    Problem p = probs.findById(s.problemId).orElseThrow();
    s.status = Submission.Status.RUNNING; subs.save(s);
    var r = sandbox.runPython(s.code, p.input);
    s.status = r.timeout() ? Submission.Status.TIME_LIMIT
        : r.exit() != 0 ? Submission.Status.RUNTIME_ERROR
        : r.out().strip().equals(p.expected.strip()) ? Submission.Status.ACCEPTED
        : Submission.Status.WRONG_ANSWER;
    subs.save(s);
    if (s.status == Submission.Status.ACCEPTED) {
      if (s.matchId != null) match.finish(s.matchId, s.username); else board.addScore(s.username, 10);
    }
    log.info("submission {} -> {}", id, s.status);
  }
}
