let currentUser = localStorage.getItem('ptit_user') || 'guest_' + Math.floor(Math.random() * 9000 + 1000);
let currentClass = localStorage.getItem('ptit_class') || 'D24-CNTT5';
let problemsCache = [];
let activeDuel = null;
let quizState = null;
let quizTimerInt = null;

function inpUser() { return document.getElementById('inp-user'); }
function inpClass() { return document.getElementById('inp-class'); }
function esc(s) { return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }

inpUser().value = currentUser;
inpClass().value = currentClass;

function switchTab(id, btn) {
  document.querySelectorAll('.panel').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('nav.tabs button').forEach(b => b.classList.remove('active'));
  document.getElementById('tab-' + id).classList.add('active');
  btn.classList.add('active');
  if (id === 'board') loadLeaderboard();
}

async function saveGuest() {
  currentUser = inpUser().value.trim() || 'guest';
  currentClass = inpClass().value.trim() || 'PTIT';
  localStorage.setItem('ptit_user', currentUser);
  localStorage.setItem('ptit_class', currentClass);
  const r = await fetch('/api/auth/guest', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: currentUser, classTag: currentClass })
  });
  if (r.ok) {
    const u = await r.json();
    const badge = document.getElementById('user-badge');
    badge.textContent = `${u.username} (${u.classTag}) • ${u.rankTier} (${u.elo})`;
    badge.className = 'badge tier-' + u.rankTier.split(' ')[0];
  }
}

async function loadProblems() {
  const subj = document.getElementById('solo-subject').value;
  const r = await fetch('/api/problems?subject=' + encodeURIComponent(subj));
  problemsCache = await r.json();
  const sel = document.getElementById('solo-problem');
  sel.innerHTML = problemsCache.map(p => `<option value="${p.id}">#${p.id} - ${esc(p.title)}</option>`).join('');
  selectProblem();
}

function selectProblem() {
  const id = Number(document.getElementById('solo-problem').value);
  const p = problemsCache.find(x => x.id === id);
  if (!p) return;
  document.getElementById('prob-title').textContent = p.title;
  document.getElementById('prob-desc').textContent = p.description;
  document.getElementById('prob-in').textContent = p.sampleInput;
  document.getElementById('prob-out').textContent = p.sampleOutput;
  document.getElementById('solo-diff').textContent = p.difficulty;
  applyStarter('solo', p);
}

function applyStarter(mode, prob) {
  const lang = document.getElementById(mode + '-lang').value;
  const targetId = mode === 'solo' ? Number(document.getElementById('solo-problem').value) : activeDuel?.problemId;
  const p = prob || problemsCache.find(x => x.id === targetId);
  if (!p) return;
  document.getElementById(mode + '-code').value = lang === 'JAVA' ? p.starterJava : p.starterPython;
}

async function submitCode(mode) {
  const problemId = mode === 'solo' ? Number(document.getElementById('solo-problem').value) : activeDuel.problemId;
  const language = document.getElementById(mode + '-lang').value;
  const code = document.getElementById(mode + '-code').value;
  const matchId = mode === 'duel' ? activeDuel.id : null;
  const stEl = document.getElementById(mode === 'solo' ? 'solo-status' : 'duel-sub-status');
  const msgEl = document.getElementById(mode === 'solo' ? 'solo-msg' : 'duel-sub-msg');

  const r = await fetch('/api/submissions', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ problemId, username: currentUser, code, language, matchId })
  });
  if (!r.ok) { stEl.textContent = 'ERROR'; return; }
  const { id } = await r.json();
  stEl.textContent = 'PENDING';
  stEl.className = 'status-pill st-PENDING';
  msgEl.textContent = 'Đang chờ Docker Sandbox chấm bài...';

  const t = setInterval(async () => {
    const j = await (await fetch('/api/submissions/' + id)).json();
    stEl.textContent = j.status;
    stEl.className = 'status-pill st-' + j.status;
    msgEl.textContent = j.message ? `${j.message} (${j.execTimeMs}ms)` : '';
    if (!['PENDING', 'RUNNING'].includes(j.status)) {
      clearInterval(t);
      if (mode === 'duel') refreshDuel();
    }
  }, 900);
}

async function joinDuel() {
  const subject = document.getElementById('duel-subject').value;
  const r = await fetch('/api/duel/join', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: currentUser, subject })
  });
  const res = await r.json();
  const stateEl = document.getElementById('duel-state');
  if (res.status === 'WAITING') {
    stateEl.textContent = 'Đang tìm đối thủ...';
    const poll = setInterval(async () => {
      const st = await (await fetch(`/api/duel/status?username=${encodeURIComponent(currentUser)}&subject=${subject}`)).json();
      if (st.status === 'MATCHED') {
        clearInterval(poll);
        openDuel(st.duelId);
      }
    }, 1500);
  } else if (res.status === 'MATCHED') {
    openDuel(res.duelId);
  }
}

