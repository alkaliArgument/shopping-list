# Развёртывание

Требуется Docker Desktop.

1. Скачать проект и перейти в его папку
2. `copy .env.example .env` (Mac/Linux: `cp .env.example .env`) и задать пароль в `.env`
3. `docker compose up --build`
4. Открыть http://localhost:8000/docs

Остановка: `docker compose down`. Полный сброс БД: `docker compose down -v`.
