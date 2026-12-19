package com.example.shoppinglist.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.IOException
import retrofit2.HttpException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

private val FIELD_NAMES = mapOf(
    "email" to "email",
    "password" to "пароль",
    "title" to "название",
    "name" to "название",
    "quantity" to "количество",
    "price" to "цена",
    "category_id" to "категория",
)

private val VALIDATION_MESSAGES = mapOf(
    "string_too_short" to "слишком короткое значение",
    "string_too_long" to "слишком длинное значение",
    "greater_than" to "значение должно быть больше нуля",
    "greater_than_equal" to "значение не может быть отрицательным",
    "less_than_equal" to "значение слишком большое",
    "decimal_max_places" to "не больше двух знаков после запятой",
    "decimal_max_digits" to "слишком большое число",
    "value_error" to "некорректное значение",
)

class ShoppingRepository(private val prefs: AppPreferences) {

    // Вызывается, когда сервер отклонил токен (он истёк или недействителен)
    var onUnauthorized: (() -> Unit)? = null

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
            if (e.code() == 401 && prefs.token != null) {
                prefs.clearToken()
                onUnauthorized?.invoke()
                ApiResult.Error("Сессия истекла, войдите снова")
            } else {
                ApiResult.Error(errorText(e))
            }
        } catch (e: IOException) {
            ApiResult.Error("Нет связи с сервером. Проверьте адрес сервера и сеть.")
        } catch (e: IllegalArgumentException) {
            ApiResult.Error("Некорректный адрес сервера")
        }
    }

    private fun errorText(e: HttpException): String {
        val fallback = "Ошибка сервера (${e.code()})"
        val body = e.response()?.errorBody()?.string()
        if (body.isNullOrBlank()) {
            return fallback
        }
        return try {
            val detail = JsonParser.parseString(body).asJsonObject.get("detail") ?: return fallback
            when {
                detail.isJsonPrimitive -> detail.asString
                detail.isJsonArray -> detail.asJsonArray.joinToString("; ") { describe(it.asJsonObject) }
                else -> fallback
            }
        } catch (ex: Exception) {
            fallback
        }
    }

    private fun describe(error: JsonObject): String {
        val fieldKey = error.getAsJsonArray("loc")?.lastOrNull()?.asString
        val type = error.get("type")?.asString
        val field = fieldKey?.let { FIELD_NAMES[it] } ?: "поле"
        val text = VALIDATION_MESSAGES[type] ?: error.get("msg")?.asString ?: "некорректное значение"
        return "Поле «$field»: $text"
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