package com.edfaaly.backend.controller;

import com.edfaaly.backend.model.Wallet;
import com.edfaaly.backend.security.CurrentUserProvider;
import com.edfaaly.backend.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/balance")
    public Map<String, Object> getBalance() {
        Wallet wallet = walletService.getWallet(currentUserProvider.get());
        return Map.of("balance", wallet.getBalance());
    }

    // ملحوظة: عمليات "سحب الرصيد" و"تحويل لـ InstaPay" محتاجة تكامل فعلي
    // مع بوابة الدفع/البنك الشريك، فمش هتتضاف هنا كـ endpoint وهمي — هتتبنى وقت ربط InstaPay الحقيقي.
}
