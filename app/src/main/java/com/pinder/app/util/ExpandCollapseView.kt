package com.pinder.app.util

import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.Transformation

object ExpandCollapseView {
    private const val AD_BANNER_DURATION = 300L

    @JvmStatic
    fun expand(view: View) = expand(view, null)

    @JvmStatic
    fun collapse(view: View) = collapse(view, null)

    @JvmStatic
    fun expandAdBanner(view: View) = expand(view, AD_BANNER_DURATION)

    @JvmStatic
    fun collapseAdBanner(view: View) = collapse(view, AD_BANNER_DURATION)

    @JvmStatic
    fun decideExpandOrCollapse(view: View) {
        if (view.visibility == View.VISIBLE) collapse(view) else expand(view)
    }

    private fun expand(view: View, duration: Long?) {
        val width = View.MeasureSpec.makeMeasureSpec((view.parent as View).width, View.MeasureSpec.EXACTLY)
        val height = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        view.measure(width, height)
        val targetHeight = view.measuredHeight
        // Android may skip animations of views with a height of 0
        view.layoutParams.height = 1
        view.visibility = View.VISIBLE
        animate(view, duration ?: oneDpPerMillisecond(view, targetHeight)) { time ->
            view.layoutParams.height = if (time == 1f) ViewGroup.LayoutParams.WRAP_CONTENT else (targetHeight * time).toInt()
            view.requestLayout()
        }
    }

    private fun collapse(view: View, duration: Long?) {
        val initialHeight = view.measuredHeight
        animate(view, duration ?: oneDpPerMillisecond(view, initialHeight)) { time ->
            if (time == 1f) {
                view.visibility = View.GONE
            } else {
                view.layoutParams.height = initialHeight - (initialHeight * time).toInt()
                view.requestLayout()
            }
        }
    }

    private fun oneDpPerMillisecond(view: View, height: Int) = (height / view.resources.displayMetrics.density).toLong()

    private fun animate(view: View, duration: Long, onTime: (Float) -> Unit) {
        val animation = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, transformation: Transformation?) = onTime(interpolatedTime)

            override fun willChangeBounds() = true
        }
        animation.duration = duration
        view.startAnimation(animation)
    }
}
