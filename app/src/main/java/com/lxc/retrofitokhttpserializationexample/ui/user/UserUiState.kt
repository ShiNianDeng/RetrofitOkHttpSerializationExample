package com.lxc.retrofitokhttpserializationexample.ui.user

import com.lxc.retrofitokhttpserializationexample.data.model.User

/**
 * 第 13 步：定义的 UI 界面状态密封接口
 */
sealed interface UserUiState {
    data object Loading : UserUiState
    data class Success(val user: User) : UserUiState
    data class Error(val message: String) : UserUiState
}
