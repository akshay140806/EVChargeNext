package com.evchargenext.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.ui.navigation.AppNavigation
import com.evchargenext.app.ui.theme.EVChargeNextTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ApiClient.init(this)
        setContent {
            EVChargeNextTheme(dynamicColor = false) {
                AppNavigation()
            }
        }
    }
}
