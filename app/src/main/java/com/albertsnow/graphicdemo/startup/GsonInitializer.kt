package com.albertsnow.graphicdemo.startup

import android.content.Context
import androidx.startup.Initializer
import com.albertsnow.graphicdemo.network.NetworkClients
import com.google.gson.Gson

class GsonInitializer : Initializer<Gson> {

    override fun create(context: Context): Gson {
        val gson = Gson()
        NetworkClients.installGson(gson)
        return gson
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
