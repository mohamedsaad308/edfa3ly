package com.edfaaly.app.rider;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.FeedbackRequest;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderFeedbackActivity extends AppCompatActivity {

    private ApiService api;
    private TextView[] stars;
    private EditText etComment;
    private int selectedRating = 4; // نفس الاختيار الافتراضي في التصميم الأصلي
    private long transactionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_feedback);

        api = ApiClient.getService(this);
        transactionId = getIntent().getLongExtra("transactionId", -1);

        String driverName = getIntent().getStringExtra("driverName");
        TextView tvTitle = findViewById(R.id.tvFeedbackTitle);
        if (driverName != null) {
            tvTitle.setText("قيّم رحلتك مع " + driverName);
        }

        stars = new TextView[]{
                findViewById(R.id.star1), findViewById(R.id.star2), findViewById(R.id.star3),
                findViewById(R.id.star4), findViewById(R.id.star5)
        };
        for (int i = 0; i < stars.length; i++) {
            final int rating = i + 1;
            stars[i].setOnClickListener(v -> selectRating(rating));
        }
        selectRating(selectedRating);

        etComment = findViewById(R.id.etComment);
        TextView btnSubmit = findViewById(R.id.btnSubmitRating);
        btnSubmit.setOnClickListener(v -> submitRating());
    }

    private void selectRating(int rating) {
        selectedRating = rating;
        for (int i = 0; i < stars.length; i++) {
            boolean on = i < rating;
            stars[i].setBackgroundResource(on ? R.drawable.bg_method_selected : R.drawable.bg_field);
            stars[i].setTextColor(getColor(on ? R.color.amber : R.color.cloud_dim));
        }
    }

    private void submitRating() {
        if (transactionId == -1) {
            Toast.makeText(this, "بيانات العملية غير مكتملة", Toast.LENGTH_SHORT).show();
            return;
        }

        FeedbackRequest request = new FeedbackRequest();
        request.transactionId = transactionId;
        request.rating = selectedRating;
        request.comment = etComment.getText().toString().trim();

        api.submitFeedback(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RiderFeedbackActivity.this, "شكرًا لتقييمك!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RiderFeedbackActivity.this, RiderHomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(RiderFeedbackActivity.this, "تعذر إرسال التقييم", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(RiderFeedbackActivity.this, "تعذر الاتصال بالسيرفر", Toast.LENGTH_LONG).show();
            }
        });
    }
}
