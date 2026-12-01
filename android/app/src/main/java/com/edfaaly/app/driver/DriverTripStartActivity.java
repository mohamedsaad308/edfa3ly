package com.edfaaly.app.driver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.StartTripRequest;
import com.edfaaly.app.model.Models.TripSummaryResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverTripStartActivity extends AppCompatActivity {

    private ApiService api;
    private EditText etFrom, etTo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_trip_start);

        api = ApiClient.getService(this);

        etFrom = findViewById(R.id.etTripFrom);
        etTo = findViewById(R.id.etTripTo);
        TextView btnConfirm = findViewById(R.id.btnConfirmStartTrip);

        btnConfirm.setOnClickListener(v -> startTrip());
    }

    private void startTrip() {
        StartTripRequest request = new StartTripRequest();
        request.fromLocation = etFrom.getText().toString().trim();
        request.toLocation = etTo.getText().toString().trim();

        api.startTrip(request).enqueue(new Callback<TripSummaryResponse>() {
            @Override
            public void onResponse(Call<TripSummaryResponse> call, Response<TripSummaryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    startActivity(new Intent(DriverTripStartActivity.this, DriverTripActiveActivity.class));
                    finish();
                } else {
                    Toast.makeText(DriverTripStartActivity.this, "تعذر بدء المشوار", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TripSummaryResponse> call, Throwable t) {
                Toast.makeText(DriverTripStartActivity.this, "تعذر الاتصال بالسيرفر", Toast.LENGTH_LONG).show();
            }
        });
    }
}
