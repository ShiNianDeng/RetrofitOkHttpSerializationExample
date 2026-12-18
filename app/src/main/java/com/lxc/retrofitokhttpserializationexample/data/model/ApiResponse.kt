package com.lxc.retrofitokhttpserializationexample.data.model

/**
 * 第 11 步：网络结果统一封装包装类
 */
sealed class ApiResponse<out T> {
    data class Success<T>(val data: T) : ApiResponse<T>()
    data class Error(val code: Int, val message: String) : ApiResponse<Nothing>()
    data class Exception(val throwable: Throwable) : ApiResponse<Nothing>()
}
