import React, { useEffect, useState } from 'react';
import { answerQuizQuestion, startQuizMatch } from '../api';

export default function QuizTab({ username }) {
  const [subject, setSubject] = useState('ALL');
  const [quiz, setQuiz] = useState(null);
  const [idx, setIdx] = useState(0);
  const [score, setScore] = useState(0);
  const [secondsLeft, setSecondsLeft] = useState(180);
  const [finished, setFinished] = useState(false);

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
    setSecondsLeft(res.durationSeconds || 180);
    setFinished(false);
  }

  async function handleAnswer(questionId, option) {
    const res = await answerQuizQuestion(quiz.matchId, questionId, option);
    setScore(res.score);
    if (res.finished || idx + 1 >= quiz.questions.length) {
      setFinished(true);
    } else {
      setIdx((i) => i + 1);
    }
  }

  const mm = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const ss = String(secondsLeft % 60).padStart(2, '0');
  const currentQ = quiz?.questions?.[idx];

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

      {quiz && finished && (
        <h3>Hoàn thành! Tổng điểm: {score}</h3>
      )}

      {quiz && !finished && currentQ && (
        <div>
          <div className="muted">Câu {idx + 1} / {quiz.questions.length} • [{currentQ.subject}]</div>
          <h3 style={{ margin: '0.5rem 0 1rem' }}>{currentQ.question}</h3>
          {['A', 'B', 'C', 'D'].map((opt) => (
            <button key={opt} className="quiz-opt" onClick={() => handleAnswer(currentQ.id, opt)}>
              <strong>{opt}.</strong> {currentQ.options[opt]}
            </button>
          ))}
        </div>
      )}
    </section>
  );
}
