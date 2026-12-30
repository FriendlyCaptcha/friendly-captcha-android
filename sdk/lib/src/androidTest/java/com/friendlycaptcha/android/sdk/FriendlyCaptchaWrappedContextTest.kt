package com.friendlycaptcha.android.sdk

import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * `start()` and `reset()` must reach the widget when the SDK's Context is not an Activity, see
 * https://github.com/FriendlyCaptcha/friendly-captcha-android/issues/16
 */
@RunWith(AndroidJUnit4::class)
class FriendlyCaptchaWrappedContextTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private lateinit var scenario: ActivityScenario<TestActivity>

    @Before
    fun launchActivity() {
        scenario = ActivityScenario.launch(TestActivity::class.java)
    }

    @After
    fun closeActivity() {
        scenario.close()
    }

    @Test
    fun startAndResetFromMainThread() {
        val (widget, webView) = createRecordingWidget()

        instrumentation.runOnMainSync {
            widget.start()
            widget.reset()
        }

        awaitMessage(webView, "frc:widget.start")
        awaitMessage(webView, "frc:widget.reset")
    }

    @Test
    fun startAndResetFromBackgroundThread() {
        val (widget, webView) = createRecordingWidget()

        // Test methods don't run on the main thread.
        widget.start()
        widget.reset()

        awaitMessage(webView, "frc:widget.start")
        awaitMessage(webView, "frc:widget.reset")
    }

    /** Creates a ready widget whose page records the messages from the app instead of acting on them. */
    private fun createRecordingWidget(): Pair<FriendlyCaptchaWidgetHandle, WebView> {
        lateinit var widget: FriendlyCaptchaWidgetHandle
        scenario.onActivity { activity ->
            // Wrapped the way a themed view or a Hilt Fragment would, so it is not an Activity itself.
            val context = ContextThemeWrapper(activity, android.R.style.Theme_DeviceDefault)
            widget = FriendlyCaptchaSDK(context).createWidget("some_sitekey")
            // The WebView only runs the page once it is attached to a window.
            activity.setContentView(widget.view)
        }
        waitFor("the widget to be ready") { widget.id.isNotEmpty() }

        val webView = findWebView(widget.view)!!
        evaluate(webView, "window.received = []; window.receiveMessage = function (m) { window.received.push(decodeURIComponent(m)); };")
        return widget to webView
    }

    private fun awaitMessage(webView: WebView, type: String) {
        waitFor("the page to receive $type") { evaluate(webView, "window.received.join()").contains(type) }
    }

    private fun findWebView(view: View): WebView? {
        if (view is WebView) return view
        if (view !is ViewGroup) return null
        return (0 until view.childCount).firstNotNullOfOrNull { findWebView(view.getChildAt(it)) }
    }

    private fun evaluate(webView: WebView, script: String): String {
        val latch = CountDownLatch(1)
        var result = ""
        instrumentation.runOnMainSync {
            webView.evaluateJavascript(script) {
                result = it
                latch.countDown()
            }
        }
        if (!latch.await(5, TimeUnit.SECONDS)) fail("Timed out evaluating JavaScript")
        return result
    }

    private fun waitFor(description: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) fail("Timed out waiting for $description")
            Thread.sleep(50)
        }
    }
}
