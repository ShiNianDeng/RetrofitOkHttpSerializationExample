package com.lxc.retrofitokhttpserializationexample.data.repository

import com.lxc.retrofitokhttpserializationexample.data.api.ApiService
import com.lxc.retrofitokhttpserializationexample.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 第 13 步：Repository 数据仓库层
 */
class UserRepository(private val apiService: ApiService = ApiService()) {

    suspend fun fetchUserPost(postId: Int): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val user = apiService.getUserPost(postId)
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
