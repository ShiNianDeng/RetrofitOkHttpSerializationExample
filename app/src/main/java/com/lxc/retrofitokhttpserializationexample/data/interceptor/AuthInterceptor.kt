package com.lxc.retrofitokhttpserializationexample.data.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * 第 9 & 10 步：自定义拦截器 (Interceptor)
 * 自动拦截请求并添加全局 Header (如 Token 验证)
 */
class AuthInterceptor(
    private val tokenProvider: () -> String = { "sample_bearer_token_123456" }
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 统一添加 Authorization 与 Accept 请求头
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer ${tokenProvider()}")
            .header("Accept", "application/json")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
