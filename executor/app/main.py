import uvicorn
from app.config import settings
from fastapi import FastAPI

app = FastAPI(
    title=settings.PROJECT_NAME
)

if __name__ == "__main__":
    uvicorn.run("app.main:app", host="0.0.0.0", port=8080, reload=True)
