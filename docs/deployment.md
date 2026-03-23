# OCI A1 배포 가이드

## 인스턴스 설정

- **Shape:** `VM.Standard.A1.Flex` (2 OCPU / 8 GB RAM 권장)
- **OS:** Ubuntu 22.04 LTS (ARM64)
- **Storage:** 50 GB boot volume

## 초기 설정

```bash
# Python 3.11 설치
sudo apt update && sudo apt install -y python3.11 python3.11-venv python3-pip nginx certbot python3-certbot-nginx

# 앱 디렉토리 생성
sudo mkdir -p /opt/tiff-converter
sudo useradd -r -d /opt/tiff-converter tiffapp

# 코드 배포
sudo git clone https://github.com/kai6388/jpg_converter.git /opt/tiff-converter
cd /opt/tiff-converter/backend

# 가상환경 설정
sudo python3.11 -m venv /opt/tiff-converter/venv
sudo /opt/tiff-converter/venv/bin/pip install -r requirements.txt

# 환경변수 설정
sudo cp .env.example .env
sudo nano .env  # API_KEY를 안전한 값으로 변경
sudo chown tiffapp:tiffapp .env && sudo chmod 600 .env
```

## systemd 서비스

`/etc/systemd/system/tiff-converter.service`:

```ini
[Unit]
Description=TIFF Converter API
After=network.target

[Service]
User=tiffapp
WorkingDirectory=/opt/tiff-converter/backend
EnvironmentFile=/opt/tiff-converter/backend/.env
ExecStart=/opt/tiff-converter/venv/bin/gunicorn app.main:app \
    --worker-class uvicorn.workers.UvicornWorker \
    --workers 4 \
    --bind 127.0.0.1:8000 \
    --timeout 300 \
    --max-requests 1000 \
    --max-requests-jitter 100
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now tiff-converter
```

## nginx 설정

`/etc/nginx/sites-available/tiff-converter`:

```nginx
server {
    listen 443 ssl;
    server_name your-domain.com;

    client_max_body_size 110m;
    proxy_read_timeout 310s;

    location / {
        proxy_pass http://127.0.0.1:8000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

```bash
sudo ln -s /etc/nginx/sites-available/tiff-converter /etc/nginx/sites-enabled/
sudo certbot --nginx -d your-domain.com
sudo systemctl reload nginx
```

## OCI Security List

인바운드 규칙:
- TCP 443 (HTTPS) — 전체 허용
- TCP 22 (SSH) — 신뢰할 수 있는 IP로 제한

TCP 8000은 외부에서 차단 (nginx를 통해서만 접근).

## OS 방화벽 (ufw)

```bash
sudo ufw allow 443/tcp
sudo ufw allow 22/tcp
sudo ufw enable
```

## Temp 파일 정리 (cron)

```bash
# /etc/cron.d/tiff-cleanup
*/30 * * * * root find /tmp/tiff_converter -type f -mmin +120 -delete
```

## 모니터링

```bash
# 실시간 로그
journalctl -u tiff-converter -f

# 리소스 사용량
htop

# API 상태 확인
curl https://your-domain.com/health
```

## 메모리 계획

| 상황 | 예상 메모리 사용량 |
|------|-----------------|
| 100MB TIFF 1개 변환 | ~800MB |
| 4 워커 동시 변환 | ~3-4GB |
| **권장 최소 RAM** | **8GB** |

4GB RAM 환경이라면 `WORKERS=2`로 설정.
