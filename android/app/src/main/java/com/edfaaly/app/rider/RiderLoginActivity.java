package com.edfaaly.app.rider;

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

public class RiderLoginActivity extends AppCompatActivity {

    private EditText etPhone, etPassword;
    private ApiService api;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_login);

        etPhone = findViewById(R.id.etPhone);
        // ملحوظة: الـ layout الحالي فيه حقل الفيزا بدل الباسورد وقت التصميم -
        // لو عايز حقل باسورد منفصل ضيفه بنفس اسم @+id/etPassword في activity_rider_login.xml
        etPassword = findViewById(R.id.etVisa);

        TextView btnLogin = findViewById(R.id.btnLogin);
        TextView btnCreateAccount = findViewById(R.id.btnCreateAccount);

        api = ApiClient.getService(this);
        tokenManager = new TokenManager(this);

        btnLogin.setOnClickListener(v -> doLogin());
        btnCreateAccount.setOnClickListener(v ->
                Toast.makeText(this, "شاشة إنشاء حساب - نفس نمط تسجيل الدخول مع endpoint /api/auth/register", Toast.LENGTH_LONG).show());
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
                    startActivity(new Intent(RiderLoginActivity.this, RiderHomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(RiderLoginActivity.this, "بيانات الدخول غير صحيحة", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(RiderLoginActivity.this, "تعذر الاتصال بالسيرفر: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
