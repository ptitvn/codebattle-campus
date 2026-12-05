import React, { useEffect, useState } from 'react';
import { fetchLeaderboard } from '../api';

export default function LeaderboardTab({ defaultClass }) {
  const [mode, setMode] = useState('elo');
  const [subject, setSubject] = useState('DSA');
  const [classTag, setClassTag] = useState(defaultClass || 'D24-CNTT5');
  const [rows, setRows] = useState([]);

  async function load() {
    const data = await fetchLeaderboard(mode, subject, classTag);
    setRows(data);
  }

  useEffect(() => {
    load();
  }, [mode, subject]);

  return (
    <section className="panel">
      <div className="row" style={{ marginBottom: '0.75rem' }}>
        <select value={mode} onChange={(e) => setMode(e.target.value)}>
          <option value="elo">Xếp hạng Elo (1v1)</option>
          <option value="global">Điểm Tổng (Solo + Quiz)</option>
          <option value="subject">Theo môn học</option>
          <option value="class">Theo lớp</option>
        </select>

        {mode === 'subject' && (
          <select value={subject} onChange={(e) => setSubject(e.target.value)}>
            <option value="DSA">CTDL &amp; Giải thuật</option>
            <option value="COMPUTER_NETWORK">Mạng máy tính</option>
            <option value="DATABASE">Cơ sở dữ liệu</option>
            <option value="NETWORK_PROG">Lập trình mạng</option>
          </select>
        )}

        {mode === 'class' && (
          <input
            value={classTag}
            onChange={(e) => setClassTag(e.target.value)}
            placeholder="Mã lớp (VD: D24-CNTT5)"
          />
        )}

        <button className="secondary" onClick={load}>Làm mới</button>
      </div>

      <table>
        <thead>
          <tr><th>#</th><th>Sinh viên</th><th>Lớp</th><th>Rank</th><th>Điểm / Elo</th></tr>
        </thead>
        <tbody>
          {rows.length === 0 ? (
            <tr><td colSpan="5" className="muted">Chưa có dữ liệu xếp hạng.</td></tr>
          ) : (
            rows.map((x) => {
              const tier = (x.rankTier || 'Đồng').split(' ')[0];
              return (
                <tr key={x.user}>
                  <td>#{x.rank}</td>
                  <td><strong>{x.user}</strong></td>
                  <td>{x.classTag || 'PTIT'}</td>
                  <td><span className={`badge tier-${tier}`}>{x.rankTier || 'Đồng'}</span></td>
                  <td>{x.rating ?? x.score}</td>
                </tr>
              );
            })
          )}
        </tbody>
      </table>
    </section>
  );
}
