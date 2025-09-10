package com.app.minivac.ui.adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.app.minivac.R;
import com.app.minivac.controller.NotificationController;
import com.app.minivac.controller.TripController;
import com.app.minivac.data.Trip;
import com.app.minivac.utils.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private List<Trip> tripList;
    private final Context context;
    private final TripController controller;
    private final OnTripClickListener listener;

    public TripAdapter(Context context, List<Trip> trips, OnTripClickListener listener) {
        this.context = context;
        this.tripList = trips != null ? trips : new ArrayList<>();
        this.listener = listener;
        this.controller = new TripController(context);
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);
        holder.txtTitle.setText(trip.title);

        holder.txtTitle.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTripClicked(trip.id);
            }
        });

        int days = -1;
        if(trip.returnDate != null){
            days = DateUtil.getDaysBetweenShamsi(trip.departureDate, trip.returnDate) + 1;
        }

        String totalDays = days > 0 ? days + context.getString(R.string.days) : "";
        holder.txtDays.setText(totalDays);

        holder.btnDelete.setOnClickListener(v -> showCustomDialog(context, trip, position));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTripEdit(trip.id);
            }
        });


        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTripClicked(trip.id);
            }
        });

    }



    public interface OnTripClickListener {
        void onTripClicked(int tripId);
        void onTripEdit(int tripId);
        void onDeleteItem();
    }


    @Override
    public int getItemCount() {
        return tripList.size();
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDays;
        ImageButton btnEdit, btnDelete;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDays = itemView.findViewById(R.id.txtDays);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }


    /**
     * Update trips list and refresh RecyclerView
     */
    public void updateTrips(List<Trip> newTrips) {
        if (newTrips != null) {
            this.tripList = new ArrayList<>(newTrips);
        } else {
            this.tripList = new ArrayList<>();
        }
        notifyDataSetChanged();
    }



    public void showCustomDialog(Context context, Trip trip, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.Theme_Minivac);
        LayoutInflater inflater = ((Activity) context).getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.custom_alert_dialog, null);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // Set the gravity to center
            dialog.getWindow().setGravity(Gravity.CENTER);

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setAttributes(lp);
        }


        TextView dialogMessage = dialogView.findViewById(R.id.dialogMessage);
        dialogMessage.setText("آیا از حذف این سفر مطمئن هستید؟");

        ImageButton btnOk = dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(v -> {

            try {

                if(trip.alarmId > 0){
                    // Cancel All Scheduled Notifications
                    NotificationController notificationController = new NotificationController(context);
                    notificationController.cancelScheduledNotification(trip.alarmId + 2); // 2 days before
                    notificationController.cancelScheduledNotification(trip.alarmId + 1); // 1 day before
                    notificationController.cancelScheduledNotification(trip.alarmId);     // On target day
                }


                controller.deleteTrip(trip, () -> {
                    tripList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, tripList.size() - position);

                    listener.onDeleteItem();
                });


            } catch (Exception e) {
                Log.e("TripAdapter", "TripAdapter >> showCustomDialog >> Error: " + e.getMessage());
                Toast.makeText(context, "حذف سفر با خطا مواجه شد", Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
        });

        ImageButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.show();
    }

}
