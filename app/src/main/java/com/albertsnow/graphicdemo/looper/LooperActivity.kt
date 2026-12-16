package com.albertsnow.graphicdemo.looper

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.albertsnow.graphicdemo.R
import java.io.File

class LooperActivity : AppCompatActivity() {
    val file = File("/sdcard/testEpoll.txt")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_looper)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener { view ->
            Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                .setAction("Action", null).show()
        }
    }

    fun createFile(view: View) {
        if (!file.exists()) {
            file.createNewFile()
        }
        file.writeText("Hello World")

        Toast.makeText(this, "write text", Toast.LENGTH_LONG).show()
    }

    fun initLooperThread(view: View) {
        LooperManager.initLoop()
    }
}
