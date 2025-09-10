package com.app.minivac.ui.fragments;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.app.minivac.R;
import com.app.minivac.controller.TripController;
import com.app.minivac.data.Trip;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class TripDetailsFragment extends Fragment {

    private Trip detailsTrip = null;

    private TextView txtTripDetailsTitle, txtDepartureDate,
            txtReturnDate, txtPassengers, txtVehicle, txtAlarmCheck;

    private Button btnSubmitEdits;

    public TripDetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_trip_details, container, false);

        // Bind views
        btnSubmitEdits = view.findViewById(R.id.btnSubmitEdits);
        txtTripDetailsTitle = view.findViewById(R.id.txtTripDetailsTitle);
        txtDepartureDate = view.findViewById(R.id.txtDepartureDate);
        txtReturnDate = view.findViewById(R.id.txtReturnDate);
        txtVehicle = view.findViewById(R.id.txtVehicle);
        txtPassengers = view.findViewById(R.id.txtPassengers);
        txtAlarmCheck = view.findViewById(R.id.txtAlarmCheck);

        btnSubmitEdits.setOnClickListener(v -> {
            saveTrip(view);
        });

        // If editing existing trip
        if (getArguments() != null && getArguments().containsKey("trip_id")) {
            int tripId = getArguments().getInt("trip_id", -1);
            if (tripId != -1) {
                TripController controller = new TripController(requireContext());
                controller.getAllTrips(trips -> {
                    for (Trip t : trips) {
                        if (t.id == tripId) {
                            detailsTrip = t;
                            break;
                        }
                    }

                    if (detailsTrip != null) {
                        prefillFields(view, detailsTrip);
                    }
                });
            }
        }


        return view;
    }


    private void saveTrip(View view) {

        try {
            JSONArray todoArray = new JSONArray();
            LinearLayout todoContainer = view.findViewById(R.id.todoContainer);

            for (int i = 0; i < todoContainer.getChildCount(); i++) {
                View row = todoContainer.getChildAt(i);
                if (row instanceof LinearLayout) {
                    LinearLayout rowLayout = (LinearLayout) row;

                    String todoText = "";
                    boolean isChecked = false;

                    for (int j = 0; j < rowLayout.getChildCount(); j++) {
                        View child = rowLayout.getChildAt(j);
                        if (child instanceof EditText) {
                            todoText = ((EditText) child).getText().toString().trim();
                        } else if (child instanceof CheckBox) {
                            isChecked = ((CheckBox) child).isChecked();
                        }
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


            TripController controller = new TripController(requireContext());

            // Update existing trip
            detailsTrip.todoItems = todoJson;

            controller.updateTrip(detailsTrip, () -> {
                // ذخیره با موفقیت انجام شد!
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "سفر با موفقیت ویرایش شد", Toast.LENGTH_SHORT).show();
                   // NavHostFragment.findNavController(this).navigateUp();
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                });
            });

        } catch (RuntimeException e) {
            Toast.makeText(requireContext(),  "بروز خطا در ثبت تغییرات: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

    }



    private void prefillFields(View view, Trip trip) {

        txtTripDetailsTitle.setText(trip.title);

        txtDepartureDate.setText(trip.departureDate);
        txtReturnDate.setText(trip.returnDate);

        if(trip.passengers == 0){
            txtPassengers.setVisibility(View.GONE);
        }else{
            String passengers = trip.passengers + " همسفر";
            txtPassengers.setText(passengers);
        }

        if(trip.vehicle != null && !trip.vehicle.isEmpty()){
            String alarmCheckMessage = "با " + trip.vehicle;
            txtVehicle.setText(alarmCheckMessage);
        }else{
            txtVehicle.setVisibility(View.GONE);
        }

        String alarmCheckMessage = trip.alarm ? "همراه با نوتیف یادآوری" : "نوتیف یادآوری انتخاب نشده";
        txtAlarmCheck.setText(alarmCheckMessage);



        // Deserialize todoItems JSON
        try {
            JSONArray todoArray = new JSONArray(trip.todoItems);
            LinearLayout todoContainer = view.findViewById(R.id.todoContainer);

            for (int i = 0; i < todoArray.length(); i++) {
                JSONObject itemObject = todoArray.getJSONObject(i);
                String itemText = itemObject.getString("text");
                boolean isChecked = itemObject.optBoolean("checked", false);

                // Create row layout
                LinearLayout rowLayout = new LinearLayout(requireContext());
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setGravity(Gravity.CENTER_VERTICAL);

                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                int marginInDp = 2;
                float scale = getResources().getDisplayMetrics().density;
                rowParams.topMargin = (int) (marginInDp * scale + 0.5f);
                rowLayout.setLayoutParams(rowParams);

                // Create EditText
                EditText newEditText = new EditText(requireContext());
                LinearLayout.LayoutParams editTextParams = new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f
                );

                newEditText.setLayoutParams(editTextParams);
                newEditText.setText(itemText);
                newEditText.setTextSize(14);
                newEditText.setBackgroundColor(requireContext().getColor(R.color.colorTopBar));
                newEditText.setTextDirection(View.TEXT_DIRECTION_RTL);
                newEditText.setPadding(16, 8, 16, 8);

                // Create CheckBox
                CheckBox checkBox = new CheckBox(requireContext());
                checkBox.setChecked(isChecked);
                LinearLayout.LayoutParams checkBoxParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                checkBox.setLayoutParams(checkBoxParams);
                checkBox.setButtonDrawable(R.drawable.checkbox_large);
                checkBox.setTextSize(28);
                checkBox.setOnCheckedChangeListener((buttonView, isChecked1) -> {
                    btnSubmitEdits.setAlpha(1);
                    btnSubmitEdits.setEnabled(true);
                });

                // Add views to row
                rowLayout.addView(newEditText);
                rowLayout.addView(checkBox);

                // Add row to container
                todoContainer.addView(rowLayout);
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(),  "بروز خطا در بارگذاری: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

    }
}
