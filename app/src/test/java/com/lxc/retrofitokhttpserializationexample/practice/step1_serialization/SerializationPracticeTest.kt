package com.lxc.retrofitokhttpserializationexample.practice.step1_serialization

import com.lxc.retrofitokhttpserializationexample.data.model.User
import kotlinx.serialization.json.Json
import org.junit.Test

class SerializationPracticeTest {
    @Test
    fun stoo(){
        val jsonStr = """
            {
              "title": "测试文章标题",
              "body": "测试文章内容",
              "userId": 1,
              "id": 101
            }
        """.trimIndent()
        val user = Json.decodeFromString<User>(jsonStr)
        println(user)
    }

    @Test
    fun otos(){
        val user = User(title = "测试文章标题", body = "测试文章内容", userId = 1, id = 101)
        val jsonStr = Json.encodeToString(user)
        println(jsonStr)
    }

    @Test
    fun igorneParamsstoo(){
        val jsonStr = """
            {
              "title": "测试文章标题",
              "body": "测试文章内容",
              "userId": 1,
              "id": 101,
              "qita": "其他的字段内容"
            }
        """.trimIndent()
        val customJson = Json{ignoreUnknownKeys = true}
        val user = customJson.decodeFromString<User>(jsonStr)
        println(user)
    }

    @Test
    fun renameKey(){
        val jsonStr = """
            {
              "title_name": "测试文章标题",
              "body": "测试文章内容",
              "userId": 1,
              "id": 101,
              "qita": "其他的字段内容"
            }
        """.trimIndent()
        val customJson = Json{ignoreUnknownKeys = true}
        val user = customJson.decodeFromString<User>(jsonStr)
        println(user)
    }
}
