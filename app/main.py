from fastapi import FastAPI

app = FastAPI(title="Список покупок")


@app.get("/health")
def health_check():
    return {"status": "ok"}
