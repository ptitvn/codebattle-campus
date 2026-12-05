import React from 'react';

export default function Header({ username, setUsername, classTag, setClassTag, profile, onSave }) {
  const tierPrefix = (profile?.rankTier || 'Đồng').split(' ')[0];

  return (
    <header>
      <div className="brand">
        <span className="logo">PTIT</span>
        <span>PTIT Arena</span>
      </div>
      <div className="profile-bar">
        <input
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          placeholder="Tên sinh viên (VD: an_ptit)"
          maxLength={32}
          style={{ width: 170 }}
        />
        <input
          value={classTag}
          onChange={(e) => setClassTag(e.target.value)}
          placeholder="Lớp (VD: D24-CNTT5)"
          maxLength={24}
          style={{ width: 140 }}
        />
        <button onClick={onSave}>Vào đấu trường</button>
        <span className={`badge tier-${tierPrefix}`}>
          {profile ? `${profile.username} (${profile.classTag}) • ${profile.rankTier} (${profile.elo})` : 'Guest'}
        </span>
      </div>
    </header>
  );
}
