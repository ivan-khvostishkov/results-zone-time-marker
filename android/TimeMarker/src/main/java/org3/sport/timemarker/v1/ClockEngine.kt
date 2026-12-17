package org3.sport.timemarker.v1

import android.annotation.SuppressLint
import android.location.GnssStatus
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import net.nosocial.clock.HighPrecisionClock
import net.nosocial.clock.PreciseNow
import net.nosocial.clock.SynchronizingClock
import net.nosocial.clock.SystemClock
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

enum class SyncSource { NONE, NTP, GPS }

/**
 * High precision clock synchronized with NTP and/or GPS.
 *
 * Precision is measured as half of the largest interval between two consecutive clock
 * "tick-tocks", so a dedicated thread ticks the clock every few milliseconds while the
 * app is in the foreground.
 */
class ClockEngine(private val locationManager: LocationManager?) {

    private val syncClock = SynchronizingClock(SystemClock())
    private val clock = HighPrecisionClock(syncClock)

    private val ntpEnabled = AtomicBoolean(false)
    private var gpsEnabled = false

    @Volatile private var running = false
    @Volatile private var tickerThread: Thread? = null
    @Volatile private var ntpThread: Thread? = null

    private val lastSource = AtomicReference(SyncSource.NONE)
    @Volatile var satellites: Int = 0
        private set

    init {
        resetPrecision()
    }

    val lastSyncSource: SyncSource get() = lastSource.get()

    /** Milliseconds since the last successful sync, or null if never synced. */
    fun timeFromLastSync(): Long? =
        if (lastSource.get() == SyncSource.NONE) null else clock.timeFromLastSync()

    fun preciseNow(): PreciseNow = clock.preciseNow()

    fun isPrecisionAccurate(sync: ClockSync): Boolean =
        clock.isPrecisionAccumulated() &&
            (sync == ClockSync.OFF || (timeFromLastSync() ?: Long.MAX_VALUE) <= ALLOWED_TIME_FROM_LAST_SYNC)

    /** Captures the current moment as precisely as possible. */
    fun mark(sync: ClockSync): Marker {
        clock.tickTock()
        val now = clock.preciseNow()
        return Marker(now.time, if (isPrecisionAccurate(sync)) now.precision else 0)
    }

    fun start() {
        if (running) return
        running = true
        resetPrecision()
        tickerThread = Thread({
            while (running && tickerThread === Thread.currentThread()) {
                clock.tickTock()
                try {
                    Thread.sleep(TICK_INTERVAL_MS)
                } catch (_: InterruptedException) {
                    break
                }
            }
        }, "clock-ticker").apply { priority = Thread.MAX_PRIORITY }
        ntpThread = Thread(::ntpLoop, "ntp-sync")
        tickerThread?.start()
        ntpThread?.start()
    }

    fun stop() {
        running = false
        tickerThread?.interrupt()
        ntpThread?.interrupt()
        tickerThread = null
        ntpThread = null
        setGpsEnabled(false)
    }

    fun apply(sync: ClockSync, gpsPermitted: Boolean) {
        ntpEnabled.set(sync.usesNtp)
        setGpsEnabled(sync.usesGps && gpsPermitted && running)
        if (!sync.usesNtp && !sync.usesGps) lastSource.set(SyncSource.NONE)
    }

    fun isGpsProviderEnabled(): Boolean =
        locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true

    private fun resetPrecision() {
        clock.tickTock()
        clock.reset()
        clock.tickTock()
    }

    private fun ntpLoop() {
        val pool = mutableListOf("0.pool.ntp.org", "1.pool.ntp.org", "2.pool.ntp.org", "3.pool.ntp.org")
        while (running && ntpThread === Thread.currentThread()) {
            var nextSync = 30_000L
            if (ntpEnabled.get()) {
                val client = SntpClient()
                pool.shuffle()
                if (pool.any { client.requestTime(it, 5000) }) {
                    clock.sync(
                        client.ntpTime + android.os.SystemClock.elapsedRealtime() - client.ntpTimeReference
                    )
                    clock.addSyncDelay(client.roundTripTime.toInt())
                    lastSource.set(SyncSource.NTP)
                    Log.d(TAG, "NTP sync, round trip ${client.roundTripTime} ms")
                } else {
                    Log.d(TAG, "NTP request failed from all servers")
                    // Make sure two attempts happen within ALLOWED_TIME_FROM_LAST_SYNC.
                    nextSync = 10_000L
                }
            }
            try {
                Thread.sleep(nextSync)
            } catch (_: InterruptedException) {
                break
            }
        }
    }

    private val locationListener = LocationListener { location ->
        clock.sync(location.time)
        lastSource.set(SyncSource.GPS)
    }

    private val gnssCallback = object : GnssStatus.Callback() {
        override fun onSatelliteStatusChanged(status: GnssStatus) {
            satellites = (0 until status.satelliteCount).count { status.usedInFix(it) }
        }
    }

    @SuppressLint("MissingPermission") // Checked by the caller via gpsPermitted.
    private fun setGpsEnabled(enable: Boolean) {
        val lm = locationManager ?: return
        if (enable == gpsEnabled) return
        gpsEnabled = enable
        try {
            if (enable) {
                lm.registerGnssStatusCallback(gnssCallback, null)
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 0L, 0f, locationListener, Looper.getMainLooper()
                )
            } else {
                lm.unregisterGnssStatusCallback(gnssCallback)
                lm.removeUpdates(locationListener)
                satellites = 0
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "GPS sync unavailable", e)
            gpsEnabled = false
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "GPS provider unavailable", e)
            gpsEnabled = false
        }
    }

    companion object {
        private const val TAG = "TimeMarker"
        const val ALLOWED_TIME_FROM_LAST_SYNC = 60_000L
        private const val TICK_INTERVAL_MS = 2L
    }
}
