package org.telegram.messenger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.telegram.tgnet.tl.TL_stories;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class AlfgramHistoryDb extends SQLiteOpenHelper {

    private static final String DB_NAME = "alfgram_history.db";
    private static final int DB_VERSION = 2;
    private static final String TABLE_DELETED = "deleted_msgs";
    private static final String TABLE_EDITS = "edit_history";
    private static final String TABLE_STORY_VIEWS = "story_views";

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
    private int storyWritesSincePrune;

    private void ensureTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_DELETED + " (k INTEGER PRIMARY KEY, ts INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EDITS + " (k INTEGER PRIMARY KEY, txt TEXT NOT NULL, ts INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_deleted_ts ON " + TABLE_DELETED + " (ts)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_edits_ts ON " + TABLE_EDITS + " (ts)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_STORY_VIEWS + " ("
                + "account INTEGER NOT NULL, "
                + "story_id INTEGER NOT NULL, "
                + "user_id INTEGER NOT NULL, "
                + "view_date INTEGER NOT NULL, "
                + "flags INTEGER NOT NULL DEFAULT 0, "
                + "cached_at INTEGER NOT NULL, "
                + "PRIMARY KEY (account, story_id, user_id))");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_story_views_acct_story ON " + TABLE_STORY_VIEWS + " (account, story_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_story_views_cached_at ON " + TABLE_STORY_VIEWS + " (cached_at)");
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        ensureTables(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        try {
            ensureTables(db);
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            ensureTables(db);
        } catch (Throwable ignore) {
        }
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

    void saveStoryViews(int account, int storyId, List<TL_stories.StoryView> views, int maxStoriesPerAccount) {
        if (storyId <= 0 || views == null || views.isEmpty()) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            long now = System.currentTimeMillis();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues(6);
                for (int i = 0; i < views.size(); i++) {
                    TL_stories.StoryView v = views.get(i);
                    if (v == null || v.user_id <= 0) continue;
                    int flags = 0;
                    if (v.blocked) flags |= 1;
                    if (v.blocked_my_stories_from) flags |= 2;
                    cv.clear();
                    cv.put("account", account);
                    cv.put("story_id", storyId);
                    cv.put("user_id", v.user_id);
                    cv.put("view_date", v.date);
                    cv.put("flags", flags);
                    cv.put("cached_at", now);
                    db.insertWithOnConflict(TABLE_STORY_VIEWS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
                if (++storyWritesSincePrune >= 32) {
                    storyWritesSincePrune = 0;
                    db.execSQL(
                            "DELETE FROM " + TABLE_STORY_VIEWS + " WHERE account = ? AND story_id NOT IN ("
                                    + "SELECT story_id FROM " + TABLE_STORY_VIEWS
                                    + " WHERE account = ? GROUP BY story_id ORDER BY MAX(cached_at) DESC LIMIT ?)",
                            new Object[]{account, account, maxStoriesPerAccount}
                    );
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable ignore) {
        }
    }

    void loadStoryViews(int account, int storyId, List<TL_stories.StoryView> out) {
        if (storyId <= 0 || out == null) return;
        try {
            SQLiteDatabase db = getReadableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT user_id, view_date, flags FROM " + TABLE_STORY_VIEWS
                            + " WHERE account = ? AND story_id = ? ORDER BY view_date DESC",
                    new String[]{String.valueOf(account), String.valueOf(storyId)}
            )) {
                while (c.moveToNext()) {
                    TL_stories.TL_storyView sv = new TL_stories.TL_storyView();
                    sv.user_id = c.getLong(0);
                    sv.date = c.getInt(1);
                    int flags = c.getInt(2);
                    sv.blocked = (flags & 1) != 0;
                    sv.blocked_my_stories_from = (flags & 2) != 0;
                    out.add(sv);
                }
            }
        } catch (Throwable ignore) {
        }
    }
}
