package com.example.shoppinglist.data

import retrofit2.HttpException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

class ShoppingRepository(private val prefs: AppPreferences) {

    private var api: ShoppingApi? = null
    private var apiUrl: String? = null

    var serverUrl: String
        get() = prefs.serverUrl
        set(value) {
            prefs.serverUrl = value
        }

    fun isLoggedIn(): Boolean = prefs.token != null

    fun logout() {
        prefs.clearToken()
    }

    private fun api(): ShoppingApi {
        val url = prefs.serverUrl
        val current = api
        if (current != null && apiUrl == url) {
            return current
        }
        val created = ApiClient.create(url, prefs)
        api = created
        apiUrl = url
        return created
    }

    private suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(block())
        } catch (e: HttpException) {
            ApiResult.Error(e.message())
        }
    }

    suspend fun register(email: String, password: String): ApiResult<Unit> = safeCall {
        api().register(UserCredentials(email, password))
        Unit
    }

    suspend fun login(email: String, password: String): ApiResult<Unit> = safeCall {
        val response = api().login(UserCredentials(email, password))
        prefs.token = response.accessToken
        Unit
    }

    suspend fun getLists() = safeCall { api().getLists() }

    suspend fun getList(id: Int) = safeCall { api().getList(id) }

    suspend fun createList(title: String) = safeCall { api().createList(ListTitleRequest(title)) }

    suspend fun updateList(id: Int, title: String) =
        safeCall { api().updateList(id, ListTitleRequest(title)) }

    suspend fun deleteList(id: Int) = safeCall { api().deleteList(id) }

    suspend fun getSummary(id: Int) = safeCall { api().getSummary(id) }

    suspend fun getCategories() = safeCall { api().getCategories() }

    suspend fun getItems(listId: Int) = safeCall { api().getItems(listId) }

    suspend fun addItem(listId: Int, item: ItemRequest) = safeCall { api().addItem(listId, item) }

    suspend fun updateItem(id: Int, item: ItemRequest) = safeCall { api().updateItem(id, item) }

    suspend fun deleteItem(id: Int) = safeCall { api().deleteItem(id) }

    suspend fun setBought(id: Int, isBought: Boolean) =
        safeCall { api().setBought(id, BoughtRequest(isBought)) }
}