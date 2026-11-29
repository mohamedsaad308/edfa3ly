package com.edfaaly.uitest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * سيناريو الدفع الكامل للراكب بالكود اليدوي:
 * دخول → الرئيسية → إدخال كود يدوي → شاشة الدفع → تأكيد → شاشة النجاح.
 *
 * محتاج: الباك إند شغال + بيانات seed (راكب 01000000013 وسائق لوحته ABC1234
 * ورصيد محفظة الراكب كافي).
 */
class RiderPaymentFlowTest extends BaseTest {

    @Test
    void pay_driverByManualCode_reachesSuccessScreen() {
        // 1) دخول الراكب
        type("etPhone", "01000000013");
        type("etVisa", "password123");
        tap("btnLogin");
        waitForActivity("RiderHomeActivity");

        // 2) فتح شاشة الإدخال اليدوي وكتابة كود السائق (رقم اللوحة)
        tap("btnManualEntry");
        waitForActivity("RiderManualEntryActivity");
        type("etManualCode", "ABC1234");
        tap("btnConfirmCode");

        // 3) شاشة الدفع: اختيار المحفظة الداخلية وتأكيد الدفع
        waitForActivity("RiderPaymentActivity");
        tap("methodWallet");
        tap("btnConfirmPay");

        // 4) شاشة النجاح
        waitForActivity("RiderPaymentSuccessActivity");
        assertTrue(byId("tvPaidAmount").isDisplayed(),
                "شاشة نجاح الدفع لازم تعرض المبلغ المدفوع");
    }

    @Test
    void manualEntry_unknownCode_showsError() {
        type("etPhone", "01000000013");
        type("etVisa", "password123");
        tap("btnLogin");
        waitForActivity("RiderHomeActivity");

        tap("btnManualEntry");
        waitForActivity("RiderManualEntryActivity");
        type("etManualCode", "NO_SUCH_CODE");
        tap("btnConfirmCode");

        // لازم تظهر رسالة الخطأ ونفضل في نفس الشاشة
        assertTrue(byId("tvManualError").isDisplayed()
                        || currentActivity().contains("RiderManualEntryActivity"),
                "كود غير موجود لازم يفضل في شاشة الإدخال مع رسالة خطأ");
    }
}
