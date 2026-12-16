package com.albertsnow.graphicdemo.network

import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object NetworkClients {

    lateinit var gson: Gson
        private set

    lateinit var okHttpClient: OkHttpClient
        private set

    fun installGson(value: Gson) {
        gson = value
    }

    fun installOkHttp(value: OkHttpClient) {
        okHttpClient = value
    }

    fun retrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .build()
    }
}
