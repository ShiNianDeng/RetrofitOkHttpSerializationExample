package com.lxc.retrofitokhttpserializationexample.ui.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lxc.retrofitokhttpserializationexample.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 第 13 步：ViewModel 状态管理与协程调用
 */
class UserViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        loadUserPost(postId = 1)
    }

    fun loadUserPost(postId: Int) {
        viewModelScope.launch {
            _uiState.value = UserUiState.Loading
            repository.fetchUserPost(postId)
                .onSuccess { user ->
                    _uiState.value = UserUiState.Success(user)
                }
                .onFailure { exception ->
                    _uiState.value = UserUiState.Error(
                        exception.localizedMessage ?: "网络请求出现未知错误"
                    )
                }
        }
    }
}
