import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '20s', target: 100 },  // Ramp up to 100 students
    { duration: '40s', target: 350 },  // Spike to 350 concurrent students
    { duration: '20s', target: 0 },    // Ramp down
  ],
  thresholds: {
    http_req_failed: ['rate<0.02'],
    http_req_duration: ['p(95)<800'],
  },
};

const BASE = __ENV.BASE_URL || 'http://localhost';

export default function () {
  const user = `sv_${__VU}_${__ITER}`;

  // 1. Guest login
  const guestRes = http.post(
    `${BASE}/api/auth/guest`,
    JSON.stringify({ username: user, classTag: 'D24-CNTT5' }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  check(guestRes, { 'guest ok': (r) => r.status === 200 });

  // 2. Fetch problems
  const probRes = http.get(`${BASE}/api/problems`);
  check(probRes, { 'problems ok': (r) => r.status === 200 });

  // 3. Submit Python code (async -> 202 Accepted)
  const subRes = http.post(
    `${BASE}/api/submissions`,
    JSON.stringify({
      problemId: 1,
      username: user,
      language: 'PYTHON',
      code: 'a,b=map(int,input().split())\nprint(a+b)',
    }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  check(subRes, { 'submit 202': (r) => r.status === 202 });

  // 4. Check leaderboard
  const lbRes = http.get(`${BASE}/api/leaderboard`);
  check(lbRes, { 'leaderboard ok': (r) => r.status === 200 });

  sleep(1);
}
