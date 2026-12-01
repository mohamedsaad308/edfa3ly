package com.edfaaly.app.driver;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edfaaly.app.R;
import com.edfaaly.app.adapter.RatingAdapter;
import com.edfaaly.app.model.Models.DriverProfileResponse;
import com.edfaaly.app.model.Models.FeedbackResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverRatingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_ratings);

        ApiService api = ApiClient.getService(this);
        TextView tvOverall = findViewById(R.id.tvOverallRating);
        RecyclerView rv = findViewById(R.id.rvRatings);
        rv.setLayoutManager(new LinearLayoutManager(this));

        api.getDriverProfile().enqueue(new Callback<DriverProfileResponse>() {
            @Override
            public void onResponse(Call<DriverProfileResponse> call, Response<DriverProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvOverall.setText(String.format("★ %.1f من 5 (%d تقييم)",
                            response.body().ratingAvg, response.body().ratingCount));
                }
            }

            @Override
            public void onFailure(Call<DriverProfileResponse> call, Throwable t) {
                // تجاهل
            }
        });

        api.getDriverRatings().enqueue(new Callback<List<FeedbackResponse>>() {
            @Override
            public void onResponse(Call<List<FeedbackResponse>> call, Response<List<FeedbackResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    rv.setAdapter(new RatingAdapter(response.body()));
                }
            }

            @Override
            public void onFailure(Call<List<FeedbackResponse>> call, Throwable t) {
                Toast.makeText(DriverRatingsActivity.this, "تعذر تحميل التقييمات", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
