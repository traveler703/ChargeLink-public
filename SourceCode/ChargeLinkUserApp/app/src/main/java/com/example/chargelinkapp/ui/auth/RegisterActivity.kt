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
class RegisterActivity : ComponentActivity() {

    @Inject
    lateinit var userApiService: UserApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ChargeLinkAppTheme {
                RegisterScreen(
                    onRegister = { name, phone, password, confirm ->
                        // 验证手机号格式
                        if (phone.length != 11 || !phone.all { it.isDigit() }) {
                            Toast.makeText(this@RegisterActivity, "请输入11位手机号码", Toast.LENGTH_SHORT).show()
                            return@RegisterScreen
                        }
                        
                        if (password != confirm) {
                            Toast.makeText(this@RegisterActivity, "两次输入密码不一致", Toast.LENGTH_SHORT).show()
                            return@RegisterScreen
                        }

                        lifecycleScope.launch {
                            try {
                                val response: Response<ApiResponse<Boolean>> = userApiService.register(phone, password, name)
                                if (response.isSuccessful) {
                                    val body = response.body()
                                    if (body?.code == 200) {
                                        // 注册成功，跳回登录
                                        Toast.makeText(this@RegisterActivity, "注册成功，请登录", Toast.LENGTH_SHORT).show()
                                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                                        finish()
                                    } else {
                                        Toast.makeText(this@RegisterActivity, body?.message ?: "注册失败", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(this@RegisterActivity, "注册请求失败: ${response.code()}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(this@RegisterActivity, "网络异常: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}
