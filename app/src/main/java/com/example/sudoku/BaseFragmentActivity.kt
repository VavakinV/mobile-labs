package com.example.sudoku
import android.widget.FrameLayout
import androidx.fragment.app.FragmentActivity

open class BaseFragmentActivity : FragmentActivity() {

    override fun setContentView(layoutResID: Int) {
        val wrapper = FrameLayout(this)

        val padding = (20 * resources.displayMetrics.density).toInt()
        wrapper.setPadding(0, padding, 0, padding)

        layoutInflater.inflate(layoutResID, wrapper, true)

        super.setContentView(wrapper)
    }
}
