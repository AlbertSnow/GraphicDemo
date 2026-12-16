package com.albertsnow.graphicdemo.startup

import android.content.Context
import androidx.startup.Initializer
import com.albertsnow.graphicdemo.network.NetworkClients
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class OkHttpInitializer : Initializer<OkHttpClient> {

    override fun create(context: Context): OkHttpClient {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
        NetworkClients.installOkHttp(client)
        return client
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
