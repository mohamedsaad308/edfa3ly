package com.edfaaly.app.rider;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.edfaaly.app.R;
import com.edfaaly.app.model.Models.PaymentRequest;
import com.edfaaly.app.model.Models.TransactionResponse;
import com.edfaaly.app.network.ApiClient;
import com.edfaaly.app.network.ApiService;

import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderPaymentActivity extends AppCompatActivity {

    private TextView tvAmount, methodInstapay, methodWallet;
    private EditText etSeatNumber;
    private ApiService api;

    private long driverId;
    private String driverName;
    private String inputType; // "QR_SCAN" أو "MANUAL_ID" - جاي من الشاشة اللي قبلها

    private int amount = 45; // قيمة ابتدائية افتراضية - في تطبيق حقيقي ممكن تيجي من تسعيرة العداد
    private String selectedMethod = "MOBILE_WALLET"; // المرحلة الحالية: محفظة داخلية أو محفظة إلكترونية خارجية بس

    // يتولد مرة واحدة لكل محاولة دفع - لو المستخدم ضغط "تأكيد" تاني بسبب تهنيج الشبكة، نفس القيمة بتتبعت
    // فالسيرفر يتجاهل التكرار (شوف clientRequestId في PaymentRequest)
    private final String clientRequestId = UUID.randomUUID().toString();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_payment);

        driverId = getIntent().getLongExtra("driverId", -1);
        driverName = getIntent().getStringExtra("driverName");
        inputType = getIntent().getStringExtra("inputType");
        if (inputType == null) inputType = "QR_SCAN";

        TextView tvDriverName = findViewById(R.id.tvDriverName);
        tvDriverName.setText(driverName != null ? (driverName + " — السائق") : "السائق");

        tvAmount = findViewById(R.id.tvAmount);
        tvAmount.setText(String.valueOf(amount));

        TextView btnDecrease = findViewById(R.id.btnDecrease);
        TextView btnIncrease = findViewById(R.id.btnIncrease);
        methodInstapay = findViewById(R.id.methodInstapay);
        methodWallet = findViewById(R.id.methodWallet);
        etSeatNumber = findViewById(R.id.etSeatNumber); // اختياري - الراكب يكتبه لو حابب بس مش إجباري
        TextView btnConfirmPay = findViewById(R.id.btnConfirmPay);

        api = ApiClient.getService(this);

        btnDecrease.setOnClickListener(v -> updateAmount(-5));
        btnIncrease.setOnClickListener(v -> updateAmount(5));

        methodInstapay.setOnClickListener(v -> selectMethod("MOBILE_WALLET"));
        methodWallet.setOnClickListener(v -> selectMethod("WALLET"));

        btnConfirmPay.setOnClickListener(v -> confirmPayment());
    }

    private void updateAmount(int delta) {
        amount = Math.max(5, amount + delta);
        tvAmount.setText(String.valueOf(amount));
    }

    private void selectMethod(String method) {
        selectedMethod = method;
        methodInstapay.setBackgroundResource(method.equals("MOBILE_WALLET") ? R.drawable.bg_method_selected : R.drawable.bg_button_ghost);
        methodInstapay.setTextColor(getColor(method.equals("MOBILE_WALLET") ? R.color.amber : R.color.cloud_dim));
        methodWallet.setBackgroundResource(method.equals("WALLET") ? R.drawable.bg_method_selected : R.drawable.bg_button_ghost);
        methodWallet.setTextColor(getColor(method.equals("WALLET") ? R.color.amber : R.color.cloud_dim));
    }

    private void confirmPayment() {
        if (driverId == -1) {
            Toast.makeText(this, "بيانات السائق غير مكتملة", Toast.LENGTH_SHORT).show();
            return;
        }

        PaymentRequest request = new PaymentRequest();
        request.driverId = driverId;
        request.amount = (double) amount;
        request.paymentMethod = selectedMethod;
        request.inputType = inputType;
        request.clientRequestId = clientRequestId;

        // اختياري تمامًا: لو الراكب سابه فاضي منبعتش حاجة (null) - مفيش أي إجبار أو تحقق على القيمة
        String seat = etSeatNumber.getText().toString().trim();
        request.seatNumber = seat.isEmpty() ? null : seat;

        api.pay(request).enqueue(new Callback<TransactionResponse>() {
            @Override
            public void onResponse(Call<TransactionResponse> call, Response<TransactionResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TransactionResponse tx = response.body();
                    Intent intent = new Intent(RiderPaymentActivity.this, RiderPaymentSuccessActivity.class);
                    intent.putExtra("amount", tx.amount);
                    intent.putExtra("driverName", tx.counterpartyName);
                    intent.putExtra("dateTime", tx.dateTime);
                    intent.putExtra("transactionId", tx.transactionId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RiderPaymentActivity.this, "فشلت عملية الدفع، حاول مرة أخرى", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TransactionResponse> call, Throwable t) {
                Toast.makeText(RiderPaymentActivity.this, "تعذر الاتصال بالسيرفر: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
