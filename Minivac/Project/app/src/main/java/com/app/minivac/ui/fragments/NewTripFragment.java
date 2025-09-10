package com.app.minivac.ui.fragments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.app.minivac.ui.customviews.HorizontalNumberPicker;
import com.app.minivac.R;
import com.app.minivac.controller.TripController;
import com.app.minivac.data.Trip;
import com.app.minivac.utils.DateUtil;
import com.app.minivac.controller.NotificationController;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import ir.hamsaa.persiandatepicker.PersianDatePickerDialog;
import ir.hamsaa.persiandatepicker.api.PersianPickerDate;
import ir.hamsaa.persiandatepicker.api.PersianPickerListener;
import saman.zamani.persiandate.PersianDate;

public class NewTripFragment extends Fragment {

    private Trip editingTrip = null;

    private String returnDate;
    private String departureDate;

    private boolean alarmChecked = false;
    private int alarmId = 0;

    private EditText txtTripTitle, txtVehicle;
    private Button btnDepartureDate;
    private Button btnReturnDate;
    private ImageButton btnAlarmUnCheck;
    private ImageButton btnAlarmCheck;
    private HorizontalNumberPicker numberPickerPassengers;

    private LinearLayout todoContainer;
    private Calendar scheduledCalendar;
    private NotificationController notificationController;
    private ActivityResultLauncher<String> permissionLauncher;

    private final PersianDate persianDate = new PersianDate();

    public NewTripFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_new_trip, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Context context = requireContext();

        scheduledCalendar = Calendar.getInstance();
        notificationController = new NotificationController(context);

        txtTripTitle = view.findViewById(R.id.txtTripTitle);
        btnDepartureDate = view.findViewById(R.id.btnDepartureDate);
        btnReturnDate = view.findViewById(R.id.btnReturnDate);
        txtVehicle = view.findViewById(R.id.txtVehicle);
        ImageButton btnCreateTodoList = view.findViewById(R.id.btnCreateTodoList);
        btnAlarmUnCheck = view.findViewById(R.id.btnAlarmUnCheck);
        btnAlarmCheck = view.findViewById(R.id.btnAlarmCheck);
        Button btnSubmit = view.findViewById(R.id.btnSubmit);
        numberPickerPassengers = view.findViewById(R.id.numberPickerPassengers);
        todoContainer = view.findViewById(R.id.todoContainer);

        numberPickerPassengers.setMinValue(0);
        numberPickerPassengers.setMaxValue(20);


        btnAlarmCheck.setOnClickListener(v -> {
            alarmChecked = true;
            btnAlarmCheck.setBackgroundColor(getColor(context, R.color.colorTopBar));
            btnAlarmUnCheck.setBackgroundColor(getColor(context, R.color.colorTopBarLight));
        });

        btnAlarmUnCheck.setOnClickListener(v -> {
            alarmChecked = false;
            btnAlarmCheck.setBackgroundColor(getColor(context, R.color.colorTopBarLight));
            btnAlarmUnCheck.setBackgroundColor(getColor(context, R.color.colorTopBar));
        });

        btnDepartureDate.setOnClickListener(v -> showPersianDatePickerDialog(context, departureDate, date -> {
            departureDate = date;
            btnDepartureDate.setText(date);
        }));

        btnReturnDate.setOnClickListener(v -> showPersianDatePickerDialog(context, returnDate, date -> {
            returnDate = date;
            btnReturnDate.setText(date);
        }));

        btnCreateTodoList.setOnClickListener(v -> addTodoRow(context));

        btnSubmit.setOnClickListener(v -> {
            if (txtTripTitle.getText().toString().isEmpty()) {
                Toast.makeText(context, "لطفا عنوان سفر را وارد کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            if (departureDate == null || departureDate.trim().isEmpty()) {
                Toast.makeText(context, "لطفا تاریخ رفت را انتخاب کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            if (DateUtil.isShamsiDateAfter(departureDate, returnDate)) {
                Toast.makeText(context, "تاریخ برگشت نمی تواند قبل از تاریخ رفت باشد", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && alarmChecked) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(context, "برای ارسال نوتیف باید دسترسی داده شود", Toast.LENGTH_SHORT).show();
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                    return;
                }
            }

            saveTrip(context);


        });

        setupPermissionLauncher();

        // If editing existing trip
        if (getArguments() != null && getArguments().containsKey("trip_id")) {
            int tripId = getArguments().getInt("trip_id", -1);
            if (tripId != -1) {
                TripController controller = new TripController(context);
                controller.getAllTrips(trips -> {
                    for (Trip t : trips) {
                        if (t.id == tripId) {
                            editingTrip = t;
                            break;
                        }
                    }

                    if (editingTrip != null) {
                        prefillFields(context, editingTrip);
                    }
                });
            }
        }

    }

