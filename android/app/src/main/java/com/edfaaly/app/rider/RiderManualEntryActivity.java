package com.edfaaly.app.rider;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.DriverSummaryResponse;
import com.edfaaly.app.model.Models.ResolveDriverRequest;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderManualEntryActivity extends AppCompatActivity {

    private EditText etCode;
    private LinearLayout foundDriverCard;
    private TextView tvFoundDriverName;
    private ApiService api;

    private DriverSummaryResponse lastResolvedDriver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_manual_entry);

        etCode = findViewById(R.id.etDriverCodeOrPlate);
        foundDriverCard = findViewById(R.id.foundDriverCard);
        tvFoundDriverName = findViewById(R.id.tvFoundDriverName);
        TextView btnSearch = findViewById(R.id.btnSearchDriver);

        api = ApiClient.getService(this);

        btnSearch.setOnClickListener(v -> searchDriver());

        // لما يلاقي السائق، اضغط على كارت السائق نفسه للانتقال لشاشة الدفع
        foundDriverCard.setOnClickListener(v -> goToPayment());
    }

    private void searchDriver() {
        String code = etCode.getText().toString().trim();
        if (code.isEmpty()) {
            Toast.makeText(this, "اكتب كود السائق أو رقم اللوحة", Toast.LENGTH_SHORT).show();
            return;
        }

        ResolveDriverRequest request = new ResolveDriverRequest();
        request.manualCode = code; // مش qrValue - ده الفرق الأساسي عن مسار مسح الكاميرا

        api.resolveDriver(request).enqueue(new Callback<DriverSummaryResponse>() {
            @Override
            public void onResponse(Call<DriverSummaryResponse> call, Response<DriverSummaryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    lastResolvedDriver = response.body();
                    tvFoundDriverName.setText(lastResolvedDriver.fullName);
                    foundDriverCard.setVisibility(android.view.View.VISIBLE);
                    goToPayment();
                } else {
                    foundDriverCard.setVisibility(android.view.View.GONE);
                    Toast.makeText(RiderManualEntryActivity.this, "لم يتم العثور على سائق بهذا الكود", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DriverSummaryResponse> call, Throwable t) {
                Toast.makeText(RiderManualEntryActivity.this, "تعذر الاتصال بالسيرفر: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToPayment() {
        if (lastResolvedDriver == null) return;

        Intent intent = new Intent(this, RiderPaymentActivity.class);
        intent.putExtra("driverId", lastResolvedDriver.driverId);
        intent.putExtra("driverName", lastResolvedDriver.fullName);
        intent.putExtra("inputType", "MANUAL_ID"); // مهم: يوضح للـ backend إن الدفع كان يدوي مش بمسح QR
        startActivity(intent);
    }
}
