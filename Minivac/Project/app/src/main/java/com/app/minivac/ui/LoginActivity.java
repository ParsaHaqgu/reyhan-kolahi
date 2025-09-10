package com.app.minivac.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.app.minivac.R;
import com.app.minivac.utils.FirebaseErrorsTranslator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    EditText emailEditText, passwordEditText;
    Button btnSubmit;
    TextView txtRegister, txtResetPassword, txtTitle, txtResult;

    FirebaseAuth mAuth;

    String submitType = "login";

    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null && user.isEmailVerified()) {
            // Already logged in and verified
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.login_activity);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        btnSubmit = findViewById(R.id.btnSubmit);
        txtRegister = findViewById(R.id.txtRegister);
        txtResetPassword = findViewById(R.id.txtResetPassword);
        txtTitle = findViewById(R.id.txtTitle);
        txtResult = findViewById(R.id.txtResult);

        progressBar = findViewById(R.id.progressBar);


        btnSubmit.setOnClickListener(v -> {

            if(Objects.equals(submitType, "login")){
                loginUser();
            }else if(Objects.equals(submitType, "register")){
                registerUser();
            }else if(Objects.equals(submitType, "reset")){
                resetPassword();
            }
        });



        txtRegister.setOnClickListener(v -> {
            if(Objects.equals(submitType, "register")){
                submitType = "login";
                txtRegister.setText("ثبت نام");
                txtTitle.setText("لطفا وارد شوید");
                btnSubmit.setText("ورود");
                txtResetPassword.setVisibility(View.VISIBLE);
            }else{
                submitType = "register";
                txtRegister.setText("ورود");
                txtTitle.setText("ثبت نام");
                btnSubmit.setText("ثبت نام");
                txtResetPassword.setVisibility(View.GONE);
            }
            passwordEditText.setVisibility(View.VISIBLE);
            txtResetPassword.setText("رمزتان را فراموش کرده اید؟");
        });


        txtResetPassword.setOnClickListener(v -> {

            if(Objects.equals(submitType, "reset")) {
                submitType = "login";
                txtTitle.setText("لطفا وارد شوید");
                btnSubmit.setText("ورود");
                txtResetPassword.setText("رمزتان را فراموش کرده اید؟");
                passwordEditText.setVisibility(View.VISIBLE);
            }else{
                submitType = "reset";
                txtTitle.setText("برای بازنشانی رمز عبور، ایمیل خود را وارد کنید");
                btnSubmit.setText("دریافت رمز عبور");
                txtResetPassword.setText("ورود");
                passwordEditText.setVisibility(View.GONE);
            }

            txtRegister.setText("ثبت نام");

        });



    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "لطفا ایمیل و رمز عبور را وارد کنید", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            user.reload().addOnCompleteListener(reloadTask -> {
                                if (reloadTask.isSuccessful()) {
                                    if (user.isEmailVerified()) {
                                        String msg = "ورود موفقیت آمیز بود.";
                                        txtResult.setText(msg);
                                        txtResult.setVisibility(View.VISIBLE);
                                        txtResult.setTextColor(getColor(R.color.green));
                                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(this, MainActivity.class));
                                        finish();
                                    } else {
                                        user.sendEmailVerification();
                                        mAuth.signOut();
                                        String msg = "برای ورود به برنامه، ابتدا ایمیل ارسال شده را تایید کنید.";
                                        txtResult.setText(msg);
                                        txtResult.setTextColor(getColor(R.color.green));
                                        txtResult.setVisibility(View.VISIBLE);
                                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                                    }
                                } else {
                                    mAuth.signOut();
                                    // Use the translator for reload errors
                                    String errorMsg = FirebaseErrorsTranslator.getFarsiErrorMessage(reloadTask.getException());
                                    txtResult.setText(errorMsg);
                                    txtResult.setTextColor(getColor(R.color.red));
                                    txtResult.setVisibility(View.VISIBLE);
                                    Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                                }
                            });
                        }

                    } else {
                        // Use the translator for login errors
                        String errorMsg = FirebaseErrorsTranslator.getFarsiErrorMessage(task.getException());
                        Toast.makeText(this, "خطا در ورود: " + errorMsg, Toast.LENGTH_SHORT).show();
                        txtResult.setText(errorMsg);
                        txtResult.setTextColor(getColor(R.color.red));
                        txtResult.setVisibility(View.VISIBLE);
                    }

                    showLoading(false);

                });
    }

    private void registerUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "لطفا ایمیل و رمز عبور را وارد کنید", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            user.sendEmailVerification();
                            mAuth.signOut();
                            String verifyEmailMessage = "برای تکمیل ثبت نام یک ایمیل ارسال شد که باید آنرا تایید کنید.";
                            txtResult.setText(verifyEmailMessage);
                            txtResult.setVisibility(View.VISIBLE);
                            txtResult.setTextColor(getColor(R.color.green));
                            Toast.makeText(this, verifyEmailMessage, Toast.LENGTH_LONG).show();
                        }
                    } else {
                        // Use the translator for registration errors
                        String errorMsg = FirebaseErrorsTranslator.getFarsiErrorMessage(task.getException());
                        txtResult.setText(errorMsg);
                        txtResult.setTextColor(getColor(R.color.red));
                        txtResult.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "خطا در ثبت نام: " + errorMsg, Toast.LENGTH_SHORT).show();
                    }

                    showLoading(false);

                });
    }

    private void resetPassword() {
        String email = emailEditText.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "ایمیل خود را برای بازنشانی رمز عبور وارد کنید", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String verifyEmailMessage = "ایمیل بازنشانی رمز عبور ارسال شد، ایمیل خود را بررسی کنید.";
                        txtResult.setText(verifyEmailMessage);
                        txtResult.setVisibility(View.VISIBLE);
                        txtResult.setTextColor(getColor(R.color.green));
                        Toast.makeText(this, verifyEmailMessage, Toast.LENGTH_SHORT).show();
                    } else {
                        // Use the translator for reset password errors
                        String errorMsg = FirebaseErrorsTranslator.getFarsiErrorMessage(task.getException());
                        txtResult.setText(errorMsg);
                        txtResult.setTextColor(getColor(R.color.red));
                        txtResult.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "خطا در بازنشانی رمز عبور: " + errorMsg, Toast.LENGTH_SHORT).show();
                    }

                    showLoading(false);

                });
    }


    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!show);
    }

}
