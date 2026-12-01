package com.edfaaly.app.driver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.AuthResponse;
import com.edfaaly.app.model.Models.LoginRequest;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;
import com.edfaaly.app.network.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverLoginActivity extends AppCompatActivity {

    private EditText etPhone, etPassword;
    private ApiService api;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_login);

        etPhone = findViewById(R.id.etDriverPhone);
        etPassword = findViewById(R.id.etDriverAccount);

        TextView btnLogin = findViewById(R.id.btnDriverLogin);
        TextView btnCreateAccount = findViewById(R.id.btnDriverCreateAccount);

        api = ApiClient.getService(this);
        tokenManager = new TokenManager(this);

        btnLogin.setOnClickListener(v -> doLogin());
        btnCreateAccount.setOnClickListener(v ->
                Toast.makeText(this, "شاشة إنشاء حساب سائق - نفس نمط الدخول مع userType=DRIVER في /api/auth/register", Toast.LENGTH_LONG).show());
    }

    private void doLogin() {
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "من فضلك أدخل رقم الموبايل وكلمة المرور", Toast.LENGTH_SHORT).show();
            return;
        }

        api.login(new LoginRequest(phone, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse body = response.body();
                    tokenManager.saveSession(body.token, body.userType, body.driverShortCode);
                    startActivity(new Intent(DriverLoginActivity.this, DriverHomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(DriverLoginActivity.this, "بيانات الدخول غير صحيحة", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(DriverLoginActivity.this, "تعذر الاتصال بالسيرفر: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
