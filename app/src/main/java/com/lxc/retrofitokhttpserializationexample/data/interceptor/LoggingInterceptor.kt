package com.lxc.retrofitokhttpserializationexample.data.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * 第 10 步：自定义请求/响应日志打印拦截器
 */
class LoggingInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()

        println("--> [Request] ${request.method} ${request.url}")

        val response = chain.proceed(request)
        val endTime = System.nanoTime()
        val durationMs = (endTime - startTime) / 1e6

        println("<-- [Response] ${response.code} ${request.url} (耗时: ${durationMs.toInt()}ms)")
        return response
    }
}
