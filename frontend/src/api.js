export async function guestLogin(username, classTag) {
  const r = await fetch('/api/auth/guest', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, classTag })
  });
  return r.ok ? r.json() : null;
}

export async function fetchProblems(subject = 'ALL') {
  const r = await fetch('/api/problems?subject=' + encodeURIComponent(subject));
  return r.ok ? r.json() : [];
}

export async function submitSolution(payload) {
  const r = await fetch('/api/submissions', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  return r.ok ? r.json() : null;
}

export async function fetchSubmission(id) {
  const r = await fetch('/api/submissions/' + id);
  return r.ok ? r.json() : null;
}

export async function fetchSubmissions(username) {
  const r = await fetch('/api/submissions?username=' + encodeURIComponent(username));
  return r.ok ? r.json() : [];
}

export async function joinDuel(username, subject) {
  const r = await fetch('/api/duel/join', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, subject })
  });
  return r.json();
}

export async function createDuelRoom(username, subject) {
  const r = await fetch('/api/duel/room/create', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, subject })
  });
  return r.json();
}

export async function joinDuelRoom(username, roomCode) {
  const r = await fetch('/api/duel/room/join', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, roomCode })
  });
  return r.json();
}

export async function fetchDuelStatus(username, subject) {
  const r = await fetch(`/api/duel/status?username=${encodeURIComponent(username)}&subject=${encodeURIComponent(subject)}`);
  return r.json();
}

export async function fetchDuel(id) {
  const r = await fetch('/api/duel/' + id);
  return r.json();
}

export async function fetchDuelHistory(username) {
  const r = await fetch('/api/duel/history?username=' + encodeURIComponent(username));
  return r.ok ? r.json() : [];
}

export async function startQuizMatch(username, subject) {
  const r = await fetch('/api/quiz/start', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, subject })
  });
  return r.json();
}

export async function answerQuizQuestion(matchId, questionId, option) {
  const r = await fetch(`/api/quiz/${matchId}/answer`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ questionId, option })
  });
  return r.json();
}

export async function fetchLeaderboard(mode, subject, classTag) {
  let url = '/api/rating/leaderboard';
  if (mode === 'global') url = '/api/leaderboard';
  if (mode === 'subject') url = '/api/leaderboard?subject=' + encodeURIComponent(subject);
  if (mode === 'class') url = '/api/leaderboard?classTag=' + encodeURIComponent(classTag);
  const r = await fetch(url);
  return r.ok ? r.json() : [];
}
