package org3.sport.timemarker.v1

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Drives the app through its main screens and saves store-ready screenshots to
 * /sdcard/Android/data/<applicationId>/files/screenshots (pulled by CI).
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val device: UiDevice = UiDevice.getInstance(instrumentation)
    private lateinit var outDir: File

    @Before
    fun setUp() {
        outDir = File(context.getExternalFilesDir(null), "screenshots").apply {
            deleteRecursively()
            mkdirs()
        }
        device.executeShellCommand("cmd uimode night no")
        seedPreferences()
        seedMarkers()
    }

    @After
    fun tearDown() {
        device.executeShellCommand("cmd uimode night no")
    }

    @Test
    fun captureScreenshots() {
        ActivityScenario.launch(MainActivity::class.java).use {
            device.wait(Until.hasObject(By.desc("Mark")), TIMEOUT)
            // Let the precision accumulate and the NTP sync happen (shows "NTP · Ns ago").
            device.wait(Until.hasObject(By.textContains("ago")), 40_000L)
            Thread.sleep(1500)
            snap("1_main")

            device.findObject(By.text(firstMarkerTime))?.longClick()
            device.wait(Until.hasObject(By.text("Flag this marker")), TIMEOUT)
            Thread.sleep(800)
            snap("2_flag_marker")
            device.pressBack()
            device.wait(Until.gone(By.text("Flag this marker")), TIMEOUT)
            Thread.sleep(500)

            device.findObject(By.desc("Settings")).click()
            device.wait(Until.hasObject(By.text("Clock sync")), TIMEOUT)
            Thread.sleep(800)
            snap("3_settings")

            val about = device.findObject(By.scrollable(true))
                ?.scrollUntil(Direction.DOWN, Until.findObject(By.text("About")))
                ?: device.findObject(By.text("About"))
            about.click()
            device.wait(Until.hasObject(By.text("Version")), TIMEOUT)
            Thread.sleep(800)
            snap("4_about")

            // Back to the main screen.
            // System back (no touches: a tap on the clock header would record a marker).
            repeat(2) {
                if (!device.hasObject(By.text("MARK"))) {
                    device.pressBack()
                    Thread.sleep(1000)
                }
            }
            device.wait(Until.hasObject(By.text("MARK")), TIMEOUT)

            device.executeShellCommand("cmd uimode night yes")
            Thread.sleep(2500)
            snap("5_main_dark")
        }
    }

    private fun snap(name: String) {
        device.waitForIdle()
        device.takeScreenshot(File(outDir, "$name.png"))
    }

    private fun seedPreferences() {
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
            .edit()
            .putBoolean(SettingsRepository.KEY_VOLUME_MARK, true)
            .putString(SettingsRepository.KEY_CLOCK_SYNC, ClockSync.NTP.value)
            .putBoolean(SettingsRepository.KEY_TICK_SOUND, false)
            .putBoolean(SettingsRepository.KEY_MARK_SOUND, false)
            .commit()
    }

    private lateinit var firstMarkerTime: String

    /** A plausible race: a start, some intermediate passes and finishers. */
    private fun seedMarkers() {
        val store = ItemsStore(context)
        store.clear()
        val start = System.currentTimeMillis() - 47 * 60_000L
        val offsets = listOf(
            0L to Flag.GREEN,
            612_418L to Flag.NONE,
            1_204_975L to Flag.BLUE,
            1_811_302L to Flag.NONE,
            2_398_641L to Flag.YELLOW,
            2_754_087L to Flag.RED,
            2_755_310L to Flag.NONE,
        )
        val precisions = listOf(3L, 2L, 4L, 2L, 3L, 2L, 3L)
        offsets.forEachIndexed { i, (offset, flag) ->
            store.insert(Marker(start + offset, precisions[i], flag))
        }
        firstMarkerTime = DateFormats.listTime().format(java.util.Date(start + offsets[4].first))
        store.close()
    }

    companion object {
        private const val TIMEOUT = 10_000L
    }
}
