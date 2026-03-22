package com.example.chargelinkapp.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.model.UserDto
import com.example.chargelinkapp.data.repository.UserRepository
import com.example.chargelinkapp.data.local.UserSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userSessionManager: UserSessionManager
) : ViewModel() {

    private val _userState = MutableStateFlow<UserState>(UserState.Loading)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserDto?>(null)
    val currentUser: StateFlow<UserDto?> = _currentUser.asStateFlow()

    init {
        loadCurrentUser()
    }

    /**
     * 加载当前用户信息
     */
    fun loadCurrentUser() {
        viewModelScope.launch {
            _userState.value = UserState.Loading

            // 首先尝试从本地会话获取用户信息
            val userId = userSessionManager.getUserId()
            val phoneNumber = userSessionManager.getPhoneNumber()

            if (userId != null) {
                loadUserById(userId)
            } else if (phoneNumber != null) {
                loadUserByPhone(phoneNumber)
            } else {
                _userState.value = UserState.Error("用户未登录")
            }
        }
    }

    /**
     * 根据用户ID加载用户信息
     */
    private fun loadUserById(userId: Long) {
        viewModelScope.launch {
            val result = userRepository.getUserById(userId)
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _userState.value = UserState.Success(user)
                },
                onFailure = { exception ->
                    _userState.value = UserState.Error(exception.message ?: "获取用户信息失败")
                }
            )
        }
    }

    /**
     * 根据手机号加载用户信息
     */
    private fun loadUserByPhone(phoneNumber: String) {
        viewModelScope.launch {
            val result = userRepository.getUserByPhone(phoneNumber)
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _userState.value = UserState.Success(user)
                },
                onFailure = { exception ->
                    _userState.value = UserState.Error(exception.message ?: "获取用户信息失败")
                }
            )
        }
    }

    /**
     * 更新用户昵称
     */
    fun updateNickname(nickname: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            val userId = _currentUser.value?.id
            if (userId == null) {
                _updateState.value = UpdateState.Error("用户ID不存在")
                return@launch
            }

            val result = userRepository.updateNickname(userId, nickname)
            result.fold(
                onSuccess = { message ->
                    // 更新本地用户数据
                    _currentUser.value?.let { user ->
                        _currentUser.value = user.copy(name = nickname)
                        _userState.value = UserState.Success(_currentUser.value!!)
                    }
                    _updateState.value = UpdateState.Success(message)
                },
                onFailure = { exception ->
                    _updateState.value = UpdateState.Error(exception.message ?: "更新昵称失败")
                }
            )
        }
    }

    /**
     * 更新用户邮箱
     */
    fun updateEmail(email: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            val userId = _currentUser.value?.id
            if (userId == null) {
                _updateState.value = UpdateState.Error("用户ID不存在")
                return@launch
            }

            val result = userRepository.updateEmail(userId, email)
            result.fold(
                onSuccess = { message ->
                    // 更新本地用户数据
                    _currentUser.value?.let { user ->
                        _currentUser.value = user.copy(email = email)
                        _userState.value = UserState.Success(_currentUser.value!!)
                    }
                    _updateState.value = UpdateState.Success(message)
                },
                onFailure = { exception ->
                    _updateState.value = UpdateState.Error(exception.message ?: "更新邮箱失败")
                }
            )
        }
    }

    /**
     * 更新用户头像
     */
    fun updateAvatar(avatarUrl: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            val userId = _currentUser.value?.id
            if (userId == null) {
                _updateState.value = UpdateState.Error("用户ID不存在")
                return@launch
            }

            val result = userRepository.updateAvatar(userId, avatarUrl)
            result.fold(
                onSuccess = { message ->
                    // 更新本地用户数据
                    _currentUser.value?.let { user ->
                        _currentUser.value = user.copy(avatarUrl = avatarUrl)
                        _userState.value = UserState.Success(_currentUser.value!!)
                    }
                    _updateState.value = UpdateState.Success(message)
                },
                onFailure = { exception ->
                    _updateState.value = UpdateState.Error(exception.message ?: "更新头像失败")
                }
            )
        }
    }

    /**
     * 批量更新用户信息
     */
    fun updateUserProfile(
        nickname: String? = null,
        email: String? = null,
        avatarUrl: String? = null
    ) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            val userId = _currentUser.value?.id
            if (userId == null) {
                _updateState.value = UpdateState.Error("用户ID不存在")
                return@launch
            }

            val result = userRepository.updateUserProfile(userId, nickname, email, avatarUrl)
            result.fold(
                onSuccess = { message ->
                    // 重新加载用户数据以获取最新信息
                    loadUserById(userId)
                    _updateState.value = UpdateState.Success(message)
                },
                onFailure = { exception ->
                    _updateState.value = UpdateState.Error(exception.message ?: "更新用户信息失败")
                }
            )
        }
    }

    /**
     * 重置更新状态
     */
    fun resetUpdateState() {
        _updateState.value = UpdateState.Idle
    }

    /**
     * 刷新用户信息
     */
    fun refreshUserInfo() {
        loadCurrentUser()
    }

    /**
     * 上传并更新用户头像
     * @param context 上下文，用于读取 Uri
     * @param imageUri 选中的图片 Uri
     */
    fun uploadAndUpdateAvatar(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading

            val userId = _currentUser.value?.id
            if (userId == null) {
                _updateState.value = UpdateState.Error("用户ID不存在")
                return@launch
            }

            try {
                // 将 Uri 转换为临时文件
                val inputStream = context.contentResolver.openInputStream(imageUri)
                if (inputStream == null) {
                    _updateState.value = UpdateState.Error("无法读取图片")
                    return@launch
                }

                val tempFile = File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
                inputStream.close()

                // 上传图片
                val result = userRepository.uploadAvatar(userId, tempFile)
                result.fold(
                    onSuccess = { avatarUrl ->
                        // 更新本地用户数据
                        _currentUser.value?.let { user ->
                            _currentUser.value = user.copy(avatarUrl = avatarUrl)
                            _userState.value = UserState.Success(_currentUser.value!!)
                        }
                        _updateState.value = UpdateState.Success("头像上传成功")
                        
                        // 删除临时文件
                        tempFile.delete()
                    },
                    onFailure = { exception ->
                        _updateState.value = UpdateState.Error(exception.message ?: "头像上传失败")
                        tempFile.delete()
                    }
                )
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error("头像上传失败: ${e.message}")
            }
        }
    }
}