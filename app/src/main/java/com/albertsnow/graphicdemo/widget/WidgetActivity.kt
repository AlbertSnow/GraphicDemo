package com.albertsnow.graphicdemo.widget

import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.albertsnow.graphicdemo.R
import com.albertsnow.graphicdemo.base.BaseActivity
import com.albertsnow.graphicdemo.widget.textview.TextViewFragment

class WidgetActivity : BaseActivity() {

    val customFragmentManager = CustomFragmentManager<TextViewFragment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_widget)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener { view ->
            Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                    .setAction("Action", null).show()
        }

        customFragmentManager.initFragment(this) {
            TextViewFragment.newInstance()
        }
    }
}
