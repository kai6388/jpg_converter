"""
TIFF to WebP/JPEG conversion service.
Ported and extended from desktop/main.py _convert_single_image logic.
"""

import io
from pathlib import Path
from typing import Literal, NamedTuple

from PIL import Image, ImageSequence


class ConvertedFile(NamedTuple):
    data: bytes
    filename: str


OutputFormat = Literal["webp", "jpeg"]


def _prepare_rgb(img: Image.Image) -> Image.Image:
    """Convert any image mode to RGB with white background compositing."""
    if img.mode in ("RGBA", "LA", "P"):
        rgb = Image.new("RGB", img.size, (255, 255, 255))
        if img.mode == "RGBA":
            rgb.paste(img, mask=img.split()[3])
        elif img.mode == "LA":
            rgb.paste(img.convert("L"), mask=img.split()[1])
        elif img.mode == "P":
            if "transparency" in img.info:
                img = img.convert("RGBA")
                rgb.paste(img, mask=img.split()[3])
            else:
                rgb.paste(img.convert("RGB"))
        return rgb
    else:
        return img.convert("RGB")


def convert_tiff(
    file_bytes: bytes,
    original_filename: str,
    format: OutputFormat = "jpeg",
    quality: int = 85,
    lossless: bool = False,
) -> list[ConvertedFile]:
    """
    Convert a TIFF file (single or multi-page) to WebP or JPEG.

    Returns a list of ConvertedFile — one entry per page.
    Single-page TIFFs return a list with one element.
    """
    stem = Path(original_filename).stem
    ext = "webp" if format == "webp" else "jpg"

    results: list[ConvertedFile] = []

    with Image.open(io.BytesIO(file_bytes)) as img:
        pages = list(ImageSequence.Iterator(img))

        for page_index, frame in enumerate(pages):
            # Copy frame so we don't mutate the iterator's internal state
            frame = frame.copy()
            rgb = _prepare_rgb(frame)

            buf = io.BytesIO()
            if format == "webp":
                rgb.save(buf, "WEBP", quality=quality, lossless=lossless)
            else:
                rgb.save(buf, "JPEG", quality=quality, optimize=True)

            buf.seek(0)

            if len(pages) == 1:
                filename = f"{stem}.{ext}"
            else:
                filename = f"{stem}_page{page_index + 1:03d}.{ext}"

            results.append(ConvertedFile(data=buf.read(), filename=filename))

    return results
