# CalliSmart

CalliSmart is a calligraphy evaluation web app. The project is organized as one repository with three runtime modules:

```text
CalliSmart/
  backend/    Spring Boot API, database, auth, OSS upload
  frontend/   Vue 3 + Vite web app
  algorithm/  Python OCR and image evaluation CLI
```

## Requirements

- Java 17
- Node.js 18+
- Python 3.10+
- MySQL database named `callismart`
- Aliyun OSS bucket
- Baidu handwriting OCR credentials

## Environment Variables

Backend:

```powershell
$env:CALLISMART_DB_URL="jdbc:mysql://localhost:3306/callismart"
$env:CALLISMART_DB_USERNAME="root"
$env:CALLISMART_DB_PASSWORD="your-db-password"
$env:ALIYUN_OSS_ENDPOINT="https://oss-cn-beijing.aliyuncs.com"
$env:ALIYUN_OSS_ACCESS_KEY_ID="your-access-key-id"
$env:ALIYUN_OSS_ACCESS_KEY_SECRET="your-access-key-secret"
$env:ALIYUN_OSS_BUCKET_NAME="your-bucket"
$env:CALLISMART_PYTHON="python"
$env:CALLISMART_ALGORITHM_SCRIPT="../algorithm/evaluate_cli.py"
$env:CALLISMART_ALGORITHM_WORK_DIR="../algorithm/.work"
```

Python algorithm:

```powershell
$env:BAIDU_OCR_API_KEY="your-baidu-api-key"
$env:BAIDU_OCR_SECRET_KEY="your-baidu-secret-key"
```

Frontend:

```powershell
$env:VITE_API_BASE_URL="/api"
$env:VITE_DEV_API_TARGET="http://localhost:8080"
```

## Setup

Install Python dependencies:

```powershell
cd algorithm
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

Run the backend from the `backend` directory so the default `../algorithm/evaluate_cli.py` path resolves correctly:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Run the frontend:

```powershell
cd frontend
npm install
npm run dev
```

## Algorithm CLI

The backend calls the algorithm directly:

```powershell
python evaluate_cli.py --image .\sample.jpg --font 1 --output-dir .\.work\manual-test
```

The CLI writes only JSON to stdout:

```json
{"word":"字","score":0.82,"resultImage":"F:/Project/CalliSmart/algorithm/.work/manual-test/adjust.jpg"}
```

Logs and diagnostic output go to stderr.

## Tests and Build

Backend:

```powershell
cd backend
.\mvnw.cmd test
```

Frontend:

```powershell
cd frontend
npm run build
```
