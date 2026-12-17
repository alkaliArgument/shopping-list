from collections import defaultdict
from decimal import Decimal

from app.models import Item


def calculate_total(items: list[Item]) -> Decimal:
    total = Decimal("0")
    for item in items:
        total += item.price * item.quantity
    return total


def group_by_category(items: list[Item]) -> list[dict]:
    groups = defaultdict(list)
    for item in items:
        groups[item.category.name].append(item)

    result = []
    for name in sorted(groups):
        result.append(
            {
                "category": name,
                "items": groups[name],
                "subtotal": calculate_total(groups[name]),
            }
        )
    return result
