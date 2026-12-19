package org.telegram.messenger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class AlfgramHistoryDb extends SQLiteOpenHelper {

    private static final String DB_NAME = "alfgram_history.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_DELETED = "deleted_msgs";
    private static final String TABLE_EDITS = "edit_history";

    private static volatile AlfgramHistoryDb instance;

    private AlfgramHistoryDb(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    static AlfgramHistoryDb get() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        if (instance == null) {
            synchronized (AlfgramHistoryDb.class) {
                if (instance == null) {
                    try {
                        instance = new AlfgramHistoryDb(ctx);
                    } catch (Throwable ignore) {
                        return null;
                    }
                }
            }
        }
        return instance;
    }

    private int deletedWritesSincePrune;
    private int editWritesSincePrune;

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_DELETED + " (k INTEGER PRIMARY KEY, ts INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EDITS + " (k INTEGER PRIMARY KEY, txt TEXT NOT NULL, ts INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_deleted_ts ON " + TABLE_DELETED + " (ts)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_edits_ts ON " + TABLE_EDITS + " (ts)");
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        try {
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_deleted_ts ON " + TABLE_DELETED + " (ts)");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_edits_ts ON " + TABLE_EDITS + " (ts)");
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    void loadDeletedKeys(List<Long> out, int limit) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor c = db.rawQuery("SELECT k FROM " + TABLE_DELETED + " ORDER BY ts ASC LIMIT " + limit, null)) {
                while (c.moveToNext()) {
                    out.add(c.getLong(0));
                }
            }
        } catch (Throwable ignore) {
        }
    }

    void loadEditHistory(Map<Long, String> out, int limit) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor c = db.rawQuery("SELECT k, txt FROM " + TABLE_EDITS + " ORDER BY ts ASC LIMIT " + limit, null)) {
                while (c.moveToNext()) {
                    out.put(c.getLong(0), c.getString(1));
                }
            }
        } catch (Throwable ignore) {
        }
    }

    void saveDeletedKeys(List<Long> keys, int maxRows) {
        if (keys == null || keys.isEmpty()) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            long now = System.currentTimeMillis();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues(2);
                for (int i = 0; i < keys.size(); i++) {
                    cv.clear();
                    cv.put("k", keys.get(i));
                    cv.put("ts", now + i);
                    db.insertWithOnConflict(TABLE_DELETED, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
                deletedWritesSincePrune += keys.size();
                if (deletedWritesSincePrune >= 64) {
                    deletedWritesSincePrune = 0;
                    db.execSQL("DELETE FROM " + TABLE_DELETED + " WHERE k NOT IN (SELECT k FROM " + TABLE_DELETED + " ORDER BY ts DESC LIMIT " + maxRows + ")");
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable ignore) {
        }
    }

    void saveEditEntry(long key, String text, int maxRows) {
        if (text == null || text.isEmpty()) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues cv = new ContentValues(3);
            cv.put("k", key);
            cv.put("txt", text);
            cv.put("ts", System.currentTimeMillis());
            db.insertWithOnConflict(TABLE_EDITS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            if (++editWritesSincePrune >= 64) {
                editWritesSincePrune = 0;
                db.execSQL("DELETE FROM " + TABLE_EDITS + " WHERE k NOT IN (SELECT k FROM " + TABLE_EDITS + " ORDER BY ts DESC LIMIT " + maxRows + ")");
            }
        } catch (Throwable ignore) {
        }
    }
}
