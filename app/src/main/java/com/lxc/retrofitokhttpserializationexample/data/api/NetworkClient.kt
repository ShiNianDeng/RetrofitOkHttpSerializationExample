package com.lxc.retrofitokhttpserializationexample.data.api

import com.lxc.retrofitokhttpserializationexample.data.interceptor.AuthInterceptor
import com.lxc.retrofitokhttpserializationexample.data.interceptor.LoggingInterceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * 第 2 步 & 第 11 步：单例 OkHttpClient 管理中心
 */
object NetworkClient {

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(LoggingInterceptor())
            .addInterceptor(AuthInterceptor())
            .build()
    }
}
