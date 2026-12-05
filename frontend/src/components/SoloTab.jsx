import React, { useEffect, useState } from 'react';
import { fetchProblems, fetchSubmission, submitSolution } from '../api';

export default function SoloTab({ username }) {
  const [subject, setSubject] = useState('ALL');
  const [problems, setProblems] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [language, setLanguage] = useState('PYTHON');
  const [code, setCode] = useState('');
  const [status, setStatus] = useState('');
  const [msg, setMsg] = useState('');
  const [progress, setProgress] = useState(null);

  useEffect(() => {
    fetchProblems(subject).then((list) => {
      setProblems(list);
      if (list.length > 0) {
        setSelectedId(list[0].id);
        setCode(language === 'JAVA' ? list[0].starterJava : list[0].starterPython);
      } else {
        setSelectedId(null);
      }
    });
  }, [subject]);

  const currentProblem = problems.find((p) => p.id === selectedId);

  function handleProblemChange(id) {
    const numId = Number(id);
    setSelectedId(numId);
    setStatus('');
    setMsg('');
    setProgress(null);
    const p = problems.find((x) => x.id === numId);
    if (p) setCode(language === 'JAVA' ? p.starterJava : p.starterPython);
  }

  function handleLanguageChange(lang) {
    setLanguage(lang);
    if (currentProblem) {
      setCode(lang === 'JAVA' ? currentProblem.starterJava : currentProblem.starterPython);
    }
  }

  async function handleSubmit() {
    if (!currentProblem) return;
    const res = await submitSolution({
      problemId: currentProblem.id,
      username,
      code,
      language
    });
    if (!res) {
      setStatus('ERROR');
      setMsg('Không thể gửi bài (kiểm tra kết nối backend/Redis).');
      return;
    }
    setStatus('PENDING');
    setProgress(null);
    setMsg('Đang chờ Docker Sandbox chấm bài...');
    const timer = setInterval(async () => {
      const sub = await fetchSubmission(res.id);
      if (!sub) return;
      setStatus(sub.status);
      if (sub.totalCases > 0) {
        setProgress({ passed: sub.passedCases, total: sub.totalCases });
      }
      setMsg(sub.message ? `${sub.message} (${sub.execTimeMs}ms)` : '');
      if (!['PENDING', 'RUNNING'].includes(sub.status)) {
        clearInterval(timer);
      }
    }, 900);
  }

  function handleKeyDown(e) {
    if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
      e.preventDefault();
      handleSubmit();
    }
  }

  return (
    <section className="panel">
      <div className="row" style={{ marginBottom: '1rem' }}>
        <label className="muted">Môn học:</label>
        <select value={subject} onChange={(e) => setSubject(e.target.value)}>
          <option value="ALL">Tất cả môn</option>
          <option value="DSA">Cấu trúc dữ liệu &amp; Giải thuật</option>
          <option value="NETWORK_PROG">Lập trình mạng</option>
        </select>
        <label className="muted">Bài tập:</label>
        <select value={selectedId || ''} onChange={(e) => handleProblemChange(e.target.value)}>
          {problems.map((p) => (
            <option key={p.id} value={p.id}>#{p.id} - {p.title}</option>
          ))}
        </select>
        {currentProblem && <span className="badge">{currentProblem.difficulty}</span>}
      </div>

      {currentProblem && (
        <div className="grid-2">
          <div>
            <h3 style={{ marginTop: 0 }}>{currentProblem.title}</h3>
            <p className="muted">{currentProblem.description}</p>
            <div style={{ marginTop: '0.75rem' }}>
              <strong className="muted">Sample Input</strong>
              <div className="io-box">{currentProblem.sampleInput}</div>
            </div>
            <div style={{ marginTop: '0.75rem' }}>
              <strong className="muted">Sample Output</strong>
              <div className="io-box">{currentProblem.sampleOutput}</div>
            </div>
          </div>
          <div>
            <div className="row" style={{ justifyContent: 'space-between', marginBottom: '0.5rem' }}>
              <select value={language} onChange={(e) => handleLanguageChange(e.target.value)}>
                <option value="PYTHON">Python 3.11</option>
                <option value="JAVA">Java 21</option>
              </select>
              <div className="row">
                <span className="muted" style={{ fontSize: '0.8rem' }}>Ctrl + Enter để nộp</span>
                <button onClick={handleSubmit}>Nộp bài (Docker Sandbox)</button>
              </div>
            </div>
            <textarea
              className="code"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              onKeyDown={handleKeyDown}
            />
            {progress && (
              <div className="progress-track">
                <div
                  className="progress-fill"
                  style={{ width: `${Math.round((progress.passed / progress.total) * 100)}%` }}
                />
              </div>
            )}
            <div className="row" style={{ marginTop: '0.75rem' }}>
              {status && <span className={`status-pill st-${status}`}>{status}</span>}
              <span className="muted">{msg}</span>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
