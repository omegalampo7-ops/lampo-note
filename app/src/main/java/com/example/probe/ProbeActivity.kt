package com.example.probe

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView

/**
 * The foreground window the probe captures: a solid green screen with one known word and a
 * white marker square. If the accessibility screenshot shows these, it captured the display.
 */
class ProbeActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.rgb(0x00, 0xC8, 0x53))

        val label = TextView(this)
        label.text = "PROBE-ALPHA-7391"
        label.setTextColor(Color.WHITE)
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 40f)
        label.gravity = Gravity.CENTER
        root.addView(label, FrameLayout.LayoutParams(-1, -1))

        val marker = android.view.View(this)
        marker.setBackgroundColor(Color.WHITE)
        val params = FrameLayout.LayoutParams(160, 160)
        params.gravity = Gravity.TOP or Gravity.START
        params.leftMargin = 60
        params.topMargin = 200
        root.addView(marker, params)

        setContentView(root)
    }
}
