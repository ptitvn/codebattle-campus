# PTIT Arena — Real-time Coding & Quiz Battle Platform

Nền tảng đấu trường giải thuật & trắc nghiệm kiến thức CNTT thời gian thực dành cho sinh viên (Java 21, Spring Boot 3.3, MySQL, Redis, Apache Kafka, Docker Sandbox, Nginx, Prometheus, Grafana, Alertmanager, GitHub Actions, k6).

## Kiến trúc hệ thống

```
[Browser / k6]
      │
      ▼
[Nginx Reverse Proxy + Rate Limiting + SSE]
      ├──► [Frontend: React 18 + Vite]
      └──► [Backend API: Spring Boot (Java 21) x2 Replicas]
                 ├──► [MySQL 8.4 + Flyway]
                 ├──► [Redis 7 (Leaderboard Sorted Set, Matchmaking)]
                 └──► [Apache Kafka (KRaft) - Submission Queue]
                            │
                            ▼
                 [Judge Worker Service]
                            │ (--network none, 128MB RAM, 0.5 CPU, read-only)
                            ▼
                 [Docker Sandbox (Python 3.11 / Java 21)]
```

## Tính năng đã hoàn thiện
- **Guest Mode & Phân lớp**: Đăng nhập nhanh không cần mật khẩu, gắn tag lớp (VD: `D24-CNTT5`), tự động phân hạng Elo (`Đồng`, `Bạc`, `Vàng`, `Thách Đấu`).
- **Luyện tập Solo & Multi-Testcase**: Hỗ trợ Python 3.11 và Java 21, chấm nhiều test case trong Docker Sandbox cô lập.
- **Đấu 1v1 thời gian thực**: Ghép cặp atomic bằng Redis (`rightPop`), tính điểm Elo (`K=32`), cập nhật kết quả qua Server-Sent Events (SSE).
- **Đấu nhanh 3 phút (Quiz Battle)**: Bộ đề trắc nghiệm 15 câu theo các môn cơ sở ngành (CTDL & GT, Mạng máy tính, CSDL, Lập trình mạng).
- **Bảng xếp hạng đa chiều**: Elo 1v1, Điểm tổng, Theo môn học, Theo lớp.
- **DevOps & Observability**:
  - Multi-stage `Dockerfile` chạy non-root user.
  - `docker-compose.yml` tích hợp Kafka (KRaft), Prometheus, cAdvisor, Alertmanager (Telegram) và Grafana (tự động provision datasource + dashboard).
  - CI/CD `.github/workflows/ci.yml`: Test (`mvn verify`) -> Build & Trivy scan -> Push GHCR -> Deploy SSH + Telegram notify.
  - Stress test `k6/load-test.js` giả lập 350+ sinh viên truy cập đồng thời.

## Chạy thử nhanh (Local / VPS)

```bash
cp .env.example .env   # đổi mật khẩu MySQL & Grafana
docker pull python:3.11-alpine
docker pull eclipse-temurin:21-jdk-alpine
docker compose up --build -d
# Mở http://localhost
```

> **Lưu ý dev nhẹ không cần Kafka**: Đặt `QUEUE_MODE=redis` trong `.env` để dùng Redis List queue thay cho Kafka.

## Giám sát (Prometheus + Grafana + Telegram)
- Grafana chạy ở `127.0.0.1:3000` (trên VPS dùng `ssh -L 3000:localhost:3000 user@vps`), đã cấu hình sẵn datasource `Prometheus` và dashboard `PTIT Arena - System & Sandbox Observability`.
- Để bật cảnh báo Telegram, cập nhật `bot_token` và `chat_id` trong `monitoring/alertmanager.yml`.

## Stress Test với k6

```bash
k6 run k6/load-test.js
```

## Bảo mật
- Worker mount `/var/run/docker.sock` có quyền tương đương root trên host. Khi triển khai Production quy mô lớn, nên chạy `worker` trên VM/node tách biệt với database.
