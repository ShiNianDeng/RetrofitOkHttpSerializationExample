package com.lxc.retrofitokhttpserializationexample.practice.step2_okhttp

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * 协程与 OkHttp 综合练习测试文件
 * 包含任务 1 ~ 任务 5
 */
class CoroutinePracticeTest {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // ==========================================
    // 任务 1 & 3：回调转换挂起函数 + 协程取消关联
    // ==========================================
    /**
     * 将 OkHttp 的 enqueue() 封装为支持协程取消的 suspend 挂起函数 (任务 1 & 任务 3)
     */
    private suspend fun OkHttpClient.awaitGet(url: String): String =
        suspendCancellableCoroutine { continuation ->
            val request = Request.Builder().url(url).get().build()
            val call = newCall(request)

            // 任务 3：使用 invokeOnCancellation 将协程取消与 OkHttp 请求取消关联起来
            continuation.invokeOnCancellation {
                println("--> 【任务 3】协程被取消，正在同步取消底层 OkHttp 请求...")
                call.cancel()
            }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (!continuation.isCancelled) {
                        // 任务 1 & 2：失败时将异常传递给调用者
                        continuation.resumeWithException(e)
                    } else {
                        println("--> 【任务 3】请求已因协程取消而中止，onFailure 捕获到取消异常: ${e.message}")
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { resp ->
                        if (!resp.isSuccessful) {
                            continuation.resumeWithException(
                                IOException("HTTP 请求失败，状态码: ${resp.code}")
                            )
                            return
                        }
                        val bodyString = resp.body.string()
                        continuation.resume(bodyString)
                    }
                }
            })
        }

    // ==========================================
    // 任务 2：异常传递与 try-catch 区分
    // ==========================================
    @Test
    fun testTask2ExceptionHandling() = runBlocking {
        println("【任务 2】开始测试异常传递与类型区分...")

        // 测试一个无法解析域名的错误地址，触发 IOException
        val badUrl = "https://invalid-domain-test-99999.com"

        try {
            val result = client.awaitGet(badUrl)
            println("请求成功: $result")
        } catch (e: IOException) {
            // 区分 IOException（网络连接失败、DNS 错误、超时等）
            println("--> 【任务 2 结果】捕获到网络层 IOException: ${e.javaClass.simpleName} -> ${e.message}")
        } catch (e: Exception) {
            // 区分其他异常（如 JSON 解析异常、业务逻辑异常等）
            println("--> 【任务 2 结果】捕获到其他非网络异常: ${e.javaClass.simpleName} -> ${e.message}")
        }
    }

    // ==========================================
    // 任务 3 测试：验证协程取消
    // ==========================================
    @Test
    fun testTask3Cancellation() = runBlocking {
        println("【任务 3】开始测试协程取消与 OkHttp 联动...")

        val job = launch {
            try {
                // 请求一个正常或较慢的接口
                val result = client.awaitGet("https://jsonplaceholder.typicode.com/posts/1")
                println("请求结果: $result")
            } catch (_: CancellationException) {
                println("--> 【任务 3 结果】协程任务被正常取消 (CancellationException)")
            } catch (e: Exception) {
                println("--> 【任务 3 结果】其他异常: ${e.message}")
            }
        }

        // 启动后 100 毫秒立刻取消协程
        delay(100)
        println("--> 主线程发出 job.cancel() 指令...")
        job.cancel()
        job.join()
        println("【任务 3】测试结束")
    }

    // ==========================================
    // 任务 4：理解线程调度（理论解析说明）
    // ==========================================
    /**
     * 任务 4 问答解析：
     *
     * Q1: 为什么 enqueue() 不需要额外使用 Dispatchers.IO？
     * A: 因为 OkHttp 的 enqueue() 本身是非阻塞的（Asynchronous）。它在内部通过自己的线程池（Dispatcher Thread Pool）去执行网络 IO，
     *    执行完毕后通过 Callback 回调通知。因此它不需要占用调用协程所在的线程，也无需显式切换到 Dispatchers.IO。
     *
     * Q2: 为什么 execute() 不能直接放在主线程？
     * A: 因为 execute() 是同步阻塞调用（Synchronous）。如果在主线程（Main Thread）调用 `call.execute()`，它会阻塞主线程等待网络响应，
     *    这会导致 Android 应用发生 ANR（Application Not Responding）无响应异常。因此同步请求必须在后台线程（如 Dispatchers.IO）执行。
     *
     * Q3: 为什么协程恢复后能够继续在原来的调度器执行？
     * A: 因为 Kotlin 协程的 `Continuation`（续体）会捕获并记录恢复时的拦截器（CoroutineDispatcher）。
     *    当我们在 `onResponse` 回调中通过 `continuation.resume()` 恢复协程时，协程框架会自动把执行权交还给挂起前的那个 Dispatcher，
     *    确保 UI 相关代码依然安全地运行在主线程或其他指定线程上。
     */
    @Test
    fun testTask4ThreadDispatcherExplanation() {
        println("【任务 4】线程调度理论解析已在代码注释中详细说明，请阅读源码注释。")
    }

    // ==========================================
    // 任务 5：统一结果处理类型设计
    // ==========================================
    /**
     * 自定义网络请求结果密封类 (Sealed Class)
     */
    sealed class NetworkResult<out T> {
        data class Success<T>(val data: T) : NetworkResult<T>()
        data class NetworkError(val exception: IOException) : NetworkResult<Nothing>()
        data class HttpError(val code: Int, val message: String) : NetworkResult<Nothing>()
        data class ParseError(val exception: Exception) : NetworkResult<Nothing>()
        data class UnknownError(val exception: Throwable) : NetworkResult<Nothing>()
    }

    /**
     * 带有统一结果处理的安全挂起请求函数
     */
    private suspend inline fun <reified T> OkHttpClient.safeGet(
        url: String,
        crossinline parser: (String) -> T
    ): NetworkResult<T> {
        return try {
            val jsonString = awaitGet(url)
            try {
                val parsedData = parser(jsonString)
                NetworkResult.Success(parsedData)
            } catch (e: Exception) {
                NetworkResult.ParseError(e)
            }
        } catch (e: IOException) {
            if (e.message?.contains("HTTP 请求失败") == true) {
                NetworkResult.HttpError(400, e.message ?: "Http Error")
            } else {
                NetworkResult.NetworkError(e)
            }
        } catch (e: Throwable) {
            NetworkResult.UnknownError(e)
        }
    }

    @Test
    fun testTask5UnifiedResultHandling() = runBlocking {
        println("【任务 5】开始测试统一结果处理...")

        val result = client.safeGet("https://jsonplaceholder.typicode.com/posts/1") { jsonStr ->
            val jsonObject = JSONObject(jsonStr)
            jsonObject.getString("title")
        }

        when (result) {
            is NetworkResult.Success -> println("--> 【任务 5 结果】请求成功，标题: ${result.data}")
            is NetworkResult.NetworkError -> println("--> 【任务 5 结果】网络层错误: ${result.exception.message}")
            is NetworkResult.HttpError -> println("--> 【任务 5 结果】HTTP 状态码错误: 状态码 ${result.code}")
            is NetworkResult.ParseError -> println("--> 【任务 5 结果】数据解析错误: ${result.exception.message}")
            is NetworkResult.UnknownError -> println("--> 【任务 5 结果】未知错误: ${result.exception.message}")
        }
    }
}
