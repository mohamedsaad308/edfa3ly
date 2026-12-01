package com.edfaaly.app.driver;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.adapter.TransactionAdapter;
import com.edfaaly.app.model.Models.TransactionResponse;
import com.edfaaly.app.model.Models.TripSummaryResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverTripActiveActivity extends AppCompatActivity {

    private ApiService api;
    private TextView tvRoute, tvTotal, tvRidersCount, btnEndTrip;
    private RecyclerView rvPayments;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Long currentTripId;

    // يحدّث الإجمالي كل 10 ثواني (بديل بسيط بدل WebSocket لعرض التحديث اللحظي)
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            refreshTripData();
            handler.postDelayed(this, 10_000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_trip_active);

        api = ApiClient.getService(this);

        tvRoute = findViewById(R.id.tvTripRoute);
        tvTotal = findViewById(R.id.tvTripTotal);
        tvRidersCount = findViewById(R.id.tvTripRidersCount);
        btnEndTrip = findViewById(R.id.btnEndTrip);
        rvPayments = findViewById(R.id.rvTripPayments);
        rvPayments.setLayoutManager(new LinearLayoutManager(this));

        btnEndTrip.setOnClickListener(v -> endTrip());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshTripData();
        handler.postDelayed(refreshRunnable, 10_000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(refreshRunnable);
    }

    private void refreshTripData() {
        api.getActiveTrip().enqueue(new Callback<TripSummaryResponse>() {
            @Override
            public void onResponse(Call<TripSummaryResponse> call, Response<TripSummaryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TripSummaryResponse trip = response.body();
                    currentTripId = trip.tripId;

                    String route = (trip.fromLocation != null ? trip.fromLocation : "—")
                            + " ← " + (trip.toLocation != null ? trip.toLocation : "—");
                    tvRoute.setText(route);
                    tvTotal.setText(String.format("%.0f جنيه", trip.totalCollected));
                    tvRidersCount.setText(trip.ridersCount + " ركاب دفعوا حتى الآن");

                    loadTripPayments();
                } else {
                    // مفيش مشوار نشط (اتقفل من مكان تاني مثلاً) - ارجع للرئيسية
                    finish();
                }
            }

            @Override
            public void onFailure(Call<TripSummaryResponse> call, Throwable t) {
                // تجاهل فشل التحديث الدوري - هيحاول تاني بعد 10 ثواني
            }
        });
    }

    /**
     * ملحوظة: مفيش endpoint مخصص لسجل عمليات مشوار واحد بعد -
     * فبنجيب سجل السائق كله ونفلتر اللي بيخص المشوار الحالي فقط.
     * الأفضل لاحقًا إضافة GET /api/trips/{id}/transactions في الـ Backend.
     */
    private void loadTripPayments() {
        api.getDriverHistory().enqueue(new Callback<List<TransactionResponse>>() {
            @Override
            public void onResponse(Call<List<TransactionResponse>> call, Response<List<TransactionResponse>> response) {
                if (response.isSuccessful() && response.body() != null && currentTripId != null) {
                    List<TransactionResponse> filtered = new ArrayList<>();
                    for (TransactionResponse tx : response.body()) {
                        if (currentTripId.equals(tx.tripId)) {
                            filtered.add(tx);
                        }
                    }
                    rvPayments.setAdapter(new TransactionAdapter(filtered, true));
                }
            }

            @Override
            public void onFailure(Call<List<TransactionResponse>> call, Throwable t) {
                // تجاهل
            }
        });
    }

    private void endTrip() {
        api.endTrip().enqueue(new Callback<TripSummaryResponse>() {
            @Override
            public void onResponse(Call<TripSummaryResponse> call, Response<TripSummaryResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(DriverTripActiveActivity.this,
                            "تم إنهاء المشوار وتحويل الإجمالي لمحفظتك", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(DriverTripActiveActivity.this, DriverHomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(DriverTripActiveActivity.this, "تعذر إنهاء المشوار", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TripSummaryResponse> call, Throwable t) {
                Toast.makeText(DriverTripActiveActivity.this, "تعذر الاتصال بالسيرفر", Toast.LENGTH_LONG).show();
            }
        });
    }
}
