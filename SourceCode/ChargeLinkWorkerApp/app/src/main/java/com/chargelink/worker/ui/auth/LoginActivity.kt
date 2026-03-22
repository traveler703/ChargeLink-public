package com.chargelink.worker.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.chargelink.worker.MainActivity
import com.chargelink.worker.data.api.OperationStaffApiService
import com.chargelink.worker.data.local.UserSessionManager
import com.chargelink.worker.data.network.NetworkModule
import com.chargelink.worker.ui.theme.ChargeLinkWorkerAppTheme
import kotlinx.coroutines.launch
import retrofit2.Response

class LoginActivity : ComponentActivity() {

    private val apiService: OperationStaffApiService by lazy {
        NetworkModule.createService()
    }

    private val sessionManager: UserSessionManager by lazy {
        UserSessionManager(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ChargeLinkWorkerAppTheme {
                var isLoading by remember { mutableStateOf(false) }
                
                LoginScreen(
                    onBack = {
                        finish()
                    },
                    onLogin = { phone, password ->
                        if (isLoading) return@LoginScreen
                        
                        isLoading = true
                        lifecycleScope.launch {
                            try {
                                val response: Response<com.chargelink.worker.data.model.ApiResponse<String>> = 
                                    apiService.login(phone, password)
                                
                                if (response.isSuccessful) {
                                    val body = response.body()
                                    if (body?.code == 200) {
                                        // 保存手机号
                                        sessionManager.savePhoneNumber(phone)
                                        
                                        // 登录成功后，根据手机号获取staffId
                                        try {
                                            val staffResponse = apiService.getStaffByPhone(phone)
                                            if (staffResponse.isSuccessful) {
                                                val staffBody = staffResponse.body()
                                                if (staffBody?.code == 200 && staffBody.data != null) {
                                                    // 保存staffId
                                                    sessionManager.saveStaffId(staffBody.data.staffId)
                                                }
                                            }
                                        } catch (e: Exception) {
                                            android.util.Log.e("LoginActivity", "Failed to get staffId", e)
                                            // 即使获取staffId失败，也允许登录，后续可以通过手机号再次获取
                                        }
                                        
                                        Toast.makeText(
                                            this@LoginActivity,
                                            body.message.ifEmpty { "登录成功" },
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        
                                        // 跳转到主界面
                                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        finish()
                                    } else {
                                        Toast.makeText(
                                            this@LoginActivity,
                                            body?.message ?: "登录失败",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    Toast.makeText(
                                        this@LoginActivity,
                                        "登录请求失败: ${response.code()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@LoginActivity,
                                    "网络异常: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    isLoading = isLoading
                )
            }
        }
    }
}

