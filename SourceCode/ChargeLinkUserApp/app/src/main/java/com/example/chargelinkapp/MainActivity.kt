package com.example.chargelinkapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.chargelinkapp.data.local.UserSessionManager
import com.example.chargelinkapp.ui.auth.LoginActivity
import com.example.chargelinkapp.ui.theme.ChargeLinkAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userSessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val tab = intent.getStringExtra("tab")
        val defaultTab = when (tab) {
            "mine" -> com.example.chargelinkapp.ui.BottomNavItem.Mine
            "home" -> com.example.chargelinkapp.ui.BottomNavItem.Home
            "explore" -> com.example.chargelinkapp.ui.BottomNavItem.Explore
            "power" -> com.example.chargelinkapp.ui.BottomNavItem.Power
            "order" -> com.example.chargelinkapp.ui.BottomNavItem.Order
            else -> com.example.chargelinkapp.ui.BottomNavItem.Mine
        }

        lifecycleScope.launch {
            val userId = userSessionManager.getUserId()

            if (userId == null) {
                // 如果本地没有用户信息，说明未登录，跳回登录页
                val intent = Intent(this@MainActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                return@launch
            }

            setContent {
                ChargeLinkAppTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        com.example.chargelinkapp.ui.MainScreen(
                            selectedTab = defaultTab,
                            userId = userId
                        )
                    }
                }
            }
        }
    }
}