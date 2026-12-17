from datetime import datetime
from decimal import Decimal
from typing import Annotated

from pydantic import (
    BaseModel,
    ConfigDict,
    EmailStr,
    Field,
    StringConstraints,
    field_validator,
)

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

ListTitle = Annotated[
    str, StringConstraints(strip_whitespace=True, min_length=1, max_length=100)
]

class ListCreate(BaseModel):
    title: ListTitle


class ListUpdate(BaseModel):
    title: ListTitle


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
    name: Annotated[
        str, StringConstraints(strip_whitespace=True, min_length=1, max_length=100)
    ]
    quantity: int = Field(default=1, gt=0, le=1000)
    price: Decimal = Field(default=Decimal("0"), ge=0, max_digits=10, decimal_places=2)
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
