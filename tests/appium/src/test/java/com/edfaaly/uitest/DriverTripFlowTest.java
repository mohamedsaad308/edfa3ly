package com.edfaaly.uitest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * سيناريو المشوار الكامل للسائق:
 * دخول → الرئيسية → بدء مشوار → شاشة المشوار النشط → إنهاء المشوار → رجوع للرئيسية.
 *
 * محتاج: الباك إند شغال + سائق 01000000011 / password123 (موجود في seed.sql).
 */
class DriverTripFlowTest extends BaseTest {

    @Test
    void startThenEndTrip_returnsToDriverHome() {
        // 1) دخول السائق
        driver.executeScript("mobile: startActivity", java.util.Map.of(
                "intent", PACKAGE + "/.driver.DriverLoginActivity"));
        waitForActivity("DriverLoginActivity");
        type("etDriverPhone", "01000000011");
        type("etDriverAccount", "password123");
        tap("btnDriverLogin");
        waitForActivity("DriverHomeActivity");

        // 2) بدء مشوار جديد
        tap("btnStartTrip");
        waitForActivity("DriverTripStartActivity");
        type("etTripFrom", "Ramses");
        type("etTripTo", "Nasr City");
        tap("btnConfirmStartTrip");

        // 3) شاشة المشوار النشط بتعرض الإجمالي وعدد الركاب
        waitForActivity("DriverTripActiveActivity");
        assertTrue(byId("tvTripTotal").isDisplayed());
        assertTrue(byId("tvTripRidersCount").isDisplayed());

        // 4) إنهاء المشوار يرجع للرئيسية
        tap("btnEndTrip");
        waitForActivity("DriverHomeActivity");
        assertTrue(currentActivity().contains("DriverHomeActivity"));
    }
}
