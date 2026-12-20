package com.example.shoppinglist.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ShoppingApi {

    @POST("auth/register")
    suspend fun register(@Body body: UserCredentials): UserDto

    @POST("auth/login")
    suspend fun login(@Body body: UserCredentials): TokenResponse

    @GET("lists")
    suspend fun getLists(): List<ShoppingListDto>

    @GET("lists/{id}")
    suspend fun getList(@Path("id") id: Int): ShoppingListDto

    @POST("lists")
    suspend fun createList(@Body body: ListTitleRequest): ShoppingListDto

    @PUT("lists/{id}")
    suspend fun updateList(@Path("id") id: Int, @Body body: ListTitleRequest): ShoppingListDto

    @DELETE("lists/{id}")
    suspend fun deleteList(@Path("id") id: Int)

    @GET("lists/{id}/summary")
    suspend fun getSummary(@Path("id") id: Int): ListSummaryDto

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("lists/{id}/items")
    suspend fun getItems(@Path("id") listId: Int): List<ItemDto>

    @POST("lists/{id}/items")
    suspend fun addItem(@Path("id") listId: Int, @Body body: ItemRequest): ItemDto

    @PUT("items/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body body: ItemRequest): ItemDto

    @DELETE("items/{id}")
    suspend fun deleteItem(@Path("id") id: Int)

    @PATCH("items/{id}/bought")
    suspend fun setBought(@Path("id") id: Int, @Body body: BoughtRequest): ItemDto
}