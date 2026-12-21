package com.lxc.retrofitokhttpserializationexample.data.api


import com.lxc.retrofitokhttpserializationexample.data.model.User
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * 第 12 步：使用 OkHttp 发起网络请求，并将其异步回调封装为 Kotlin 协程 suspend 函数
 */
class ApiService(private val client: OkHttpClient = NetworkClient.okHttpClient) {

    private val baseUrl = "https://jsonplaceholder.typicode.com"

    /**
     * 异步获取 User/Post 信息的协程挂起函数
     */
    suspend fun getUserPost(postId: Int): User {
        val request = Request.Builder()
            .url("$baseUrl/posts/$postId")
            .get()
            .build()

        return client.newCall(request).awaitAndParse { jsonString ->
            // 第 8 步：数据解析 (使用 JSONObject 手动解析示例)
            val jsonObject = JSONObject(jsonString)
            val userId = if (jsonObject.has("userId")) jsonObject.optInt("userId") else jsonObject.optInt("id")
            User(
                userId = userId,
                id = jsonObject.optInt("id"),
                title = jsonObject.optString("title"),
                body = jsonObject.optString("body")
            )
        }
    }
}

/**
 * 第 12 步核心拓展：把 OkHttp 的 Call.enqueue 回调转换为 Suspend 协程
 */
private suspend fun <T> Call.awaitAndParse(parse: (String) -> T): T {
    return suspendCancellableCoroutine { continuation ->
        // 协程被取消时，同步取消 OkHttp 网络请求
        continuation.invokeOnCancellation {
            cancel()
        }

        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (!continuation.isCancelled) {
                    continuation.resumeWithException(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    if (!resp.isSuccessful) {
                        continuation.resumeWithException(
                            IOException("HTTP 状态码错误: ${resp.code}")
                        )
                        return
                    }

                    val bodyString = resp.body?.string()
                    if (bodyString == null) {
                        continuation.resumeWithException(IOException("服务器返回数据为空"))
                        return
                    }

                    try {
                        val result = parse(bodyString)
                        continuation.resume(result)
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        })
    }

