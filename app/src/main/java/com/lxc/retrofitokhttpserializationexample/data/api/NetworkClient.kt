package com.lxc.retrofitokhttpserializationexample.data.api

import com.lxc.retrofitokhttpserializationexample.data.interceptor.AuthInterceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/**
 * 第 2 步 & 第 11 步：单例 OkHttpClient 管理中心
 */
object NetworkClient {

    /**
     * 官方日志拦截器 HttpLoggingInterceptor
     * 设置 Level.BODY 可以看清完整的请求行、请求头、请求体及响应全过程
     */
    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        println(message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor())
            .build()
    }
}
