package com.edfaaly.app.driver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.QrCodeResponse;
import com.edfaaly.app.model.Models.TripSummaryResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;
import com.edfaaly.app.network.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverHomeActivity extends AppCompatActivity {

    private ApiService api;
    private TokenManager tokenManager;
    private TextView tvRating, btnRenewCode, tvShortCode, btnStartTrip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_home);

        api = ApiClient.getService(this);
        tokenManager = new TokenManager(this);

        tvRating = findViewById(R.id.tvDriverRating);
        tvShortCode = findViewById(R.id.tvDriverShortCode);
        btnRenewCode = findViewById(R.id.btnRenewCode);
        btnStartTrip = findViewById(R.id.btnStartTrip);
        ImageButton btnNotifications = findViewById(R.id.btnDriverNotifications);

        // الكود القصير المخزّن وقت تسجيل الدخول/التسجيل - نفس اللي هيكتبه الراكب يدويًا
        String savedCode = tokenManager.getDriverShortCode();
        if (savedCode != null) {
            tvShortCode.setText("كودك: " + savedCode);
        }

        btnRenewCode.setOnClickListener(v -> regenerateCode());
        btnStartTrip.setOnClickListener(v ->
                startActivity(new Intent(this, DriverTripStartActivity.class)));
        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(this, DriverNotificationsActivity.class)));

        loadQrCode();
        checkActiveTrip();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkActiveTrip();
    }

    private void loadQrCode() {
        api.getQrCode().enqueue(new Callback<QrCodeResponse>() {
            @Override
            public void onResponse(Call<QrCodeResponse> call, Response<QrCodeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // TODO: حوّل response.body().qrValue لصورة QR فعلية باستخدام مكتبة ZXing
                    // وحطها في FrameLayout بدل الـ Placeholder الموجود في activity_driver_home.xml
                    String code = response.body().driverShortCode;
                    if (code != null) {
                        setTitle("كود السائق: " + code);
                    }
                }
            }

            @Override
            public void onFailure(Call<QrCodeResponse> call, Throwable t) {
                Toast.makeText(DriverHomeActivity.this, "تعذر تحميل كود QR", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void regenerateCode() {
        api.regenerateQrCode().enqueue(new Callback<QrCodeResponse>() {
            @Override
            public void onResponse(Call<QrCodeResponse> call, Response<QrCodeResponse> response) {
                Toast.makeText(DriverHomeActivity.this, "تم تجديد الكود", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<QrCodeResponse> call, Throwable t) {
                Toast.makeText(DriverHomeActivity.this, "تعذر تجديد الكود", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** لو فيه مشوار نشط بالفعل يودّي على شاشة المتابعة، لو مفيش يودّي على شاشة بدء مشوار */
    private void checkActiveTrip() {
        api.getActiveTrip().enqueue(new Callback<TripSummaryResponse>() {
            @Override
            public void onResponse(Call<TripSummaryResponse> call, Response<TripSummaryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    startActivity(new Intent(DriverHomeActivity.this, DriverTripActiveActivity.class));
                }
                // لو 409/404 (مفيش مشوار نشط) نسيب السائق في الشاشة الرئيسية عادي،
                // وهو اللي بيقرر يضغط على زر "ابدأ مشوار جديد" (يُضاف زر في activity_driver_home.xml)
            }

            @Override
            public void onFailure(Call<TripSummaryResponse> call, Throwable t) {
                // تجاهل - غالبًا معناها مفيش مشوار نشط
            }
        });
    }
}
