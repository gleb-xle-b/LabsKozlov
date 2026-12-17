"""REST API микросервиса учёта маршрутов общественного транспорта.

Лабораторная работа: проектирование REST API, документирование OpenAPI
и контейнеризация. Хранение данных — в памяти (In-Memory).
"""
from enum import Enum
from typing import Dict, List

from fastapi import FastAPI, HTTPException, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field, field_validator


class TransportType(str, Enum):
    """Допустимые виды транспорта для маршрута."""

    BUS = "bus"
    TROLLEYBUS = "trolleybus"
    TRAM = "tram"
    TRAIN = "train"


class RouteBase(BaseModel):
    """Общие поля маршрута (DTO)."""

    name: str = Field(..., min_length=1, max_length=120, description="Название маршрута")
    transport_type: TransportType = Field(..., description="Вид транспорта")
    duration_minutes: int = Field(..., gt=0, le=1440, description="Длительность рейса, мин")

    @field_validator("name")
    @classmethod
    def name_must_not_be_blank(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("Название маршрута не должно быть пустым")
        return cleaned


class RouteCreate(RouteBase):
    """DTO для создания нового маршрута."""


class Route(RouteBase):
    """DTO маршрута с идентификатором."""

    id: int = Field(..., ge=1, description="Уникальный идентификатор маршрута")


class ErrorResponse(BaseModel):
    """Стандартный ответ об ошибке."""

    detail: str


class DeleteResponse(BaseModel):
    """Ответ на удаление маршрута."""

    message: str
    id: int


app = FastAPI(
    title="Transport Routes API",
    description="Микросервис управления маршрутами общественного транспорта",
    version="1.0.0",
)

# In-Memory хранилище
routes_db: List[Route] = [
    Route(
        id=1,
        name="Гомель (Вокзал) — Минск (Центральный)",
        transport_type=TransportType.TRAIN,
        duration_minutes=180,
    ),
    Route(
        id=2,
        name="Минск (Центральный) — Брест (Вокзал)",
        transport_type=TransportType.TRAIN,
        duration_minutes=240,
    ),
]
next_route_id = 3


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(
    request: Request, exc: RequestValidationError
) -> JSONResponse:
    """Преобразует ошибки валидации в HTTP 400 с понятным описанием."""
    errors = exc.errors()
    first_error = errors[0] if errors else {}
    location = ".".join(str(part) for part in first_error.get("loc", []) if part != "body")
    message = first_error.get("msg", "Некорректные данные запроса")
    detail = f"Ошибка валидации ({location}): {message}" if location else message
    return JSONResponse(status_code=status.HTTP_400_BAD_REQUEST, content={"detail": detail})


@app.get(
    "/api/v1/routes/",
    response_model=List[Route],
    status_code=status.HTTP_200_OK,
    summary="Получить список всех маршрутов",
)
def get_routes() -> List[Route]:
    """Возвращает список всех маршрутов из хранилища."""
    return routes_db


@app.get(
    "/api/v1/routes/{route_id}",
    response_model=Route,
    status_code=status.HTTP_200_OK,
    responses={status.HTTP_404_NOT_FOUND: {"model": ErrorResponse, "description": "Маршрут не найден"}},
    summary="Получить маршрут по идентификатору",
)
def get_route(route_id: int) -> Route:
    """Возвращает детальную информацию о маршруте по его id."""
    for route in routes_db:
        if route.id == route_id:
            return route
    raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Маршрут не найден")


@app.post(
    "/api/v1/routes/",
    response_model=Route,
    status_code=status.HTTP_201_CREATED,
    responses={
        status.HTTP_400_BAD_REQUEST: {"model": ErrorResponse, "description": "Некорректные данные запроса"},
    },
    summary="Создать новый маршрут",
)
def create_route(route_data: RouteCreate) -> Route:
    """Создаёт новый маршрут и присваивает ему следующий идентификатор."""
    global next_route_id
    new_route = Route(
        id=next_route_id,
        name=route_data.name,
        transport_type=route_data.transport_type,
        duration_minutes=route_data.duration_minutes,
    )
    next_route_id += 1
    routes_db.append(new_route)
    return new_route


@app.delete(
    "/api/v1/routes/{route_id}",
    response_model=DeleteResponse,
    status_code=status.HTTP_200_OK,
    responses={status.HTTP_404_NOT_FOUND: {"model": ErrorResponse, "description": "Маршрут не найден"}},
    summary="Удалить маршрут по идентификатору",
)
def delete_route(route_id: int) -> DeleteResponse:
    """Удаляет маршрут по id или возвращает 404, если маршрут отсутствует."""
    for index, route in enumerate(routes_db):
        if route.id == route_id:
            routes_db.pop(index)
            return DeleteResponse(message="Маршрут успешно удалён", id=route_id)
    raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Маршрут не найден")


@app.get("/health", response_model=Dict[str, str], status_code=status.HTTP_200_OK, include_in_schema=False)
def health_check() -> Dict[str, str]:
    """Служебная проверка доступности сервиса."""
    return {"status": "ok"}
