package com.albertsnow.graphicdemo.component

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.RemoteException
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.albertsnow.graphicdemo.HelloService
import com.albertsnow.graphicdemo.R

class FourComponentActivity : AppCompatActivity() {

    private lateinit var serviceButton: Button
    private var helloService: HelloService? = null
    private var serviceBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (!serviceBound) {
                return
            }
            val remote = HelloService.Stub.asInterface(service)
            helloService = remote
            val reply = try {
                remote?.hello("GraphicDemo")
            } catch (e: RemoteException) {
                null
            }
            serviceButton.text = if (reply.isNullOrEmpty()) {
                getString(R.string.four_component_service_disconnect)
            } else {
                getString(R.string.four_component_service_connected, reply)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            helloService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_four_component)
        serviceButton = findViewById(R.id.btn_component_service)
        serviceButton.setOnClickListener {
            if (serviceBound) {
                disconnectService()
            } else {
                connectService()
            }
        }
    }

    private fun connectService() {
        val intent = Intent(this, HelloRemoteService::class.java)
        serviceBound = bindService(intent, connection, Context.BIND_AUTO_CREATE)
        if (serviceBound) {
            serviceButton.setText(R.string.four_component_service_disconnect)
        }
    }

    private fun disconnectService() {
        if (!serviceBound) {
            return
        }
        unbindService(connection)
        serviceBound = false
        helloService = null
        serviceButton.setText(R.string.four_component_service_connect)
    }

    override fun onDestroy() {
        if (serviceBound) {
            unbindService(connection)
            serviceBound = false
        }
        super.onDestroy()
    }
}
