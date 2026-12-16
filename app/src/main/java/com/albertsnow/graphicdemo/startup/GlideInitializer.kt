package com.albertsnow.graphicdemo.startup

import android.content.Context
import androidx.startup.Initializer
import com.bumptech.glide.Glide

class GlideInitializer : Initializer<Glide> {

    override fun create(context: Context): Glide {
        return Glide.get(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(OkHttpInitializer::class.java)
    }
}
