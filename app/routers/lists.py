from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.database import get_db
from app.deps import get_current_user
from app.models import ShoppingList, User
from app.schemas import ListCreate, ListOut, ListUpdate

router = APIRouter(prefix="/lists", tags=["lists"])


@router.post("", response_model=ListOut, status_code=201)
def create_list(
    data: ListCreate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    sl = ShoppingList(title=data.title, owner_id=user.id)
    db.add(sl)
    db.commit()
    db.refresh(sl)
    return sl


@router.get("", response_model=list[ListOut])
def get_lists(
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    query = (
        select(ShoppingList)
        .where(ShoppingList.owner_id == user.id)
        .order_by(ShoppingList.created_at.desc())
    )
    return db.scalars(query).all()


@router.get("/{list_id}", response_model=ListOut)
def get_list(
    list_id: int,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    sl = db.get(ShoppingList, list_id)
    if sl is None:
        raise HTTPException(status_code=404, detail="Список не найден")
    if sl.owner_id != user.id:
        raise HTTPException(status_code=403, detail="Нет доступа")
    return sl


@router.put("/{list_id}", response_model=ListOut)
def update_list(
    list_id: int,
    data: ListUpdate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    sl = db.get(ShoppingList, list_id)
    if sl is None:
        raise HTTPException(status_code=404, detail="Список не найден")
    if sl.owner_id != user.id:
        raise HTTPException(status_code=403, detail="Нет доступа")
    sl.title = data.title
    db.commit()
    db.refresh(sl)
    return sl


@router.delete("/{list_id}", status_code=204)
def delete_list(
    list_id: int,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    sl = db.get(ShoppingList, list_id)
    if sl is None:
        raise HTTPException(status_code=404, detail="Список не найден")
    if sl.owner_id != user.id:
        raise HTTPException(status_code=403, detail="Нет доступа")
    db.delete(sl)
    db.commit()
