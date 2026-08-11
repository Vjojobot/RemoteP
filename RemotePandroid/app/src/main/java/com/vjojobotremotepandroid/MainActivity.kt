package com.vjojobotremotepandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vjojobotremotepandroid.ui.HomeScreen
import com.vjojobotremotepandroid.ui.theme.RemotePandroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RemotePandroidTheme {
                HomeScreen()
            }
        }
    }
}
