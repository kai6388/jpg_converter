"""
Pytest fixtures and test TIFF file generation.
"""

import io
import os

import pytest
from fastapi.testclient import TestClient
from PIL import Image

# Set API key before importing the app
os.environ.setdefault("API_KEY", "test_key")

from app.main import app  # noqa: E402


@pytest.fixture
def client():
    with TestClient(app) as c:
        yield c


@pytest.fixture
def api_headers():
    return {"X-API-Key": "test_key"}


def _make_tiff_bytes(
    size=(100, 100),
    mode="RGB",
    pages=1,
    color=(200, 100, 50),
) -> bytes:
    buf = io.BytesIO()
    frames = []
    for _ in range(pages):
        img = Image.new(mode, size, color)
        frames.append(img)

    if pages == 1:
        frames[0].save(buf, format="TIFF")
    else:
        frames[0].save(
            buf,
            format="TIFF",
            save_all=True,
            append_images=frames[1:],
        )
    buf.seek(0)
    return buf.read()


@pytest.fixture
def single_page_tiff() -> bytes:
    return _make_tiff_bytes()


@pytest.fixture
def multi_page_tiff() -> bytes:
    return _make_tiff_bytes(pages=3)


@pytest.fixture
def rgba_tiff() -> bytes:
    return _make_tiff_bytes(mode="RGBA", color=(200, 100, 50, 128))


@pytest.fixture
def cmyk_tiff() -> bytes:
    return _make_tiff_bytes(mode="CMYK", color=(50, 100, 150, 0))
