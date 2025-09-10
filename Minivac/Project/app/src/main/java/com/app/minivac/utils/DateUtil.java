package com.app.minivac.utils;

import android.util.Log;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;

public class DateUtil {


    public static int getDaysBetweenShamsi(String startShamsi, String endShamsi) {
        try {
            // Parse start
            String[] startParts = startShamsi.split("/");
            PersianDate startPersian = new PersianDate()
                    .setShYear(Integer.parseInt(startParts[0]))
                    .setShMonth(Integer.parseInt(startParts[1]))
                    .setShDay(Integer.parseInt(startParts[2]));

            Calendar startCal = Calendar.getInstance();
            startCal.set(startPersian.getGrgYear(), startPersian.getGrgMonth(), startPersian.getGrgDay());
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            startCal.set(Calendar.MILLISECOND, 0);

            // Parse end
            String[] endParts = endShamsi.split("/");
            PersianDate endPersian = new PersianDate()
                    .setShYear(Integer.parseInt(endParts[0]))
                    .setShMonth(Integer.parseInt(endParts[1]))
                    .setShDay(Integer.parseInt(endParts[2]));

            Calendar endCal = Calendar.getInstance();
            endCal.set(endPersian.getGrgYear(), endPersian.getGrgMonth(), endPersian.getGrgDay());
            endCal.set(Calendar.HOUR_OF_DAY, 0);
            endCal.set(Calendar.MINUTE, 0);
            endCal.set(Calendar.SECOND, 0);
            endCal.set(Calendar.MILLISECOND, 0);

            long millisDiff = endCal.getTimeInMillis() - startCal.getTimeInMillis();
            int daysDiff = (int) (millisDiff / (1000 * 60 * 60 * 24));

            return daysDiff;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }






    public static String convertToFullPersianDate(String shamsiDate) {
        try {
            String[] parts = shamsiDate.split("/");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);

            PersianDate date = new PersianDate();
            date.setShYear(year);
            date.setShMonth(month);
            date.setShDay(day);

            PersianDateFormat format = new PersianDateFormat("l j F Y"); // Like: یکشنبه 1 شهریور 1404
            return format.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return "تاریخ نامعتبر";
        }
    }



    public static boolean isShamsiDateAfter(String dateA, String dateB) {
        try {
            String[] aParts = dateA.split("/");
            String[] bParts = dateB.split("/");

            PersianDate a = new PersianDate()
                    .setShYear(Integer.parseInt(aParts[0]))
                    .setShMonth(Integer.parseInt(aParts[1]))
                    .setShDay(Integer.parseInt(aParts[2]));

            PersianDate b = new PersianDate()
                    .setShYear(Integer.parseInt(bParts[0]))
                    .setShMonth(Integer.parseInt(bParts[1]))
                    .setShDay(Integer.parseInt(bParts[2]));

            Calendar calA = Calendar.getInstance();
            calA.set(a.getGrgYear(), a.getGrgMonth() - 1, a.getGrgDay());

            Calendar calB = Calendar.getInstance();
            calB.set(b.getGrgYear(), b.getGrgMonth() - 1, b.getGrgDay());

            return calA.after(calB);

        } catch (Exception e) {
            e.printStackTrace();
            return false; // In case of parsing issues
        }
    }



}
