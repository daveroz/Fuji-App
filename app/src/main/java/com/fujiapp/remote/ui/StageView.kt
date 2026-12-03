package com.fujiapp.remote.ui

import android.content.Context
import android.graphics.Canvas
import android.view.View

/**
 * The room behind every screen, as in Nova: black, all over. (Until 0.19 a hazy stage lit in amber, with a lighting
 * rig and film grain; Nova's cards read by their edges on pure black instead.)
 */
class StageView(context: Context) : View(context) {
    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Nova.BG)
    }
}
