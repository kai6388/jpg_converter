import time
from typing import Annotated, Literal

from fastapi import APIRouter, Depends, File, Form, HTTPException, UploadFile, status
from fastapi.responses import Response

from app.config import settings
from app.dependencies import verify_api_key
from app.services.conversion import convert_tiff
from app.services.zip_builder import build_zip

router = APIRouter(prefix="/api/v1", dependencies=[Depends(verify_api_key)])


@router.post("/convert")
async def convert(
    file: Annotated[UploadFile, File(description="TIFF file to convert")],
    format: Annotated[Literal["webp", "jpeg"], Form()] = "jpeg",
    quality: Annotated[int, Form(ge=1, le=100)] = 85,
    lossless: Annotated[bool, Form()] = False,
):
    # Validate content type loosely — TIFF MIME types vary by OS
    filename = file.filename or "upload.tiff"
    lower_name = filename.lower()
    if not (lower_name.endswith(".tiff") or lower_name.endswith(".tif")):
        # Still allow if content type hints TIFF
        ct = (file.content_type or "").lower()
        if "tiff" not in ct and "tif" not in ct:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail={
                    "detail": "Unsupported file format. Only TIFF files are accepted.",
                    "code": "INVALID_FORMAT",
                },
            )

    file_bytes = await file.read()

    if len(file_bytes) > settings.max_single_upload_bytes:
        raise HTTPException(
            status_code=status.HTTP_413_REQUEST_ENTITY_TOO_LARGE,
            detail={
                "detail": f"File exceeds maximum size of {settings.max_single_upload_mb}MB.",
                "code": "FILE_TOO_LARGE",
                "max_size_bytes": settings.max_single_upload_bytes,
            },
        )

    start = time.monotonic()
    try:
        converted_files = convert_tiff(
            file_bytes=file_bytes,
            original_filename=filename,
            format=format,
            quality=quality,
            lossless=lossless,
        )
    except Exception as exc:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail={"detail": str(exc), "code": "CONVERSION_FAILED"},
        ) from exc

    elapsed_ms = int((time.monotonic() - start) * 1000)
    zip_bytes = build_zip(converted_files)
    stem = filename.rsplit(".", 1)[0]

    return Response(
        content=zip_bytes,
        media_type="application/zip",
        headers={
            "Content-Disposition": f'attachment; filename="converted_{stem}.zip"',
            "X-Page-Count": str(len(converted_files)),
            "X-Conversion-Time-Ms": str(elapsed_ms),
        },
    )
