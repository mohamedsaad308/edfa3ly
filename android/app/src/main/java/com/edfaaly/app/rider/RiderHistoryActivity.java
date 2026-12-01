package com.edfaaly.app.rider;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.adapter.TransactionAdapter;
import com.edfaaly.app.model.Models.TransactionResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderHistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_history);

        ApiService api = ApiClient.getService(this);
        RecyclerView rv = findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));

        api.getRiderHistory().enqueue(new Callback<List<TransactionResponse>>() {
            @Override
            public void onResponse(Call<List<TransactionResponse>> call, Response<List<TransactionResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    rv.setAdapter(new TransactionAdapter(response.body(), false)); // isCredit=false (−)
                }
            }

            @Override
            public void onFailure(Call<List<TransactionResponse>> call, Throwable t) {
                Toast.makeText(RiderHistoryActivity.this, "تعذر تحميل السجل", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
