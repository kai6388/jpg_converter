"""
ZIP packaging utility for converted image files.
Used as the transport mechanism; Android client auto-extracts.
"""

import io
import zipfile

from app.services.conversion import ConvertedFile


def build_zip(files: list[ConvertedFile]) -> bytes:
    """Package a list of converted files into a ZIP archive in memory."""
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, mode="w", compression=zipfile.ZIP_DEFLATED) as zf:
        for converted in files:
            zf.writestr(converted.filename, converted.data)
    buf.seek(0)
    return buf.read()
