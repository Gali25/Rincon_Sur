package com.example.rinconsurapp

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.rinconsurapp.ui.navigacion.AppNavigation
import com.example.rinconsurapp.ui.theme.RinconSurAppTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RinconSurAppTheme {
                AppNavigation()
            }
        }
    }
}
