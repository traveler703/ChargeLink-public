package com.example.chargelinkapp.ui.viewmodel

import com.example.chargelinkapp.data.model.UserDto

/**
 * 用户信息状态
 */
sealed class UserState {
    object Loading : UserState()
    data class Success(val user: UserDto) : UserState()
    data class Error(val message: String) : UserState()
}

/**
 * 更新状态
 */
sealed class UpdateState {
    object Idle : UpdateState()
    object Loading : UpdateState()
    data class Success(val message: String) : UpdateState()
    data class Error(val message: String) : UpdateState()
}