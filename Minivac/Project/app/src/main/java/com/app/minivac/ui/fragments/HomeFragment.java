package com.app.minivac.ui.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.navigation.fragment.NavHostFragment;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.TextView;

import com.app.minivac.R;
import com.app.minivac.ui.adapters.TripAdapter;
import com.app.minivac.controller.TripController;
import com.app.minivac.utils.BottomSpaceDecoration;

public class HomeFragment extends Fragment implements TripAdapter.OnTripClickListener {

    private RecyclerView recyclerView;
    private TextView emptyMessage;
    private TripAdapter adapter;
    private TripController controller;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewTrips);
        emptyMessage = view.findViewById(R.id.emptyMessage);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(
                requireContext(), R.anim.layout_animation_fall_down);

        recyclerView.setLayoutAnimation(animation);

        int extraSpaceInPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                32, // for example, 32dp
                getResources().getDisplayMetrics()
        );
        recyclerView.addItemDecoration(new BottomSpaceDecoration(extraSpaceInPx));


        controller = new TripController(requireContext());

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loadTrips();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTrips();
    }


    private void loadTrips() {

        controller.getAllTrips(trips -> {
            adapter = new TripAdapter(requireContext(), trips, HomeFragment.this);
            recyclerView.setAdapter(adapter);
            recyclerView.scheduleLayoutAnimation();

            if (trips.isEmpty()) {
                emptyMessage.setVisibility(View.VISIBLE);
                Animation slide_in_right = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_in_right);
                emptyMessage.startAnimation(slide_in_right);
            } else {
                emptyMessage.setVisibility(View.GONE);
            }
        });

    }

    @Override
    public void onTripClicked(int tripId) {
        Bundle bundle = new Bundle();
        bundle.putInt("trip_id", tripId);

        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)
                .setExitAnim(R.anim.slide_out_left)
                .setPopEnterAnim(R.anim.slide_in_left)
                .setPopExitAnim(R.anim.slide_out_right)
                .build();

        NavHostFragment.findNavController(this)
                .navigate(R.id.tripDetailsFragment, bundle, navOptions);
    }


    @Override
    public void onTripEdit(int tripId) {
        Bundle bundle = new Bundle();
        bundle.putInt("trip_id", tripId);

        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)
                .setExitAnim(R.anim.slide_out_left)
                .setPopEnterAnim(R.anim.slide_in_left)
                .setPopExitAnim(R.anim.slide_out_right)
                .build();

        NavHostFragment.findNavController(this)
                .navigate(R.id.newTripFragment, bundle, navOptions);
    }

    @Override
    public void onDeleteItem() {

        loadTrips();
    }

}
