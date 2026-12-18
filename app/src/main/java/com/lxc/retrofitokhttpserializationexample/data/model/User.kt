package com.lxc.retrofitokhttpserializationexample.data.model

/**
 * 第 8 步：数据模型 (Data Class)
 * 映射 JSONPlaceholder /posts/{id} 返回的数据结构
 */
data class User(
    val userId: Int = 0,
    val id: Int = 0,
    val title: String = "",
    val body: String = ""
)
