package com.app.minivac.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Trip {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String departureDate;
    public String returnDate;
    public String vehicle;
    public int passengers;
    public boolean alarm;
    public int alarmId;
    public String todoItems; // store as JSON string
}
