# Lab 6 — REST API микросервиса маршрутов

Микросервис на FastAPI для управления маршрутами общественного транспорта.

## Запуск локально

```bash
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --reload
```

Swagger UI: http://127.0.0.1:8000/docs

## Запуск через Docker

```bash
docker compose up -d
```

Остановка:

```bash
docker compose down
```

## Эндпоинты

| Метод | Путь | Описание | Коды ответов |
|---|---|---|---|
| GET | `/api/v1/routes/` | Список маршрутов | 200 |
| GET | `/api/v1/routes/{route_id}` | Маршрут по id | 200, 404 |
| POST | `/api/v1/routes/` | Создать маршрут | 201, 400 |
| DELETE | `/api/v1/routes/{route_id}` | Удалить маршрут | 200, 404 |

## CI

GitHub Actions (`.github/workflows/ci.yml`): установка зависимостей, проверка `flake8`, сборка Docker-образа.
