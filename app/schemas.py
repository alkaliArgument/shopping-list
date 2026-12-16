from datetime import datetime
from decimal import Decimal

from pydantic import BaseModel, ConfigDict, EmailStr, Field, field_validator


class UserCreate(BaseModel):
    email: EmailStr
    password: str = Field(min_length=8)

    @field_validator("password")
    @classmethod
    def password_fits_bcrypt(cls, value: str) -> str:
        # bcrypt учитывает только первые 72 байта пароля
        if len(value.encode()) > 72:
            raise ValueError("Пароль слишком длинный (максимум 72 байта)")
        return value


class UserLogin(BaseModel):
    email: EmailStr
    password: str


class UserOut(BaseModel):
    id: int
    email: str

    model_config = ConfigDict(from_attributes=True)


class Token(BaseModel):
    access_token: str
    token_type: str = "bearer"


class ListCreate(BaseModel):
    title: str


class ListUpdate(BaseModel):
    title: str


class ListOut(BaseModel):
    id: int
    title: str
    created_at: datetime

    model_config = ConfigDict(from_attributes=True)


class CategoryOut(BaseModel):
    id: int
    name: str

    model_config = ConfigDict(from_attributes=True)


class ItemCreate(BaseModel):
    name: str
    quantity: int = 1
    price: Decimal = Decimal("0")
    category_id: int


class ItemBought(BaseModel):
    is_bought: bool


class ItemOut(BaseModel):
    id: int
    name: str
    quantity: int
    price: Decimal
    is_bought: bool
    list_id: int
    category_id: int

    model_config = ConfigDict(from_attributes=True)


class CategoryGroup(BaseModel):
    category: str
    items: list[ItemOut]
    subtotal: Decimal


class ListSummary(BaseModel):
    list_id: int
    title: str
    groups: list[CategoryGroup]
    total: Decimal
