package com.lxc.retrofitokhttpserializationexample.practice.step2_okhttp

import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * 对应路线中的第 2 ~ 7 步：OkHttp 核心组件与请求练习
 */
class OkHttpPracticeTest {

    // 第 2 步：创建 OkHttpClient 并配置超时时间
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    /**
     * 第 5 步 & 第 6 步：GET 同步请求测试 (execute)
     */
    @Test
    fun testGetSync() {
        // 第 3 步：构建 Request 请求对象
        val request = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/posts/1")
            .addHeader("User-Agent", "OkHttpPracticeApp")
            .get()
            .build()

        // 第 4 步：创建 Call 异步/同步对象并执行
        val call = client.newCall(request)
        val response = call.execute()

        // 第 6 步：理解与解析 Response
        if (response.isSuccessful) {
            println("HTTP 请求成功! 状态码: ${response.code}")
            val bodyString = response.body?.string()
            println("服务器返回的 JSON 内容:\n$bodyString")
        } else {
            println("HTTP 请求失败, 状态码: ${response.code}")
        }
    }

    /**
     * 第 5 步：GET 异步请求测试 (enqueue)
     */
    @Test
    fun testGetAsync() {
        val request = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/posts/1")
            .build()

        println("开始发起异步请求...")

        // 第 4 步：enqueue 异步回调处理
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                println("网络请求彻底失败: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                // response.use 确保 ResponseBody 正确关闭
                response.use { resp ->
                    if (resp.isSuccessful) {
                        println("异步请求响应成功: ${resp.body?.string()}")
                    } else {
                        println("HTTP 状态码异常: ${resp.code}")
                    }
                }
            }
        })

        // JUnit 主线程不会自动等待子线程回调，这里 sleep 2 秒等待网络结果输出
        Thread.sleep(2000)
    }

    /**
     * 第 7 步：实现 POST 请求（提交 JSON 请求体）
     */
    @Test
    fun testPostJson() {
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        val jsonBodyText = """
            {
                "title": "测试文章标题",
                "body": "测试文章内容",
                "userId": 1
            }
        """.trimIndent()

        // 创建 RequestBody
        val requestBody = jsonBodyText.toRequestBody(jsonMediaType)

        val request = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/posts")
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()
        println("POST 请求完成 (状态码 ${response.code}):\n${response.body?.string()}")
    }
}
