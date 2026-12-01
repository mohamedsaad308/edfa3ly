package com.edfaaly.app.rider;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;

public class RiderHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_home);

        TextView btnManualEntry = findViewById(R.id.btnManualEntry);
        ImageButton btnNotifications = findViewById(R.id.btnNotifications);

        // بديل الكاميرا: يفتح شاشة إدخال كود السائق يدويًا
        btnManualEntry.setOnClickListener(v ->
                startActivity(new Intent(this, RiderManualEntryActivity.class)));

        // ملحوظة: قراءة QR الفعلية من الكاميرا محتاجة مكتبة ZXing/ML Kit -
        // لما تتفعل، ضيف هنا Intent لفتح شاشة الكاميرا، وبعد نجاح القراءة
        // استدعِ ApiService.resolveDriver(qrValue=...) بنفس منطق RiderManualEntryActivity.

        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(this, RiderHistoryActivity.class))); // مؤقتًا لحد ما تتعمل شاشة إشعارات مخصصة للراكب
    }
}
