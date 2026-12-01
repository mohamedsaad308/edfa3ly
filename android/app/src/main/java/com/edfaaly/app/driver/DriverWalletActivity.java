package com.edfaaly.app.driver;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.BalanceResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverWalletActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_wallet);

        ApiService api = ApiClient.getService(this);
        TextView tvBalance = findViewById(R.id.tvWalletMainBalance);
        TextView btnWithdraw = findViewById(R.id.btnWithdraw);
        TextView btnTransfer = findViewById(R.id.btnTransferInstapay);

        api.getBalance().enqueue(new Callback<BalanceResponse>() {
            @Override
            public void onResponse(Call<BalanceResponse> call, Response<BalanceResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvBalance.setText(String.format("%.0f جنيه", response.body().balance));
                }
            }

            @Override
            public void onFailure(Call<BalanceResponse> call, Throwable t) {
                Toast.makeText(DriverWalletActivity.this, "تعذر تحميل الرصيد", Toast.LENGTH_SHORT).show();
            }
        });

        // السحب والتحويل لـ InstaPay محتاجين تكامل فعلي مع بوابة الدفع - غير مفعّلين بعد
        btnWithdraw.setOnClickListener(v ->
                Toast.makeText(this, "السحب هيتفعّل بعد ربط بوابة الدفع الفعلية", Toast.LENGTH_SHORT).show());
        btnTransfer.setOnClickListener(v ->
                Toast.makeText(this, "التحويل لـ InstaPay هيتفعّل بعد ربط بوابة الدفع الفعلية", Toast.LENGTH_SHORT).show());
    }
}
