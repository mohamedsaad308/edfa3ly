package com.edfaaly.app.rider;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;

public class RiderPaymentSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_payment_success);

        double amount = getIntent().getDoubleExtra("amount", 0);
        String driverName = getIntent().getStringExtra("driverName");
        String dateTime = getIntent().getStringExtra("dateTime");
        long transactionId = getIntent().getLongExtra("transactionId", -1);

        TextView tvPaidAmount = findViewById(R.id.tvPaidAmount);
        TextView tvPaidSub = findViewById(R.id.tvPaidSub);
        TextView tvDateTime = findViewById(R.id.tvDateTime);

        tvPaidAmount.setText(((int) amount) + " جنيه");
        tvPaidSub.setText("تم الدفع لـ " + driverName + " بنجاح");
        if (dateTime != null) {
            tvDateTime.setText(dateTime);
        }

        // بعد ثانيتين ننتقل تلقائيًا لشاشة تقييم السائق مع تمرير بيانات العملية
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(RiderPaymentSuccessActivity.this, RiderFeedbackActivity.class);
            intent.putExtra("transactionId", transactionId);
            intent.putExtra("driverName", driverName);
            startActivity(intent);
            finish();
        }, 2000);
    }
}
