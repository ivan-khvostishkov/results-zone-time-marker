package org3.sport.timemarker.v1

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

/**
 * SQLite storage of markers. The schema and database name are unchanged since v0.7 so that
 * markers recorded by older versions of the app survive the upgrade.
 */
class ItemsStore(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE ($MARK_TIMESTAMP BIGINT, $FLAG TEXT, $PRECISION BIGINT);"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.i(TAG, "Upgrade data from version $oldVersion to version $newVersion")
        if (oldVersion < 4) {
            db.execSQL(
                "ALTER TABLE $TABLE ADD COLUMN $FLAG TEXT NOT NULL DEFAULT '${Flag.NONE.storageId}'"
            )
        }
    }

    /** All markers, newest first. */
    fun queryAll(): List<Marker> {
        val result = ArrayList<Marker>()
        readableDatabase.query(
            TABLE, arrayOf(MARK_TIMESTAMP, PRECISION, FLAG),
            null, null, null, null, "$MARK_TIMESTAMP DESC",
        ).use { c ->
            val ts = c.getColumnIndexOrThrow(MARK_TIMESTAMP)
            val pr = c.getColumnIndexOrThrow(PRECISION)
            val fl = c.getColumnIndexOrThrow(FLAG)
            while (c.moveToNext()) {
                result += Marker(c.getLong(ts), c.getLong(pr), Flag.fromStorageId(c.getString(fl)))
            }
        }
        return result
    }

    fun insert(marker: Marker) {
        writableDatabase.insert(TABLE, null, ContentValues().apply {
            put(MARK_TIMESTAMP, marker.timestamp)
            put(PRECISION, marker.precision)
            put(FLAG, marker.flag.storageId)
        })
    }

    fun updateFlag(marker: Marker, flag: Flag) {
        writableDatabase.update(
            TABLE, ContentValues().apply { put(FLAG, flag.storageId) },
            "$MARK_TIMESTAMP = ?", arrayOf(marker.timestamp.toString()),
        )
    }

    fun delete(marker: Marker) {
        writableDatabase.delete(TABLE, "$MARK_TIMESTAMP = ?", arrayOf(marker.timestamp.toString()))
    }

    fun clear() {
        writableDatabase.delete(TABLE, null, null)
    }

    companion object {
        private const val TAG = "TimeMarker"
        const val DATABASE_NAME = "timeMarker"
        const val DATABASE_VERSION = 4
        private const val TABLE = "item"
        private const val MARK_TIMESTAMP = "mark_timestamp"
        private const val PRECISION = "precision"
        private const val FLAG = "flag"
    }
}
