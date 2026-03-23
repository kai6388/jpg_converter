# API 레퍼런스

## Base URL

```
https://<server-domain>/
```

## 인증

`/health`를 제외한 모든 엔드포인트에 헤더 필요:

```
X-API-Key: <your-api-key>
```

인증 실패 시 `403 Forbidden` 반환.

---

## GET /health

서버 상태 확인. 인증 불필요.

**Response 200:**
```json
{
  "status": "ok",
  "version": "1.0.0"
}
```

---

## POST /api/v1/convert

TIFF 파일을 WebP 또는 JPEG로 변환.

**Request** (`multipart/form-data`):

| 필드 | 타입 | 필수 | 기본값 | 설명 |
|------|------|------|--------|------|
| `file` | binary | O | - | 변환할 TIFF 파일 |
| `format` | string | - | `jpeg` | `webp` 또는 `jpeg` |
| `quality` | integer (1-100) | - | `85` | 출력 품질 |
| `lossless` | boolean | - | `false` | WebP lossless 모드 |

**Response 200** (`application/zip`):

ZIP 아카이브. 클라이언트에서 자동 압축 해제하여 `Downloads/TiffConverter/`에 저장.

응답 헤더:
```
Content-Disposition: attachment; filename="converted_<stem>.zip"
X-Page-Count: <변환된 페이지 수>
X-Conversion-Time-Ms: <서버 처리 시간(ms)>
```

ZIP 내 파일명:
- 단일 페이지: `<stem>.jpg` 또는 `<stem>.webp`
- 멀티페이지: `<stem>_page001.jpg`, `<stem>_page002.jpg`, ...

**Response 413** (파일 너무 큼):
```json
{
  "detail": "File exceeds maximum size of 100MB.",
  "code": "FILE_TOO_LARGE",
  "max_size_bytes": 104857600
}
```

**Response 422** (지원하지 않는 파일):
```json
{
  "detail": "Unsupported file format. Only TIFF files are accepted.",
  "code": "INVALID_FORMAT"
}
```

**Response 500** (변환 오류):
```json
{
  "detail": "<오류 메시지>",
  "code": "CONVERSION_FAILED"
}
```

---

## 에러 코드

| 코드 | 의미 |
|------|------|
| `INVALID_FORMAT` | TIFF가 아닌 파일 |
| `FILE_TOO_LARGE` | 단일 요청 크기 초과 |
| `CONVERSION_FAILED` | Pillow 변환 중 오류 |
| `INVALID_API_KEY` | 인증 실패 |
