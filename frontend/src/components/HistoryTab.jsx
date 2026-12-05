import React, { useEffect, useState } from 'react';
import { fetchDuelHistory, fetchSubmissions } from '../api';

export default function HistoryTab({ username, profile }) {
  const [subs, setSubs] = useState([]);
  const [duels, setDuels] = useState([]);

  async function load() {
    const [s, d] = await Promise.all([fetchSubmissions(username), fetchDuelHistory(username)]);
    setSubs(s);
    setDuels(d);
  }

  useEffect(() => {
    load();
  }, [username]);

  const wins = profile?.wins ?? 0;
  const losses = profile?.losses ?? 0;
  const totalMatches = wins + losses;
  const winRate = totalMatches > 0 ? Math.round((wins / totalMatches) * 100) : 0;
  const elo = profile?.elo ?? 1000;
  const nextMilestone = elo < 1100 ? 1100 : elo < 1300 ? 1300 : elo < 1600 ? 1600 : 2000;
  const progressPct = Math.min(100, Math.round((elo / nextMilestone) * 100));

  return (
    <section className="panel">
      <div className="row" style={{ justifyContent: 'space-between', marginBottom: '1rem' }}>
        <h3 style={{ margin: 0 }}>Hồ sơ &amp; Lịch sử thi đấu</h3>
        <button className="secondary" onClick={load}>Làm mới</button>
      </div>

      <div className="card-grid">
        <div className="stat-card">
          <div className="label">Hạng hiện tại</div>
          <div className="value">{profile?.rankTier || 'Đồng'} ({elo})</div>
          <div className="progress-track">
            <div className="progress-fill" style={{ width: `${progressPct}%` }} />
          </div>
          <div className="muted" style={{ fontSize: '0.78rem' }}>Mục tiêu tiếp theo: {nextMilestone} Elo</div>
        </div>
        <div className="stat-card">
          <div className="label">Trận thắng / Tổng trận 1v1</div>
          <div className="value">{wins} / {totalMatches}</div>
          <div className="muted" style={{ fontSize: '0.82rem' }}>Tỷ lệ thắng: {winRate}%</div>
        </div>
        <div className="stat-card">
          <div className="label">Lớp / Đơn vị</div>
          <div className="value">{profile?.classTag || 'PTIT'}</div>
          <div className="muted" style={{ fontSize: '0.82rem' }}>@{username}</div>
        </div>
      </div>

      <div className="grid-2">
        <div>
          <h4 style={{ marginBottom: '0.4rem' }}>Lịch sử nộp bài gần đây</h4>
          <table>
            <thead>
              <tr><th>#</th><th>Bài</th><th>Ngôn ngữ</th><th>Kết quả</th><th>Test</th></tr>
            </thead>
            <tbody>
              {subs.length === 0 ? (
                <tr><td colSpan="5" className="muted">Chưa có bài nộp nào.</td></tr>
              ) : (
                subs.map((s) => (
                  <tr key={s.id}>
                    <td>#{s.id}</td>
                    <td>Bài {s.problemId}</td>
                    <td>{s.language}</td>
                    <td><span className={`status-pill st-${s.status}`}>{s.status}</span></td>
                    <td>{s.passedCases}/{s.totalCases} ({s.execTimeMs}ms)</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div>
          <h4 style={{ marginBottom: '0.4rem' }}>Lịch sử đấu 1v1</h4>
          <table>
            <thead>
              <tr><th>Phòng</th><th>Môn</th><th>Đối thủ</th><th>Kết quả</th></tr>
            </thead>
            <tbody>
              {duels.length === 0 ? (
                <tr><td colSpan="4" className="muted">Chưa tham gia trận 1v1 nào.</td></tr>
              ) : (
                duels.map((d) => {
                  const opponent = d.player1 === username ? d.player2 : d.player1;
                  const result = d.status !== 'FINISHED'
                    ? 'Đang đấu'
                    : d.winner === username ? 'Thắng' : 'Thua';
                  return (
                    <tr key={d.id}>
                      <td>#{d.id}</td>
                      <td>{d.subject}</td>
                      <td>{opponent}</td>
                      <td>
                        <span className={`status-pill ${result === 'Thắng' ? 'st-ACCEPTED' : result === 'Thua' ? 'st-WRONG_ANSWER' : 'st-PENDING'}`}>
                          {result}
                        </span>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  );
}
