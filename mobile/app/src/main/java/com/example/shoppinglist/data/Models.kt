package com.example.shoppinglist.data

import com.google.gson.annotations.SerializedName

data class UserCredentials(
    val email: String,
    val password: String,
)

data class UserDto(
    val id: Int,
    val email: String,
)

data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
)

data class ShoppingListDto(
    val id: Int,
    val title: String,
    @SerializedName("created_at") val createdAt: String,
)

data class ListTitleRequest(
    val title: String,
)

data class CategoryDto(
    val id: Int,
    val name: String,
)

data class ItemDto(
    val id: Int,
    val name: String,
    val quantity: Int,
    val price: String,
    @SerializedName("is_bought") val isBought: Boolean,
    @SerializedName("list_id") val listId: Int,
    @SerializedName("category_id") val categoryId: Int,
)

data class ItemRequest(
    val name: String,
    val quantity: Int,
    val price: String,
    @SerializedName("category_id") val categoryId: Int,
)

data class BoughtRequest(
    @SerializedName("is_bought") val isBought: Boolean,
)

data class CategoryGroupDto(
    val category: String,
    val items: List<ItemDto>,
    val subtotal: String,
)

data class ListSummaryDto(
    @SerializedName("list_id") val listId: Int,
    val title: String,
    val groups: List<CategoryGroupDto>,
    val total: String,
)