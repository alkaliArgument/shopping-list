from decimal import Decimal

from app.models import Item


def calculate_total(items: list[Item]) -> Decimal:
    total = Decimal("0")
    for item in items:
        total += item.price * item.quantity
    return total
