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
