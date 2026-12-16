package com.albertsnow.graphicdemo.component

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.albertsnow.graphicdemo.HelloService

class HelloRemoteService : Service() {

    private val binder = object : HelloService.Stub() {
        override fun hello(name: String?): String {
            return "Hello, ${name.orEmpty()}"
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        return super.onStartCommand(intent, flags, startId)
    }

    override fun onBind(intent: Intent?): IBinder = binder

}
