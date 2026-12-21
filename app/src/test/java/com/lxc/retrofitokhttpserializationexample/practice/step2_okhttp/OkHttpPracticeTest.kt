package com.lxc.retrofitokhttpserializationexample.practice.step2_okhttp

import com.lxc.retrofitokhttpserializationexample.data.interceptor.AuthInterceptor
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException

/**
 * 对应路线中的第 2 ~ 7 步：OkHttp 核心组件与请求练习
 */
class OkHttpPracticeTest {

//    private val loggingInterceptor = HttpLoggingInterceptor { message ->
//        println(message)
//    }.apply {
//        level = HttpLoggingInterceptor.Level.BODY
//    }

    // 第 2 步：创建 OkHttpClient 并配置超时时间
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor())
//        .addInterceptor(loggingInterceptor)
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
            val bodyString = response.body.string()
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
                        println("异步请求响应成功: ${resp.body.string()}")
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
        println("POST 请求完成 (状态码 ${response.code}):\n${response.body.string()}")
    }


    /**
     * 使用OkHttp3拦截器
     */
    @Test
    fun testInterceptors() {
        val request = Request.Builder()
            .url("https://httpbin.org/get")
            .get()
            .build()
        val response = client.newCall(request).execute()
        println("POST 请求完成 (状态码 ${response.code}):\n${response.body.string()}")
    }

    /**
     * 任务 1：超时配置 (Timeout Configurations)
     */
    @Test
    fun testTask1Timeouts() {
        // 使用 OkHttpClient.Builder 自定义配置四种超时时间
        val customClient = OkHttpClient.Builder()
            // 1. Connect Timeout (连接超时)：限制建立 TCP 连接、DNS 解析及 TLS 握手的最大耗时
            .connectTimeout(5, TimeUnit.SECONDS)
            // 2. Read Timeout (读取超时)：限制连接建立后，从服务端读取单个数据包之间的最大时间间隔
            .readTimeout(5, TimeUnit.SECONDS)
            // 3. Write Timeout (写入超时)：限制向服务端发送单个数据包（如上传 POST 大文件体）的最大时间间隔
            .writeTimeout(5, TimeUnit.SECONDS)
            // 4. Call Timeout (整场请求总超时)：限制整个 HTTP 请求从 DNS 解析到接收完 Response 的总时间上限
            .callTimeout(10, TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/posts/1")
            .build()

        val response = customClient.newCall(request).execute()
        println("【任务 1】配置四种超时时间的请求成功, 状态码: ${response.code}")
    }

    /**
     * 任务 2：网络异常测试 (Network Failure Exception)
     */
    @Test
    fun testTask2NetworkException() {
        // 使用一个无法解析的域名触发网络连接失败
        val request = Request.Builder()
            .url("https://invalid-domain-1234567890.test")
            .build()

        println("【任务 2】开始发起无法解析域名的网络请求...")

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // 1. 观察 onFailure() 是否执行 -> 被成功触发！
                println("--> 【任务 2 结果】onFailure() 被触发执行！")
                // 2. 查看 Exception 异常类型
                println("--> 异常类型: ${e.javaClass.name}")
                // 3. 判断具体属于哪一种网络异常：java.net.UnknownHostException (DNS 域名无法解析异常)
                println("--> 异常详细信息: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                println("意外进入 onResponse(): ${response.code}")
            }
        })

        Thread.sleep(2000)
    }

    /**
     * 任务 3：HTTP 错误 (404 Not Found)
     */
    @Test
    fun testTask3HttpError() {
        // 请求一个不存在的资源路径 999999
        val request = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/posts/999999")
            .build()

        val response = client.newCall(request).execute()

        // 1. 查看 HTTP 状态码
        println("【任务 3 结果 1】HTTP 状态码: ${response.code}") // 输出 404
        // 2. 查看是否进入 onResponse() (execute() 成功返回 Response 对象即代表进入了成功响应分支)
        println("【任务 3 结果 2】是否进入 onResponse() / 拿到 Response 对象: 是！")
        // 3. 查看 isSuccessful 的值
        println("【任务 3 结果 3】isSuccessful 的值: ${response.isSuccessful}") // 输出 false

        /*
         * 4. 解释为什么 404 没有进入 onFailure()：
         * - onFailure() 仅代表【网络传输层 / TCP 协议层】失败（如无网络、DNS 查无域名、超时等无法与服务器建立通信的情况）。
         * - 404 Not Found 属于【应用层 HTTP 协议状态码】，代表 TCP 网络通信完全正常，服务器成功接收到请求并返回了合法的 HTTP 响应报文（仅报文状态码为 404）。
         * - 因此 OkHttp 成功收到了服务器的 Response，不会走 onFailure()，需在业务逻辑中通过 response.isSuccessful (false) 区分判断。
         */
    }

    /**
     * 任务 4：数据解析异常 (Data Serialization Exception)
     */
    @Test
    fun testTask4SerializationException() {
        // 自己构造一个类型不匹配的损坏 JSON（userId 应为 Int，此处设为非法字符串）
        val malformedJson = """
            {
                "userId": "invalid_number_str",
                "id": 1,
                "title_name": "测试",
                "body": "内容"
            }
        """.trimIndent()

        println("【任务 4】尝试使用 Kotlin Serialization 解析类型不匹配的损坏 JSON...")

        try {
            // 1. 观察解析是否成功
            val user = kotlinx.serialization.json.Json.decodeFromString<com.lxc.retrofitokhttpserializationexample.data.model.User>(malformedJson)
            println("解析成功: $user")
        } catch (e: Exception) {
            // 2. 查看具体异常类型
            println("--> 【任务 4 结果 1】解析失败！捕获异常类型: ${e.javaClass.name}")
            println("--> 【任务 4 结果 2】异常详细信息: ${e.message}")

            /*
             * 3. 解释为什么 HTTP 请求成功了，数据解析却失败了：
             * - HTTP 请求成功（200 OK）：仅代表【网络传输阶段】成功，服务器完整将文本字符串传输到了客户端设备。
             * - 数据解析失败：发生在【业务数据转换阶段】。客户端拿到文本后，使用 Kotlin Serialization 按照 User 数据类的属性规则进行反序列化时，发现类型不符合预期（String 无法转为 Int），因而抛出异常。
             * - 结论：网络层传输成功与数据层反序列化成功是两个互不干涉的阶段。
             */
        }
    }




    @kotlinx.serialization.Serializable
    private data class PracticeUser(val id: Int, val name: String)

    @kotlinx.serialization.Serializable
    private data class PracticePost(
        val userId: Int,
        val id: Int,
        val title: String,
        val body: String
    )

    // 第一套：直接使用 OkHttp 回调，第二次请求写在第一次请求的成功回调中。
    @Test
    fun testUserPostsWithCallbacks() {
        val finished = CountDownLatch(1)
        val error = java.util.concurrent.atomic.AtomicReference<Throwable?>()
        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

        val userRequest = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/users/1")
            .get()
            .build()

        client.newCall(userRequest).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                error.set(e)
                finished.countDown()
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val user = response.use {
                        if (!it.isSuccessful) throw IOException("用户请求失败：HTTP ${it.code}")
                        val body = it.body.string()
                        json.decodeFromString<PracticeUser>(body)
                    }
                    println("用户：${user.name}，ID：${user.id}")

                    val postsRequest = Request.Builder()
                        .url("https://jsonplaceholder.typicode.com/posts?userId=${user.id}")
                        .get()
                        .build()

                    client.newCall(postsRequest).enqueue(object : Callback {
                        override fun onFailure(call: Call, e: IOException) {
                            error.set(e)
                            finished.countDown()
                        }

                        override fun onResponse(call: Call, response: Response) {
                            try {
                                val posts = response.use {
                                    if (!it.isSuccessful) throw IOException("帖子请求失败：HTTP ${it.code}")
                                    val body = it.body.string()
                                    json.decodeFromString<List<PracticePost>>(body)
                                }
                                println("该用户的帖子：$posts")
                            } catch (e: Exception) {
                                error.set(e)
                            } finally {
                                finished.countDown()
                            }
                        }
                    })
                } catch (e: Exception) {
                    error.set(e)
                    finished.countDown()
                }
            }
        })

        check(finished.await(30, TimeUnit.SECONDS)) { "等待请求超时" }
        error.get()?.let { throw it }
    }

    // 第二套：直接在挂起点发起请求，按顺序读取用户和帖子。
    @Test
    fun testUserPostsWithCoroutines() = runBlocking {
        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

        val user = suspendCancellableCoroutine { continuation ->
            val request = Request.Builder()
                .url("https://jsonplaceholder.typicode.com/users/1")
                .get()
                .build()
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    val result = runCatching {
                        response.use {
                            if (!it.isSuccessful) throw IOException("用户请求失败：HTTP ${it.code}")
                            val body = it.body.string()
                            json.decodeFromString<PracticeUser>(body)
                        }
                    }
                    continuation.resumeWith(result)
                }
            })
        }

        println("用户：${user.name}，ID：${user.id}")

        val posts = suspendCancellableCoroutine { continuation ->
            val request = Request.Builder()
                .url("https://jsonplaceholder.typicode.com/posts?userId=${user.id}")
                .get()
                .build()
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    val result = runCatching {
                        response.use {
                            if (!it.isSuccessful) throw IOException("帖子请求失败：HTTP ${it.code}")
                            val body = it.body.string()
                             json.decodeFromString<List<PracticePost>>(body)
                        }
                    }
                    continuation.resumeWith(result)
                }
            })
        }

        println("该用户的帖子：$posts")
    }

}
