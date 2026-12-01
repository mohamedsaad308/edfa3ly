package com.edfaaly.app.driver;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.adapter.NotificationAdapter;
import com.edfaaly.app.model.Models.BalanceResponse;
import com.edfaaly.app.model.Models.NotificationResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverNotificationsActivity extends AppCompatActivity {

    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_notifications);

        api = ApiClient.getService(this);

        RecyclerView rv = findViewById(R.id.rvNotifications);
        rv.setLayoutManager(new LinearLayoutManager(this));

        TextView tvBalance = findViewById(R.id.tvWalletBalance);

        api.getNotifications().enqueue(new Callback<List<NotificationResponse>>() {
            @Override
            public void onResponse(Call<List<NotificationResponse>> call, Response<List<NotificationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    rv.setAdapter(new NotificationAdapter(response.body()));
                }
            }

            @Override
            public void onFailure(Call<List<NotificationResponse>> call, Throwable t) {
                Toast.makeText(DriverNotificationsActivity.this, "تعذر تحميل الإشعارات", Toast.LENGTH_SHORT).show();
            }
        });

        api.getBalance().enqueue(new Callback<BalanceResponse>() {
            @Override
            public void onResponse(Call<BalanceResponse> call, Response<BalanceResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvBalance.setText(String.format("%.0f جنيه", response.body().balance));
                }
            }

            @Override
            public void onFailure(Call<BalanceResponse> call, Throwable t) {
                // تجاهل
            }
        });
    }
}
