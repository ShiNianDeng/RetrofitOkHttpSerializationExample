package com.lxc.retrofitokhttpserializationexample.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 第 8 步：数据模型 (Data Class)
 * 映射 JSONPlaceholder /posts/{id} 返回的数据结构
 */
@Serializable
data class User(
    val userId: Int = 0,
    val id: Int = 0,
    @SerialName("title_name")
    val title: String = "",
    val body: String = ""
)
