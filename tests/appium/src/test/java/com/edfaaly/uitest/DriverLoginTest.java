package com.edfaaly.uitest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * اختبارات شاشة دخول السائق (DriverLoginActivity).
 * محتاجة مستخدم سائق موجود: موبايل 01000000011 / باسورد password123 (موجود في seed.sql).
 *
 * الشاشة بتتفتح مباشرة عن طريق appActivity عشان مافيش لينك ليها من شاشة الراكب.
 */
class DriverLoginTest extends BaseTest {

    private static final String DRIVER_PHONE = "01000000011";
    private static final String DRIVER_PASSWORD = "password123";

    @Test
    void login_validDriver_opensDriverHome() {
        openDriverLogin();

        type("etDriverPhone", DRIVER_PHONE);
        type("etDriverAccount", DRIVER_PASSWORD); // حقل الباسورد في شاشة السائق
        tap("btnDriverLogin");

        waitForActivity("DriverHomeActivity");
        assertTrue(currentActivity().contains("DriverHomeActivity"));
    }

    @Test
    void login_emptyFields_staysOnLoginScreen() {
        openDriverLogin();

        tap("btnDriverLogin");

        assertTrue(currentActivity().contains("DriverLoginActivity"),
                "المفروض نفضل في شاشة دخول السائق، لكن الشاشة الحالية: " + currentActivity());
    }

    /** يفتح شاشة دخول السائق مباشرة بالـ Activity الكامل */
    private void openDriverLogin() {
        driver.executeScript("mobile: startActivity", java.util.Map.of(
                "intent", PACKAGE + "/.driver.DriverLoginActivity"));
        waitForActivity("DriverLoginActivity");
    }
}
