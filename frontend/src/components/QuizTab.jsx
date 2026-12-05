import React, { useEffect, useState } from 'react';
import { answerQuizQuestion, startQuizMatch } from '../api';

export default function QuizTab({ username }) {
  const [subject, setSubject] = useState('ALL');
  const [quiz, setQuiz] = useState(null);
  const [idx, setIdx] = useState(0);
  const [score, setScore] = useState(0);
  const [secondsLeft, setSecondsLeft] = useState(180);
  const [finished, setFinished] = useState(false);
  const [feedback, setFeedback] = useState(null); // { chosen, correctOption }

  useEffect(() => {
    if (!quiz || finished) return;
    const t = setInterval(() => {
      setSecondsLeft((s) => {
        if (s <= 1) {
          setFinished(true);
          return 0;
        }
        return s - 1;
      });
    }, 1000);
    return () => clearInterval(t);
  }, [quiz, finished]);

  async function handleStart() {
    const res = await startQuizMatch(username, subject);
    setQuiz(res);
    setIdx(0);
    setScore(0);
    setFeedback(null);
    setSecondsLeft(res.durationSeconds || 180);
    setFinished(false);
  }

  async function handleAnswer(questionId, option) {
    if (feedback) return;
    const res = await answerQuizQuestion(quiz.matchId, questionId, option);
    setScore(res.score);
    setFeedback({ chosen: option, correctOption: res.correctOption });

    setTimeout(() => {
      setFeedback(null);
      if (res.finished || idx + 1 >= quiz.questions.length) {
        setFinished(true);
      } else {
        setIdx((i) => i + 1);
      }
    }, 650);
  }

  const mm = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const ss = String(secondsLeft % 60).padStart(2, '0');
  const currentQ = quiz?.questions?.[idx];
  const pct = quiz ? Math.round(((idx + (finished ? 1 : 0)) / quiz.questions.length) * 100) : 0;

  return (
    <section className="panel">
      <div className="row" style={{ justifyContent: 'space-between', marginBottom: '1rem' }}>
        <div className="row">
          <select value={subject} onChange={(e) => setSubject(e.target.value)}>
            <option value="ALL">Tổng hợp CNTT</option>
            <option value="DSA">Cấu trúc dữ liệu &amp; Giải thuật</option>
            <option value="COMPUTER_NETWORK">Mạng máy tính</option>
            <option value="DATABASE">Cơ sở dữ liệu</option>
            <option value="NETWORK_PROG">Lập trình mạng</option>
          </select>
          <button onClick={handleStart}>Bắt đầu đấu nhanh (3 phút)</button>
        </div>
        <div className="row">
          <span className="badge">{mm}:{ss}</span>
          <span className="badge">Điểm: {score}</span>
        </div>
      </div>

      {!quiz && (
        <div className="muted">Chọn môn học và bấm Bắt đầu để thi thử 15 câu trắc nghiệm nhanh!</div>
      )}

      {quiz && (
        <div className="progress-track">
          <div className="progress-fill" style={{ width: `${pct}%` }} />
        </div>
      )}

      {quiz && finished && (
        <div style={{ marginTop: '1rem' }}>
          <h3>Hoàn thành! Tổng điểm: {score} / {quiz.questions.length * 10}</h3>
          <p className="muted">Điểm của bạn đã được ghi nhận vào Bảng xếp hạng.</p>
        </div>
      )}

      {quiz && !finished && currentQ && (
        <div style={{ marginTop: '0.75rem' }}>
          <div className="muted">Câu {idx + 1} / {quiz.questions.length} • [{currentQ.subject}]</div>
          <h3 style={{ margin: '0.5rem 0 1rem' }}>{currentQ.question}</h3>
          {['A', 'B', 'C', 'D'].map((opt) => {
            let cls = 'quiz-opt';
            if (feedback) {
              if (opt === feedback.correctOption) cls += ' opt-correct';
              else if (opt === feedback.chosen) cls += ' opt-wrong';
            }
            return (
              <button
                key={opt}
                className={cls}
                disabled={Boolean(feedback)}
                onClick={() => handleAnswer(currentQ.id, opt)}
              >
                <strong>{opt}.</strong> {currentQ.options[opt]}
              </button>
            );
          })}
        </div>
      )}
    </section>
  );
}
