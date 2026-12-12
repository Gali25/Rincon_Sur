package com.example.rinconsurapp

import android.app.Application
import com.example.rinconsurapp.di.ServiceLocator

class RinconSurApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
