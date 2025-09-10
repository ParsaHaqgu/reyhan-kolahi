package com.app.minivac.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.app.minivac.data.AppDatabase;
import com.app.minivac.data.SimpleCallback;
import com.app.minivac.data.Trip;
import com.app.minivac.data.TripDao;
import com.app.minivac.data.TripsCallback;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class TripController {
    private final TripDao tripDao;
    private final Executor executor;
    private final Handler mainHandler;

    public TripController(Context context) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        AppDatabase db = AppDatabase.getInstance(context, userId);
        this.tripDao = db.tripDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void addTrip(final Trip trip, final SimpleCallback callback) {
        executor.execute(() -> {
            tripDao.insert(trip);
            if (callback != null) {
                mainHandler.post(callback::onComplete);
            }
        });
    }


    public void updateTrip(final Trip trip, final SimpleCallback callback) {
        executor.execute(() -> {
            tripDao.update(trip);
            if (callback != null) {
                mainHandler.post(callback::onComplete);
            }
        });
    }

    public void deleteTrip(final Trip trip, final SimpleCallback callback) {
        executor.execute(() -> {
            tripDao.delete(trip);
            if (callback != null) {
                mainHandler.post(callback::onComplete);
            }
        });
    }

    /**
     * Loads all trips asynchronously and returns result on the main thread.
     * @param callback Callback to receive the list of trips
     */
    public void getAllTrips(final TripsCallback callback) {
        executor.execute(() -> {
            List<Trip> trips = tripDao.getAllTrips();
            mainHandler.post(() -> callback.onTripsLoaded(trips));
        });
    }


}
