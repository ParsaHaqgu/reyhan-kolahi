package com.app.minivac.data;

import android.content.Context;
import android.util.Log;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Trip.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract TripDao tripDao();

    public static AppDatabase getInstance(Context context, String userId) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    String dbName = "trip_db_" + userId;
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, dbName)
                            .fallbackToDestructiveMigrationFrom(true, 1)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Reset INSTANCE when user logs out.
     */
    public static void clearInstance() {
        INSTANCE = null;
    }
}