async function openDuel(duelId) {
  const d = await (await fetch('/api/duel/' + duelId)).json();
  activeDuel = d;
  document.getElementById('duel-state').textContent = d.status === 'FINISHED' ? `Kết thúc • Thắng: ${d.winner}` : 'Đang đấu 1v1';
  document.getElementById('duel-players').textContent = `${d.player1} vs ${d.player2}`;
  document.getElementById('duel-arena').style.display = 'grid';
  if (problemsCache.length === 0) await loadProblems();
  const p = problemsCache.find(x => x.id === d.problemId) || problemsCache[0];
  if (p) {
    document.getElementById('duel-prob-title').textContent = p.title;
    document.getElementById('duel-prob-desc').textContent = p.description;
    document.getElementById('duel-prob-in').textContent = p.sampleInput;
    document.getElementById('duel-prob-out').textContent = p.sampleOutput;
    applyStarter('duel', p);
  }
}

async function refreshDuel() {
  if (!activeDuel) return;
  const d = await (await fetch('/api/duel/' + activeDuel.id)).json();
  activeDuel = d;
  if (d.status === 'FINISHED') {
    document.getElementById('duel-state').textContent = `Kết thúc • Người thắng: ${d.winner}`;
    saveGuest();
  }
}

async function startQuiz() {
  const subject = document.getElementById('quiz-subject').value;
  const r = await fetch('/api/quiz/start', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: currentUser, subject })
  });
  quizState = await r.json();
  quizState.idx = 0;
  quizState.score = 0;
  document.getElementById('quiz-score').textContent = 'Điểm: 0';
  if (quizTimerInt) clearInterval(quizTimerInt);
  let sec = quizState.durationSeconds;
  quizTimerInt = setInterval(() => {
    sec--;
    const m = String(Math.floor(sec / 60)).padStart(2, '0');
    const s = String(sec % 60).padStart(2, '0');
    document.getElementById('quiz-timer').textContent = `${m}:${s}`;
    if (sec <= 0) {
      clearInterval(quizTimerInt);
      document.getElementById('quiz-box').innerHTML = `<h3>Hết giờ! Tổng điểm: ${quizState.score}</h3>`;
    }
  }, 1000);
  renderQuizQuestion();
}

function renderQuizQuestion() {
  const box = document.getElementById('quiz-box');
  if (!quizState || quizState.idx >= quizState.questions.length) {
    clearInterval(quizTimerInt);
    box.innerHTML = `<h3>Hoàn thành! Tổng điểm: ${quizState ? quizState.score : 0}</h3>`;
    return;
  }
  const q = quizState.questions[quizState.idx];
  box.innerHTML = `
    <div class="muted">Câu ${quizState.idx + 1} / ${quizState.questions.length} • [${esc(q.subject)}]</div>
    <h3 style="margin:0.5rem 0 1rem">${esc(q.question)}</h3>
    ${['A', 'B', 'C', 'D'].map(k => `<button class="quiz-opt" onclick="answerQuiz(${q.id}, '${k}')"><strong>${k}.</strong> ${esc(q.options[k])}</button>`).join('')}
  `;
}

async function answerQuiz(questionId, option) {
  const r = await fetch(`/api/quiz/${quizState.matchId}/answer`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ questionId, option })
  });
  const res = await r.json();
  quizState.score = res.score;
  document.getElementById('quiz-score').textContent = 'Điểm: ' + res.score;
  quizState.idx++;
  renderQuizQuestion();
}

async function loadLeaderboard() {
  const mode = document.getElementById('lb-mode').value;
  document.getElementById('lb-subject').style.display = mode === 'subject' ? 'inline-block' : 'none';
  document.getElementById('lb-class').style.display = mode === 'class' ? 'inline-block' : 'none';

  let url = '/api/rating/leaderboard';
  if (mode === 'global') url = '/api/leaderboard';
  if (mode === 'subject') url = '/api/leaderboard?subject=' + encodeURIComponent(document.getElementById('lb-subject').value);
  if (mode === 'class') url = '/api/leaderboard?classTag=' + encodeURIComponent(document.getElementById('lb-class').value || currentClass);

  const rows = await (await fetch(url)).json();
  document.getElementById('lb-body').innerHTML = rows.length === 0
    ? '<tr><td colspan="5" class="muted">Chưa có dữ liệu xếp hạng.</td></tr>'
    : rows.map(x => `
      <tr>
        <td>#${x.rank}</td>
        <td><strong>${esc(x.user)}</strong></td>
        <td>${esc(x.classTag || 'PTIT')}</td>
        <td><span class="badge tier-${esc((x.rankTier || 'Đồng').split(' ')[0])}">${esc(x.rankTier || 'Đồng')}</span></td>
        <td>${x.rating ?? x.score}</td>
      </tr>
    `).join('');
}

const evt = new EventSource('/api/events/stream');
evt.addEventListener('duel', e => {
  const d = JSON.parse(e.data);
  if (activeDuel && activeDuel.id === d.duelId && d.status === 'FINISHED') {
    refreshDuel();
  }
});

saveGuest();
loadProblems();
