package com.edfaaly.uitest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * اختبارات شاشة دخول الراكب (RiderLoginActivity).
 *
 * ملحوظة مهمة عن الكود الحالي: حقل الباسورد في شاشة الراكب بيستخدم
 * الـ id بتاع حقل الفيزا (etVisa) - موثّق في تعليق داخل RiderLoginActivity نفسه.
 *
 * الاختبارات اللي فيها دخول فعلي محتاجة:
 * - الباك إند شغال
 * - مستخدم راكب موجود: موبايل 01000000013 / باسورد password123 (موجود في seed.sql)
 */
class RiderLoginTest extends BaseTest {

    private static final String RIDER_PHONE = "01000000013";
    private static final String RIDER_PASSWORD = "password123";

    @Test
    void login_emptyFields_staysOnLoginScreen() {
        // من غير ما نكتب أي حاجة ندوس دخول - لازم نفضل في نفس الشاشة
        tap("btnLogin");

        assertTrue(currentActivity().contains("RiderLoginActivity"),
                "المفروض نفضل في شاشة الدخول، لكن الشاشة الحالية: " + currentActivity());
    }

    @Test
    void login_validRider_opensRiderHome() {
        type("etPhone", RIDER_PHONE);
        type("etVisa", RIDER_PASSWORD); // حقل الباسورد الحالي - شوف الملحوظة فوق
        tap("btnLogin");

        waitForActivity("RiderHomeActivity");
        assertTrue(currentActivity().contains("RiderHomeActivity"));
    }

    @Test
    void login_wrongPassword_staysOnLoginScreen() {
        type("etPhone", RIDER_PHONE);
        type("etVisa", "wrong-password");
        tap("btnLogin");

        // بيظهر Toast "بيانات الدخول غير صحيحة" ويفضل في نفس الشاشة
        try {
            Thread.sleep(3000); // وقت كافي لرد السيرفر
        } catch (InterruptedException ignored) {
        }
        assertTrue(currentActivity().contains("RiderLoginActivity"),
                "باسورد غلط لازم يفضل في شاشة الدخول، لكن الشاشة الحالية: " + currentActivity());
    }
}
