package com.example.callwake.wear

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import android.view.Gravity

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "Call Wake активен\n\nРазрешите уведомления для приложения в настройках часов."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
        })
    }
}
