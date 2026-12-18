package com.lxc.retrofitokhttpserializationexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lxc.retrofitokhttpserializationexample.ui.theme.RetrofitOkHttpSerializationExampleTheme
import com.lxc.retrofitokhttpserializationexample.ui.user.UserScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RetrofitOkHttpSerializationExampleTheme {
                UserScreen()
            }
        }
    }
}
