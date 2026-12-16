from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.database import get_db
from app.deps import get_current_user
from app.models import Category, Item, ShoppingList, User
from app.schemas import (
    CategoryOut,
    ItemBought,
    ItemCreate,
    ItemOut,
    ListSummary,
)
from app.services import calculate_total, group_by_category

router = APIRouter(tags=["items"])


@router.get("/categories", response_model=list[CategoryOut])
def get_categories(
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    return db.scalars(select(Category).order_by(Category.name)).all()


@router.post("/lists/{list_id}/items", response_model=ItemOut, status_code=201)
def add_item(
    list_id: int,
    data: ItemCreate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    sl = db.get(ShoppingList, list_id)
    if sl is None or sl.owner_id != user.id:
        raise HTTPException(status_code=404, detail="Список не найден")
    item = Item(**data.model_dump(), list_id=list_id)
    db.add(item)
    db.commit()
    db.refresh(item)
    return item


@router.get("/lists/{list_id}/items", response_model=list[ItemOut])
def get_items(
    list_id: int,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    sl = db.get(ShoppingList, list_id)
    if sl is None or sl.owner_id != user.id:
        raise HTTPException(status_code=404, detail="Список не найден")
    return db.scalars(select(Item).where(Item.list_id == list_id).order_by(Item.id)).all()
