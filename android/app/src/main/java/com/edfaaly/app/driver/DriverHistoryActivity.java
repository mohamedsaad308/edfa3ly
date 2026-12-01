package com.edfaaly.app.driver;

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

public class DriverHistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_history);

        ApiService api = ApiClient.getService(this);
        RecyclerView rv = findViewById(R.id.rvDriverHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));

        api.getDriverHistory().enqueue(new Callback<List<TransactionResponse>>() {
            @Override
            public void onResponse(Call<List<TransactionResponse>> call, Response<List<TransactionResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    rv.setAdapter(new TransactionAdapter(response.body(), true)); // isCredit=true (+)
                }
            }

            @Override
            public void onFailure(Call<List<TransactionResponse>> call, Throwable t) {
                Toast.makeText(DriverHistoryActivity.this, "تعذر تحميل السجل", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
