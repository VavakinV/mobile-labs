package com.example.sudoku

import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity

open class BaseActivity : ComponentActivity() {

    override fun setContentView(view: View?) {
        if (view == null) {
            super.setContentView(null)
            return
        }

        val wrapper = FrameLayout(this)

        val verticalPadding = TypedValue
            .applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20f, resources.displayMetrics)
            .toInt()

        wrapper.setPadding(0, verticalPadding, 0, verticalPadding)

        wrapper.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        super.setContentView(wrapper)
    }

    override fun setContentView(layoutResID: Int) {
        val view = layoutInflater.inflate(layoutResID, null)
        setContentView(view)
    }
}
