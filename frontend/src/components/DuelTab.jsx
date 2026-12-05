import React, { useEffect, useRef, useState } from 'react';
import { fetchDuel, fetchDuelStatus, fetchProblems, fetchSubmission, joinDuel, submitSolution } from '../api';

export default function DuelTab({ username, onProfileRefresh }) {
  const [subject, setSubject] = useState('DSA');
  const [duelState, setDuelState] = useState('Chưa ghép cặp');
  const [duel, setDuel] = useState(null);
  const [problem, setProblem] = useState(null);
  const [language, setLanguage] = useState('PYTHON');
  const [code, setCode] = useState('');
  const [subStatus, setSubStatus] = useState('');
  const [subMsg, setSubMsg] = useState('');
  const duelRef = useRef(null);

  duelRef.current = duel;

  useEffect(() => {
    const evt = new EventSource('/api/events/stream');
    evt.addEventListener('duel', async (e) => {
      const data = JSON.parse(e.data);
      if (duelRef.current && duelRef.current.id === data.duelId && data.status === 'FINISHED') {
        const updated = await fetchDuel(data.duelId);
        setDuel(updated);
        setDuelState(`Kết thúc • Người thắng: ${updated.winner}`);
        onProfileRefresh();
      }
    });
    return () => evt.close();
  }, [onProfileRefresh]);

  async function openDuel(duelId) {
    const d = await fetchDuel(duelId);
    setDuel(d);
    setDuelState(d.status === 'FINISHED' ? `Kết thúc • Thắng: ${d.winner}` : 'Đang đấu 1v1');
    const probs = await fetchProblems('ALL');
    const p = probs.find((x) => x.id === d.problemId) || probs[0];
    if (p) {
      setProblem(p);
      setCode(language === 'JAVA' ? p.starterJava : p.starterPython);
    }
  }

  async function handleJoin() {
    const res = await joinDuel(username, subject);
    if (res.status === 'WAITING') {
      setDuelState('Đang tìm đối thủ...');
      const poll = setInterval(async () => {
        const st = await fetchDuelStatus(username, subject);
        if (st.status === 'MATCHED') {
          clearInterval(poll);
          openDuel(st.duelId);
        }
      }, 1500);
    } else if (res.status === 'MATCHED') {
      openDuel(res.duelId);
    }
  }

  async function handleSubmit() {
    if (!duel || !problem) return;
    const res = await submitSolution({
      problemId: problem.id,
      username,
      code,
      language,
      matchId: duel.id
    });
    if (!res) {
      setSubStatus('ERROR');
      return;
    }
    setSubStatus('PENDING');
    setSubMsg('Đang chấm trong Docker Sandbox...');
    const timer = setInterval(async () => {
      const sub = await fetchSubmission(res.id);
      if (!sub) return;
      setSubStatus(sub.status);
      setSubMsg(sub.message ? `${sub.message} (${sub.execTimeMs}ms)` : '');
      if (!['PENDING', 'RUNNING'].includes(sub.status)) {
        clearInterval(timer);
        const updated = await fetchDuel(duel.id);
        setDuel(updated);
        if (updated.status === 'FINISHED') {
          setDuelState(`Kết thúc • Người thắng: ${updated.winner}`);
          onProfileRefresh();
        }
      }
    }, 900);
  }

  return (
    <section className="panel">
      <div className="row" style={{ justifyContent: 'space-between', marginBottom: '1rem' }}>
        <div className="row">
          <select value={subject} onChange={(e) => setSubject(e.target.value)}>
            <option value="DSA">Cấu trúc dữ liệu &amp; Giải thuật</option>
            <option value="NETWORK_PROG">Lập trình mạng</option>
          </select>
          <button onClick={handleJoin}>Tìm đối thủ 1v1</button>
          <span className="badge">{duelState}</span>
        </div>
        {duel && <div className="muted">{duel.player1} vs {duel.player2}</div>}
      </div>

      {duel && problem && (
        <div className="grid-2">
          <div>
            <h3 style={{ marginTop: 0 }}>{problem.title}</h3>
            <p className="muted">{problem.description}</p>
            <strong className="muted">Sample Input</strong>
            <div className="io-box">{problem.sampleInput}</div>
            <strong className="muted" style={{ display: 'block', marginTop: '0.5rem' }}>Sample Output</strong>
            <div className="io-box">{problem.sampleOutput}</div>
          </div>
          <div>
            <div className="row" style={{ justifyContent: 'space-between', marginBottom: '0.5rem' }}>
              <select
                value={language}
                onChange={(e) => {
                  const l = e.target.value;
                  setLanguage(l);
                  setCode(l === 'JAVA' ? problem.starterJava : problem.starterPython);
                }}
              >
                <option value="PYTHON">Python 3.11</option>
                <option value="JAVA">Java 21</option>
              </select>
              <button onClick={handleSubmit}>Nộp bài 1v1</button>
            </div>
            <textarea className="code" value={code} onChange={(e) => setCode(e.target.value)} />
            <div className="row" style={{ marginTop: '0.75rem' }}>
              {subStatus && <span className={`status-pill st-${subStatus}`}>{subStatus}</span>}
              <span className="muted">{subMsg}</span>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
