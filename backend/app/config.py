from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    api_key: str = "change_me_in_production"
    max_single_upload_mb: int = 100
    temp_dir: str = "/tmp/tiff_converter"
    session_ttl_hours: int = 1
    workers: int = 4

    @property
    def max_single_upload_bytes(self) -> int:
        return self.max_single_upload_mb * 1024 * 1024

    model_config = {"env_file": ".env", "env_file_encoding": "utf-8"}


settings = Settings()
