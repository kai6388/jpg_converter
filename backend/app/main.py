import os
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.config import settings
from app.routers import convert, health


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Ensure temp directory exists on startup
    os.makedirs(settings.temp_dir, exist_ok=True)
    yield


app = FastAPI(
    title="TIFF Converter API",
    version="1.0.0",
    lifespan=lifespan,
)

app.include_router(health.router)
app.include_router(convert.router)
