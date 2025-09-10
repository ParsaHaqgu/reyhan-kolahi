package com.app.minivac.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.app.minivac.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton fabAddTrip;
    private NavController navController;

    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set up NavController
        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        //  Set up BottomNavigationView
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        NavigationUI.setupWithNavController(bottomNavigationView, navController);



        bottomNavigationView.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            NavOptions navOptions = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.homeFragment, false)
                    .setEnterAnim(R.anim.slide_in_right)
                    .setExitAnim(R.anim.slide_out_left)
                    .setPopEnterAnim(R.anim.slide_in_left)
                    .setPopExitAnim(R.anim.slide_out_right)
                    .build();

            NavOptions navOptionsFormHomeToProfile = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.profileFragment, false)
                    .setEnterAnim(R.anim.slide_in_left)
                    .setExitAnim(R.anim.slide_out_right)
                    .setPopEnterAnim(R.anim.slide_in_right)
                    .setPopExitAnim(R.anim.slide_out_left)
                    .build();


            if (id == R.id.backButtonToHome || id == R.id.homeFragment) {
                navController.popBackStack(R.id.homeFragment, false);
                fabAddTrip.setVisibility(View.VISIBLE);

                // Delayed selection of Home icon
                new Handler(Looper.getMainLooper()).postDelayed(() -> bottomNavigationView.getMenu().findItem(R.id.homeFragment).setChecked(true), 100);

                return true;

            } else if (id == R.id.profileFragment) {
                if (navController.getCurrentDestination() != null
                        && navController.getCurrentDestination().getId() == R.id.profileFragment) {
                    // Already on profileFragment, do nothing
                    return true;
                }
                navController.navigate(R.id.profileFragment, null, navOptionsFormHomeToProfile);
                return true;

            } else if (id == R.id.newTripFragment) {
                navController.navigate(R.id.newTripFragment, null, navOptions);
                fabAddTrip.setVisibility(View.GONE);
                return true;

            } else {
                return false;
            }

        });


        // FloatingActionButton for Add Trip
        fabAddTrip = findViewById(R.id.fabAddTrip);
        fabAddTrip.setOnClickListener(v -> {

            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);

            NavOptions navOptions = new NavOptions.Builder()
                    .setEnterAnim(R.anim.slide_in_right)
                    .setExitAnim(R.anim.slide_out_left)
                    .setPopEnterAnim(R.anim.slide_in_left)
                    .setPopExitAnim(R.anim.slide_out_right)
                    .build();

            navController.navigate(R.id.newTripFragment, null, navOptions);

            fabAddTrip.setVisibility(View.GONE);

        });


        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int destId = destination.getId();

            if (destId == R.id.homeFragment) {
                // Show FAB
                fabAddTrip.setVisibility(View.VISIBLE);

                // Make Home icon selected!
                Handler handler = new Handler(Looper.getMainLooper());
                Runnable runnable = () -> bottomNavigationView.getMenu().findItem(R.id.homeFragment).setChecked(true);
                handler.postDelayed(runnable, 100);

            } else {
                fabAddTrip.setVisibility(View.GONE);

                //  bottomNavigationView.getMenu().findItem(R.id.backButtonToHome).setChecked(true);
            }
        });


        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null || !user.isEmailVerified()) {
            // User not logged in or not verified -> force to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }


        // Setup permission request
        setupPermissionLauncher();
        checkPermission();
    }

    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    // Handle permission result if needed
                }
        );
    }

    private void checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}