    private void addTodoRow(Context context) {
        try {
            LinearLayout rowLayout = new LinearLayout(context);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.topMargin = dpToPx(16, context);
            rowLayout.setLayoutParams(rowParams);

            EditText newEditText = new EditText(context);
            newEditText.setLayoutParams(new LinearLayout.LayoutParams(0, 100, 1.0f));
            newEditText.setHint(getString(R.string.type));
            newEditText.setPadding(20, 10, 20, 10);
            newEditText.setTextSize(16);
            newEditText.setBackgroundColor(getColor(context, R.color.colorTopBar));
            newEditText.setTextDirection(View.TEXT_DIRECTION_RTL);

            ImageButton removeButton = new ImageButton(context);
            removeButton.setImageResource(R.drawable.close);
            removeButton.setBackgroundColor(getColor(context, R.color.colorTopBar));
            removeButton.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    100
            ));
            removeButton.setOnClickListener(v -> todoContainer.removeView(rowLayout));

            rowLayout.addView(removeButton);
            rowLayout.addView(newEditText);

            todoContainer.addView(rowLayout);
        } catch (Exception e) {
            Toast.makeText(context,  "بروز خطا در TODO: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showPersianDatePickerDialog(Context context, String selectedDate, DateSelectedCallback callback) {
        int year = persianDate.getShYear();
        int month = persianDate.getShMonth();
        int day = persianDate.getShDay();

        if (selectedDate != null) {
            try {
                String[] dateParts = selectedDate.split("/");
                year = Integer.parseInt(dateParts[0]);
                month = Integer.parseInt(dateParts[1]);
                day = Integer.parseInt(dateParts[2]);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        new PersianDatePickerDialog(context)
                .setPositiveButtonString("تایید")
                .setNegativeButton("انصراف")
                .setTodayButton("امروز")
                .setTodayButtonVisible(true)
                .setInitDate(year, month, day)
                .setActionTextColor(Color.GRAY)
                .setTitleType(PersianDatePickerDialog.WEEKDAY_DAY_MONTH_YEAR)
                .setShowInBottomSheet(true)
                .setListener(new PersianPickerListener() {
                    @Override
                    public void onDateSelected(@NotNull PersianPickerDate persianPickerDate) {
                        String date = persianPickerDate.getPersianYear() + "/" +
                                persianPickerDate.getPersianMonth() + "/" +
                                persianPickerDate.getPersianDay();
                        callback.onDateSelected(date);
                    }

                    @Override
                    public void onDismissed() {}
                })
                .show();
    }

    private void saveTrip(Context context) {

        String title = txtTripTitle.getText().toString().trim();
        String vehicle = txtVehicle.getText().toString().trim();
        int passengers = numberPickerPassengers.getValue();

        // Collect to-do items
        JSONArray todoArray = new JSONArray();

        for (int i = 0; i < todoContainer.getChildCount(); i++) {
            View row = todoContainer.getChildAt(i);
            if (row instanceof LinearLayout) {
                LinearLayout rowLayout = (LinearLayout) row;

                String todoText = "";
                boolean isChecked = false;

                try {
                    for (int j = 0; j < rowLayout.getChildCount(); j++) {
                        View child = rowLayout.getChildAt(j);
                        if (child instanceof EditText) {
                            todoText = ((EditText) child).getText().toString().trim();
                        } else if (child instanceof CheckBox) {
                            isChecked = ((CheckBox) child).isChecked();
                        }
                    }
                } catch (Exception e) {
                    Toast.makeText(context,  "بروز خطا در ذخیره سفر: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }

                if (!todoText.isEmpty()) {
                    JSONObject itemObject = new JSONObject();
                    try {
                        itemObject.put("text", todoText);
                        itemObject.put("checked", isChecked);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    todoArray.put(itemObject);
                }
            }
        }


        String todoJson = todoArray.toString();

        TripController controller = new TripController(context);

        if (editingTrip == null) {
            // Insert new trip
            Trip trip = new Trip();
            trip.title = title;
            trip.departureDate = departureDate;
            trip.returnDate = returnDate;
            trip.vehicle = vehicle;
            trip.passengers = passengers;
            trip.todoItems = todoJson;
            trip.alarm = alarmChecked;

            alarmId = alarmChecked ? (int) System.currentTimeMillis() & 0xFFFFFFF : 0;
            trip.alarmId = alarmId;

            if(alarmChecked){
                scheduleNotification(context, title, false);
            }

            controller.addTrip(trip, () -> {
                Toast.makeText(context, "سفر ذخیره شد", Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
            });

        } else {

            if (editingTrip.alarm) {
                cancelAllNotificationsForTrip(editingTrip.alarmId);
            }

            if (alarmChecked) {
                alarmId = (int) System.currentTimeMillis() & 0xFFFFFFF;
                editingTrip.alarmId = alarmId;
                scheduleNotification(context, title, true);
            }

            // Update existing trip
            editingTrip.title = title;
            editingTrip.departureDate = departureDate;
            editingTrip.returnDate = returnDate;
            editingTrip.vehicle = vehicle;
            editingTrip.passengers = passengers;
            editingTrip.todoItems = todoJson;
            editingTrip.alarm = alarmChecked;

            controller.updateTrip(editingTrip, () -> {
                Toast.makeText(context, "تغییرات سفر انجام شد", Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
            });
        }

    }



    private void scheduleNotification(Context context, String title, boolean checkExpired) {
        try {
            // Calculate Target Time (8:00 AM on departure date in Tehran timezone)
            scheduledCalendar.setTimeZone(TimeZone.getTimeZone("Asia/Tehran"));

            String shamsiDateTime = departureDate + " 08:00"; // Assuming departureDate is like "1403/04/15"

            // Split date and time
            String[] parts = shamsiDateTime.split(" ");
            String datePart = parts[0];
            String timePart = parts[1];

            // Split date fields
            String[] dateFields = datePart.split("/");
            int year = Integer.parseInt(dateFields[0]);
            int month = Integer.parseInt(dateFields[1]);
            int day = Integer.parseInt(dateFields[2]);

            // Split time fields
            String[] timeFields = timePart.split(":");
            int hour = Integer.parseInt(timeFields[0]);
            int minute = Integer.parseInt(timeFields[1]);

            // Create PersianDate object
            PersianDate persianDate = new PersianDate();
            persianDate.setShYear(year);
            persianDate.setShMonth(month);
            persianDate.setShDay(day);
            persianDate.setHour(hour);
            persianDate.setMinute(minute);

            // Get equivalent Gregorian Date
            Date gregorianDate = persianDate.toDate();
            scheduledCalendar.setTime(gregorianDate);

            long targetTimeMillis = scheduledCalendar.getTimeInMillis(); // This is 8:00 AM on the target day


            // --- Notification 1: 2 days before ---
            String messageTwoDaysBefore = "دو روز دیگر سفر " + title + " را در پیش دارید. آماده‌اید؟";
            scheduleRelativeNotification(context, scheduledCalendar, 2, 2, messageTwoDaysBefore, checkExpired);


            // --- Notification 2: 1 day before ---
            String messageOneDayBefore = "فردا سفر " + title + " دارید. همه چیز آماده است؟";
            scheduleRelativeNotification(context, scheduledCalendar, 1, 1, messageOneDayBefore, checkExpired);


            // --- Notification 3: On target day at 8:00 AM ---
            if(!checkExpired){
                String messageOnTargetDay = "شما برای امروز سفر " + title + " برنامه ریزی کرده اید. امیدوارم امروز سفر خوبی داشته باشید!"; // Your original message
                notificationController.scheduleNotification(
                        alarmId, // Use the base alarmId for the main event
                        targetTimeMillis,
                        getString(R.string.app_name),
                        messageOnTargetDay
                );
            }

            Toast.makeText(context, "یادآوری ها با موفقیت برنامه ریزی شدند.", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(context, "خطا در فرمت تاریخ/زمان: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(context, "خطای نامشخص در برنامه ریزی: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    public void cancelAllNotificationsForTrip(int baseAlarmId) {
        notificationController.cancelScheduledNotification(baseAlarmId + 2); // 2 days before
        notificationController.cancelScheduledNotification(baseAlarmId + 1); // 1 day before
        notificationController.cancelScheduledNotification(baseAlarmId);     // On target day
    }

    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {}
        );
    }

    private int getColor(Context context, int resId) {
        return ContextCompat.getColor(context, resId);
    }

    private int dpToPx(int dp, Context context) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public interface DateSelectedCallback {
        void onDateSelected(String date);
    }

    private void prefillFields(Context context, Trip trip) {
        txtTripTitle.setText(trip.title);
        txtVehicle.setText(trip.vehicle);
        numberPickerPassengers.setValue(trip.passengers);

        alarmChecked = trip.alarm;

        if(alarmChecked){
            btnAlarmCheck.setBackgroundColor(getColor(context, R.color.colorTopBar));
            btnAlarmUnCheck.setBackgroundColor(getColor(context,R.color.colorTopBarLight));
        }else {
            btnAlarmCheck.setBackgroundColor(getColor(context,R.color.colorTopBarLight));
            btnAlarmUnCheck.setBackgroundColor(getColor(context,R.color.colorTopBar));
        }


        departureDate = trip.departureDate;
        returnDate = trip.returnDate;

        String fullDepartureDate = DateUtil.convertToFullPersianDate(departureDate);
        String fullReturnDate = DateUtil.convertToFullPersianDate(returnDate);

        btnDepartureDate.setText(fullDepartureDate);
        btnReturnDate.setText(fullReturnDate);


        // Deserialize todoItems JSON
        try {
            JSONArray todoArray = new JSONArray(trip.todoItems);

            for (int i = 0; i < todoArray.length(); i++) {

                JSONObject itemObject = todoArray.getJSONObject(i);
                String itemText = itemObject.getString("text");

                // Same logic you used to dynamically add rows
                LinearLayout rowLayout = new LinearLayout(context);
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);

                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                int marginInDp = 16;
                float scale = getResources().getDisplayMetrics().density;
                rowParams.topMargin = (int)(marginInDp * scale + 0.5f);
                rowLayout.setLayoutParams(rowParams);

                EditText newEditText = new EditText(context);
                LinearLayout.LayoutParams editTextParams = new LinearLayout.LayoutParams(
                        0,
                        100,
                        1.0f
                );
                newEditText.setLayoutParams(editTextParams);
                newEditText.setText(itemText);
                newEditText.setTextSize(15);
                newEditText.setBackgroundColor(getColor(context, R.color.colorTopBar));
                newEditText.setTextDirection(View.TEXT_DIRECTION_RTL);

                ImageButton removeButton = new ImageButton(context);
                removeButton.setImageResource(R.drawable.close);
                removeButton.setBackgroundColor(getColor(context, R.color.colorTopBar));
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        100
                );
                removeButton.setLayoutParams(buttonParams);

                removeButton.setOnClickListener(v1 -> todoContainer.removeView(rowLayout));

                rowLayout.addView(removeButton);
                rowLayout.addView(newEditText);

                todoContainer.addView(rowLayout);
            }
        } catch (Exception e) {
            Toast.makeText(context,  "بروز خطا در بارگذاری: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }



    private void scheduleRelativeNotification(
            Context context,
            Calendar targetCalendar,
            int daysBefore,
            int alarmIdOffset,
            String message,
            boolean checkExpired
    ) {
        try {
            // Clone target time and subtract daysBefore
            Calendar notificationCalendar = (Calendar) targetCalendar.clone();
            notificationCalendar.add(Calendar.DAY_OF_MONTH, -daysBefore);
            notificationCalendar.setTimeZone(TimeZone.getTimeZone("Asia/Tehran"));

            // Save desired 8:00 AM time (preserved from original targetCalendar)
            int targetHour = targetCalendar.get(Calendar.HOUR_OF_DAY);
            int targetMinute = targetCalendar.get(Calendar.MINUTE);
            notificationCalendar.set(Calendar.HOUR_OF_DAY, targetHour);
            notificationCalendar.set(Calendar.MINUTE, targetMinute);
            notificationCalendar.set(Calendar.SECOND, 0);
            notificationCalendar.set(Calendar.MILLISECOND, 0);

            long scheduledMillis = notificationCalendar.getTimeInMillis();

            // For comparing dates (ignore time)
            Calendar todayCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"));
            todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
            todayCalendar.set(Calendar.MINUTE, 0);
            todayCalendar.set(Calendar.SECOND, 0);
            todayCalendar.set(Calendar.MILLISECOND, 0);

            Calendar notificationDateOnly = (Calendar) notificationCalendar.clone();
            notificationDateOnly.set(Calendar.HOUR_OF_DAY, 0);
            notificationDateOnly.set(Calendar.MINUTE, 0);
            notificationDateOnly.set(Calendar.SECOND, 0);
            notificationDateOnly.set(Calendar.MILLISECOND, 0);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("Asia/Tehran"));

            if (todayCalendar.getTimeInMillis() == notificationDateOnly.getTimeInMillis()) {

                // It's today
                if (checkExpired) {
                    Calendar nowTehran = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"));
                    int nowHour = nowTehran.get(Calendar.HOUR_OF_DAY);
                    int nowMinute = nowTehran.get(Calendar.MINUTE);

                    if (nowHour > 8 || (nowHour == 8 && nowMinute > 0)) {
                        // It's after 8:00 AM – skip scheduling
                        return;
                    }
                }

                // It's today, and either checkExpired is false or not yet 8:00
                long nowMillis = System.currentTimeMillis();
                long fireTime = Math.max(nowMillis + 60 * 1000, scheduledMillis);

                notificationController.scheduleNotification(
                        alarmId + alarmIdOffset,
                        fireTime,
                        getString(R.string.app_name),
                        message
                );

            }

        } catch (Exception e) {
            Toast.makeText(context, "Error scheduling relative notification: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


}
