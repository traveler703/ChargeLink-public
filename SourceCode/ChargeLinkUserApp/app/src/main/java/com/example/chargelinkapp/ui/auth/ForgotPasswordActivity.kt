package com.example.chargelinkapp.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.chargelinkapp.ui.theme.ChargeLinkAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.chargelinkapp.data.api.UserApiService
import com.example.chargelinkapp.data.model.ApiResponse
import retrofit2.Response
import android.widget.Toast

@AndroidEntryPoint
class ForgotPasswordActivity : ComponentActivity() {

    @Inject
    lateinit var userApiService: UserApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ChargeLinkAppTheme {
                ForgotPasswordScreen(
                    onResetPassword = { phone, password, confirm ->
                        // 验证手机号格式
                        if (phone.length != 11 || !phone.all { it.isDigit() }) {
                            Toast.makeText(this@ForgotPasswordActivity, "请输入11位手机号码", Toast.LENGTH_SHORT).show()
                            return@ForgotPasswordScreen
                        }
                        
                        if (password != confirm) {
                            Toast.makeText(this@ForgotPasswordActivity, "两次输入密码不一致", Toast.LENGTH_SHORT).show()
                            return@ForgotPasswordScreen
                        }

                        lifecycleScope.launch {
                            try {
                                val response: Response<ApiResponse<String>> = userApiService.forgotPassword(phone, password)
                                if (response.isSuccessful) {
                                    val body = response.body()
                                    if (body?.code == 200) {
                                        // 重置密码成功，跳回登录
                                        Toast.makeText(this@ForgotPasswordActivity, "密码重置成功，请登录", Toast.LENGTH_SHORT).show()
                                        startActivity(Intent(this@ForgotPasswordActivity, LoginActivity::class.java))
                                        finish()
                                    } else {
                                        Toast.makeText(this@ForgotPasswordActivity, body?.message ?: "密码重置失败", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(this@ForgotPasswordActivity, "密码重置请求失败: ${response.code()}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(this@ForgotPasswordActivity, "网络异常: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}