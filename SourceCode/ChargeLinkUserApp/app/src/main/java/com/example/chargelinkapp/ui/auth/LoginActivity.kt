package com.example.chargelinkapp.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.lifecycleScope
import com.example.chargelinkapp.ui.theme.ChargeLinkAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.chargelinkapp.data.api.UserApiService
import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.local.UserSessionManager
import com.example.chargelinkapp.data.model.UserDto
import retrofit2.Response
import android.widget.Toast

@AndroidEntryPoint
class LoginActivity : ComponentActivity() {

    @Inject
    lateinit var userApiService: UserApiService

    @Inject
    lateinit var userSessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ChargeLinkAppTheme {
                LoginScreen(
                    onLogin = { phone, password ->
                        lifecycleScope.launch {
                            try {
                                val response: Response<ApiResponse<Boolean>> = userApiService.login(phone, password)
                                if (response.isSuccessful) {
                                    val body = response.body()
                                    if (body?.code == 200) {
                                        // 确保登录会话保存完成后再跳转
                                        val sessionSaved = cacheUserSession(phone)
                                        if (sessionSaved) {
                                            android.util.Log.d("LoginActivity", "用户会话保存成功，准备跳转")
                                            Toast.makeText(this@LoginActivity, "登录成功", Toast.LENGTH_SHORT).show()
                                            val intent = Intent(this@LoginActivity, com.example.chargelinkapp.MainActivity::class.java)
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            intent.putExtra("tab", "home")
                                            startActivity(intent)
                                            finish()
                                        } else {
                                            android.util.Log.e("LoginActivity", "用户会话保存失败")
                                            Toast.makeText(this@LoginActivity, "登录失败：无法保存用户信息", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(this@LoginActivity, body?.message ?: "登录失败", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(this@LoginActivity, "登录请求失败: ${response.code()}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(this@LoginActivity, "网络异常: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onNavigateToRegister = {
                        startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
                    },
                    onNavigateToForgotPassword = {
                        startActivity(Intent(this@LoginActivity, ForgotPasswordActivity::class.java))
                    },
                    onBack = {
                        // Can navigate back to splash if needed
                        finish()
                    }
                )
            }
        }
    }

    private suspend fun cacheUserSession(phone: String): Boolean {
        try {
            val response = userApiService.getUserByPhone(phone)
            if (response.isSuccessful) {
                val body = response.body()
                val userDto: UserDto? = body?.data
                if (body?.code == 200 && userDto?.id != null) {
                    android.util.Log.d("LoginActivity", "获取用户信息成功: userId=${userDto.id}, phone=${userDto.phone}")
                    
                    // 保存用户会话
                    userSessionManager.updateSession(
                        userId = userDto.id,
                        phone = userDto.phone ?: phone,
                        nickname = userDto.name,
                        email = userDto.email
                    )
                    
                    // 验证保存是否成功
                    val savedUserId = userSessionManager.getUserId()
                    if (savedUserId == userDto.id) {
                        android.util.Log.d("LoginActivity", "用户会话验证成功: savedUserId=$savedUserId")
                        return true
                    } else {
                        android.util.Log.e("LoginActivity", "用户会话验证失败: expected=${userDto.id}, got=$savedUserId")
                        return false
                    }
                } else {
                    android.util.Log.w("LoginActivity", "获取用户信息失败: ${body?.message}")
                    return false
                }
            } else {
                android.util.Log.w("LoginActivity", "getUserByPhone 请求失败: ${response.code()}")
                return false
            }
        } catch (e: Exception) {
            android.util.Log.e("LoginActivity", "缓存用户信息异常", e)
            return false
        }
    }
}
