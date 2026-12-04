# PTIT Arena (MVP)
Nộp code Python → Redis queue → Worker chấm trong Docker sandbox (no network, 128MB, 0.5 CPU) → Redis Sorted Set làm leaderboard.

## Chạy thử
    cp .env.example .env   # đổi mật khẩu
    docker pull python:3.11-alpine
    docker compose up --build
    # mở http://localhost

## API
POST /api/submissions {problemId, username, code} → 202 PENDING
GET /api/submissions/{id} · GET /api/problems · GET /api/leaderboard

## Đấu 1v1 (thử bằng curl)
    curl -XPOST localhost/api/duel/join -H 'Content-Type: application/json' -d '{"username":"an"}'   # WAITING
    curl -XPOST localhost/api/duel/join -H 'Content-Type: application/json' -d '{"username":"binh"}' # MATCHED, duelId
    curl localhost/api/duel/1          # lấy problemId; nộp bài kèm "matchId":1 ở /api/submissions
    curl localhost/api/rating/leaderboard
Người AC đầu tiên thắng, Elo (K=32) cập nhật 1 lần duy nhất. Người chờ gọi lại `GET /api/duel/status?username=an`.

## Giám sát
Grafana: `ssh -L 3000:localhost:3000 user@vps` rồi mở localhost:3000, thêm datasource Prometheus `http://prometheus:9090`.

## Chưa làm (theo thứ tự ưu tiên)
1. Auth + Guest mode có token  2. UI cho 1v1 / WebSocket thay polling  3. Nhiều test case/ngôn ngữ
4. Flyway thay ddl-auto  5. Dashboard Grafana + alert Telegram  6. Deploy job (SSH)  7. k6 test  8. Kafka (nếu thật sự cần)

## Bảo mật
Worker mount docker.sock = quyền root tương đương trên host. Prod: chạy worker trên VM riêng, không chứa dữ liệu khác.
