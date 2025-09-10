package com.app.minivac.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.app.minivac.R;
import com.app.minivac.data.AppDatabase;
import com.app.minivac.ui.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class ProfileFragment extends Fragment {

    private TextView txtEmail, txtUserName;
    private Button btnLogout;
    private ImageButton btnLogoutIcon, btnEditEmail, btnEditUserName;
    private FirebaseAuth mAuth;
    private FirebaseUser user;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate layout
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize views
        txtEmail = view.findViewById(R.id.txtEmail);
        txtUserName = view.findViewById(R.id.txtUserName);
        btnEditUserName = view.findViewById(R.id.btnEditUserName);
        btnEditEmail = view.findViewById(R.id.btnEditEmail);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnLogoutIcon = view.findViewById(R.id.btnLogoutIcon);

        mAuth = FirebaseAuth.getInstance();
        user = mAuth.getCurrentUser();

        updateUserInfo();

        btnLogout.setOnClickListener(v -> logoutUser());
        btnLogoutIcon.setOnClickListener(v -> logoutUser());
        btnEditUserName.setOnClickListener(v -> editDisplayName());
        btnEditEmail.setOnClickListener(v -> Toast.makeText(requireContext(), "تغییر ایمیل امکانپذیر نیست", Toast.LENGTH_SHORT).show());

        return view;
    }

    private void updateUserInfo() {
        if (user != null) {
            String display = user.getDisplayName() != null ? user.getDisplayName() : "(no name)";
            txtEmail.setText(user.getEmail());
            txtUserName.setText(display);
        }
    }

    private void logoutUser() {
        AppDatabase.clearInstance();
        mAuth.signOut();
        startActivity(new Intent(getContext(), LoginActivity.class));
        requireActivity().finish();
    }


    private void editDisplayName() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        TextView rtlTitleView = new TextView(requireContext());
        rtlTitleView.setText("ویرایش نام");
        rtlTitleView.setTextDirection(View.TEXT_DIRECTION_RTL);
        rtlTitleView.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        rtlTitleView.setTextSize(20);
        rtlTitleView.setPadding(40, 40, 40, 40);

        builder.setCustomTitle(rtlTitleView);


        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(getString(R.string.type));
        builder.setView(input);

        builder.setPositiveButton("ذخیره", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty() && user != null) {
                user.updateProfile(new UserProfileChangeRequest.Builder()
                                .setDisplayName(newName)
                                .build())
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                user.reload().addOnCompleteListener(reloadTask -> {
                                    user = mAuth.getCurrentUser();
                                    updateUserInfo();
                                    Toast.makeText(getContext(), "نام شما بروزرسانی شد", Toast.LENGTH_SHORT).show();
                                });
                            }
                        });
            }
        });

        builder.setNegativeButton("انصراف", (dialog, which) -> dialog.cancel());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Change button text colors
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(requireContext().getColor(R.color.black));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(requireContext().getColor(R.color.black));

    }

    public void startActivity(@NonNull Intent intent) {
        if (getActivity() != null) {
            getActivity().startActivity(intent);
        }
    }
}
