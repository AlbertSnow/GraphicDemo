package com.albertsnow.graphicdemo.startup

import android.content.Context
import androidx.startup.Initializer
import com.albertsnow.graphicdemo.jni.TestJNI

class JniInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        TestJNI().seeHello()
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
