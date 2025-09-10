package com.app.minivac.data;

import java.util.List;

public interface TripsCallback {
    void onTripsLoaded(List<Trip> trips);
}
