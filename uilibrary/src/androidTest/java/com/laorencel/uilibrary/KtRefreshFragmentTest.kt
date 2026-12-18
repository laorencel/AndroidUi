package com.laorencel.uilibrary

import androidx.databinding.ViewDataBinding
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.laorencel.uilibrary.ui.KtRefreshFragment
import com.laorencel.uilibrary.ui.KtViewModel
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KtRefreshFragmentTest {
    @Test
    fun createView_initializesBaseBinding() {
        ActivityScenario.launch(FragmentActivity::class.java).onActivity { activity ->
            val fragment = TestRefreshFragment()
            activity.supportFragmentManager.beginTransaction()
                .add(android.R.id.content, fragment)
                .commitNow()

            assertNotNull(fragment.view)
        }
    }

    class TestRefreshFragment : KtRefreshFragment<ViewDataBinding, KtViewModel>() {
        override fun layoutID(): Int = R.layout.activity_test
    }
}
