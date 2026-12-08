async function securedFetch(url, options={}) {
 const method=(options.method||'GET').toUpperCase();
 if(!['GET','HEAD','OPTIONS'].includes(method)){
  const r=await fetch('/api/auth/csrf'); if(!r.ok) throw new Error('Không thể xác thực yêu cầu');
  const {token}=await r.json(); options={...options,headers:{...options.headers,'X-XSRF-TOKEN':token}};
 }
 return fetch(url,options);
}
export async function request(url,options={}){
 const r=await securedFetch(url,{...options,headers:{'Content-Type':'application/json',...options.headers}});
 if(!r.ok)throw new Error(({401:'Tên đăng nhập hoặc mật khẩu không đúng / phiên hết hạn',403:'Không có quyền truy cập',409:'Tên đăng nhập đã tồn tại',400:'Dữ liệu không hợp lệ'})[r.status]||`Lỗi ${r.status}`);
 if(r.status===204||r.status===201)return null;
 return r.json();
}
export async function fetchProblems(subject = 'ALL') {
  const r = await securedFetch('/api/problems?subject=' + encodeURIComponent(subject));
  return r.ok ? r.json() : [];
}

export async function submitSolution(payload) {
  const r = await securedFetch('/api/submissions', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  return r.ok ? r.json() : null;
}

export async function fetchSubmission(id) {
  const r = await securedFetch('/api/submissions/' + id);
  return r.ok ? r.json() : null;
}

export async function fetchSubmissions(username) {
  const r = await securedFetch('/api/submissions?username=' + encodeURIComponent(username));
  return r.ok ? r.json() : [];
}

export async function joinDuel(username, subject) {
  const r = await securedFetch('/api/duel/join', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, subject })
  });
  return r.json();
}

export async function createDuelRoom(username, subject) {
  const r = await securedFetch('/api/duel/room/create', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, subject })
  });
  return r.json();
}

export async function joinDuelRoom(username, roomCode) {
  const r = await securedFetch('/api/duel/room/join', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, roomCode })
  });
  return r.json();
}

export async function fetchDuelStatus(username, subject) {
  const r = await securedFetch(`/api/duel/status?username=${encodeURIComponent(username)}&subject=${encodeURIComponent(subject)}`);
  return r.json();
}

export async function fetchDuel(id) {
  const r = await securedFetch('/api/duel/' + id);
  return r.json();
}

export async function fetchDuelHistory(username) {
  const r = await securedFetch('/api/duel/history?username=' + encodeURIComponent(username));
  return r.ok ? r.json() : [];
}

export async function startQuizMatch(username, subject) {
  const r = await securedFetch('/api/quiz/start', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, subject })
  });
  return r.json();
}

export async function answerQuizQuestion(matchId, questionId, option) {
  const r = await securedFetch(`/api/quiz/${matchId}/answer`, {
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
  const r = await securedFetch(url);
  return r.ok ? r.json() : [];
}
