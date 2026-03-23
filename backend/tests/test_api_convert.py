"""Integration tests for the /api/v1/convert endpoint."""

import io
import zipfile


def test_health_no_auth(client):
    resp = client.get("/health")
    assert resp.status_code == 200
    assert resp.json()["status"] == "ok"


def test_convert_missing_api_key(client, single_page_tiff):
    resp = client.post(
        "/api/v1/convert",
        files={"file": ("test.tiff", single_page_tiff, "image/tiff")},
        data={"format": "jpeg"},
    )
    assert resp.status_code == 422  # Header missing → FastAPI validation error


def test_convert_wrong_api_key(client, single_page_tiff):
    resp = client.post(
        "/api/v1/convert",
        headers={"X-API-Key": "wrong"},
        files={"file": ("test.tiff", single_page_tiff, "image/tiff")},
        data={"format": "jpeg"},
    )
    assert resp.status_code == 403


def test_convert_single_page_jpeg(client, api_headers, single_page_tiff):
    resp = client.post(
        "/api/v1/convert",
        headers=api_headers,
        files={"file": ("photo.tiff", single_page_tiff, "image/tiff")},
        data={"format": "jpeg", "quality": "85"},
    )
    assert resp.status_code == 200
    assert resp.headers["content-type"] == "application/zip"
    assert resp.headers["x-page-count"] == "1"

    # Verify ZIP contains the expected file
    with zipfile.ZipFile(io.BytesIO(resp.content)) as zf:
        names = zf.namelist()
    assert names == ["photo.jpg"]


def test_convert_single_page_webp(client, api_headers, single_page_tiff):
    resp = client.post(
        "/api/v1/convert",
        headers=api_headers,
        files={"file": ("scan.tiff", single_page_tiff, "image/tiff")},
        data={"format": "webp"},
    )
    assert resp.status_code == 200
    assert resp.headers["x-page-count"] == "1"

    with zipfile.ZipFile(io.BytesIO(resp.content)) as zf:
        names = zf.namelist()
    assert names == ["scan.webp"]


def test_convert_multi_page(client, api_headers, multi_page_tiff):
    resp = client.post(
        "/api/v1/convert",
        headers=api_headers,
        files={"file": ("doc.tiff", multi_page_tiff, "image/tiff")},
        data={"format": "jpeg"},
    )
    assert resp.status_code == 200
    assert resp.headers["x-page-count"] == "3"

    with zipfile.ZipFile(io.BytesIO(resp.content)) as zf:
        names = sorted(zf.namelist())
    assert names == ["doc_page001.jpg", "doc_page002.jpg", "doc_page003.jpg"]


def test_convert_invalid_format(client, api_headers):
    resp = client.post(
        "/api/v1/convert",
        headers=api_headers,
        files={"file": ("image.png", b"fakepng", "image/png")},
        data={"format": "jpeg"},
    )
    assert resp.status_code == 422
