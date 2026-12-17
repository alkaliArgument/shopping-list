from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.routers import auth, items, lists
from app.seed import seed_categories

@asynccontextmanager
async def lifespan(app: FastAPI):
    seed_categories()
    yield

app = FastAPI(title="Список покупок", lifespan=lifespan)
app.include_router(auth.router)
app.include_router(lists.router)
app.include_router(items.router)

@app.get("/health")
def health_check():
    return {"status": "ok"}
