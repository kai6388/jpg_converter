"""Unit tests for the conversion service."""

import io
import zipfile

import pytest
from PIL import Image

from app.services.conversion import convert_tiff


def test_single_page_jpeg(single_page_tiff):
    results = convert_tiff(single_page_tiff, "test.tiff", format="jpeg")
    assert len(results) == 1
    assert results[0].filename == "test.jpg"
    img = Image.open(io.BytesIO(results[0].data))
    assert img.format == "JPEG"


def test_single_page_webp(single_page_tiff):
    results = convert_tiff(single_page_tiff, "scan.tiff", format="webp")
    assert len(results) == 1
    assert results[0].filename == "scan.webp"
    img = Image.open(io.BytesIO(results[0].data))
    assert img.format == "WEBP"


def test_multi_page_produces_multiple_files(multi_page_tiff):
    results = convert_tiff(multi_page_tiff, "multi.tiff", format="jpeg")
    assert len(results) == 3
    assert results[0].filename == "multi_page001.jpg"
    assert results[1].filename == "multi_page002.jpg"
    assert results[2].filename == "multi_page003.jpg"


def test_rgba_composited_to_white(rgba_tiff):
    results = convert_tiff(rgba_tiff, "rgba.tiff", format="jpeg")
    assert len(results) == 1
    img = Image.open(io.BytesIO(results[0].data))
    assert img.mode == "RGB"


def test_cmyk_converted(cmyk_tiff):
    results = convert_tiff(cmyk_tiff, "cmyk.tiff", format="jpeg")
    assert len(results) == 1
    img = Image.open(io.BytesIO(results[0].data))
    assert img.mode == "RGB"


def test_quality_affects_output_size(single_page_tiff):
    low = convert_tiff(single_page_tiff, "t.tiff", format="jpeg", quality=20)
    high = convert_tiff(single_page_tiff, "t.tiff", format="jpeg", quality=95)
    assert len(low[0].data) < len(high[0].data)
