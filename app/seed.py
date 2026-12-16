from sqlalchemy import func, select

from app.database import SessionLocal
from app.models import Category

DEFAULT_CATEGORIES = [
    "Овощи и фрукты",
    "Молочные продукты",
    "Мясо и рыба",
    "Хлеб и выпечка",
    "Напитки",
    "Бытовая химия",
    "Прочее",
]


def seed_categories() -> None:
    """Заполняет справочник категорий, если он пуст."""
    with SessionLocal() as db:
        if db.scalar(select(func.count(Category.id))) == 0:
            db.add_all(Category(name=name) for name in DEFAULT_CATEGORIES)
            db.commit()
