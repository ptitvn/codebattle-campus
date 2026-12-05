import React, { useCallback, useEffect, useState } from 'react';
import { guestLogin } from './api';
import Header from './components/Header';
import SoloTab from './components/SoloTab';
import DuelTab from './components/DuelTab';
import QuizTab from './components/QuizTab';
import LeaderboardTab from './components/LeaderboardTab';
import HistoryTab from './components/HistoryTab';

export default function App() {
  const [username, setUsername] = useState(
    () => localStorage.getItem('ptit_user') || 'guest_' + Math.floor(Math.random() * 9000 + 1000)
  );
  const [classTag, setClassTag] = useState(() => localStorage.getItem('ptit_class') || 'D24-CNTT5');
  const [profile, setProfile] = useState(null);
  const [tab, setTab] = useState('solo');
  const [toast, setToast] = useState('');

  const syncGuest = useCallback(async () => {
    const cleanUser = username.trim() || 'guest';
    const cleanClass = classTag.trim() || 'PTIT';
    localStorage.setItem('ptit_user', cleanUser);
    localStorage.setItem('ptit_class', cleanClass);
    const data = await guestLogin(cleanUser, cleanClass);
    if (data) setProfile(data);
  }, [username, classTag]);

  useEffect(() => {
    syncGuest();
  }, []);

  useEffect(() => {
    const evt = new EventSource('/api/events/stream');
    const show = (msg) => {
      setToast(msg);
      setTimeout(() => setToast(''), 4000);
    };
    evt.addEventListener('submission', (e) => {
      const s = JSON.parse(e.data);
      if (s.status === 'ACCEPTED') show(`${s.username} vừa AC bài nộp #${s.id}!`);
    });
    evt.addEventListener('duel', (e) => {
      const d = JSON.parse(e.data);
      if (d.status === 'FINISHED') show(`${d.winner} vừa thắng trận 1v1 #${d.duelId}!`);
    });
    return () => evt.close();
  }, []);

  return (
    <>
      <Header
        username={username}
        setUsername={setUsername}
        classTag={classTag}
        setClassTag={setClassTag}
        profile={profile}
        onSave={syncGuest}
      />

      <nav className="tabs">
        <button className={tab === 'solo' ? 'active' : ''} onClick={() => setTab('solo')}>
          Luyện Tập (Solo)
        </button>
        <button className={tab === 'duel' ? 'active' : ''} onClick={() => setTab('duel')}>
          Đấu 1v1 &amp; Phòng
        </button>
        <button className={tab === 'quiz' ? 'active' : ''} onClick={() => setTab('quiz')}>
          Đấu Nhanh 3 Phút (Quiz)
        </button>
        <button className={tab === 'board' ? 'active' : ''} onClick={() => setTab('board')}>
          Bảng Xếp Hạng
        </button>
        <button className={tab === 'history' ? 'active' : ''} onClick={() => setTab('history')}>
          Hồ sơ &amp; Lịch sử
        </button>
      </nav>

      <main>
        {tab === 'solo' && <SoloTab username={username} />}
        {tab === 'duel' && <DuelTab username={username} onProfileRefresh={syncGuest} />}
        {tab === 'quiz' && <QuizTab username={username} />}
        {tab === 'board' && <LeaderboardTab defaultClass={classTag} />}
        {tab === 'history' && <HistoryTab username={username} profile={profile} />}
      </main>

      {toast && <div className="toast">{toast}</div>}
    </>
  );
}
