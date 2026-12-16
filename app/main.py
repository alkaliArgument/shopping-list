from fastapi import FastAPI
from app.routers import auth, lists

app = FastAPI(title="Список покупок")
app.include_router(auth.router)
app.include_router(lists.router)

@app.get("/health")
def health_check():
    return {"status": "ok"}
