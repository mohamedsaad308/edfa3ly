package com.edfaaly.uitest;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * الأساس المشترك لكل اختبارات الـ UI:
 * - بيفتح التطبيق على إيموليتور/موبايل حقيقي عن طريق Appium (UiAutomator2)
 * - فيه helpers للبحث بالـ resource-id والكتابة والضغط
 *
 * متغيرات بيئة اختيارية:
 *   APPIUM_URL       افتراضي http://127.0.0.1:4723
 *   ANDROID_DEVICE   افتراضي emulator-5554
 *   EDFAALY_APK      مسار ملف الـ APK - افتراضي app-debug.apk
 *
 * لازم قبل التشغيل: السيرفر بتاع الباك إند شغال والموبايل/الإيموليتور واصل عليه
 * (شوف ApiClient في تطبيق الأندرويد لعنوان الـ API).
 */
public abstract class BaseTest {

    protected static final String PACKAGE = "com.edfaaly.app";

    protected AndroidDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void setUp() throws MalformedURLException {
        String appiumUrl = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        String deviceName = System.getenv().getOrDefault("ANDROID_DEVICE", "emulator-5554");
        String apkPath = System.getenv().getOrDefault("EDFAALY_APK", "app-debug.apk");

        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(deviceName)
                .setApp(apkPath)
                .setAutoGrantPermissions(true)
                .setNoReset(false)
                .setNewCommandTimeout(Duration.ofSeconds(120));

        driver = new AndroidDriver(new URL(appiumUrl), options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** عنصر بالـ resource-id بتاعه (من ملفات الـ XML) مع انتظار ظهوره */
    protected WebElement byId(String id) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(
                AppiumBy.id(PACKAGE + ":id/" + id)));
    }

    protected void type(String id, String text) {
        WebElement field = byId(id);
        field.clear();
        field.sendKeys(text);
    }

    protected void tap(String id) {
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id(PACKAGE + ":id/" + id))).click();
    }

    protected String currentActivity() {
        return driver.currentActivity();
    }

    /** ينتظر لحد ما الشاشة الحالية تبقى Activity معينة (جزء من الاسم) */
    protected void waitForActivity(String namePart) {
        wait.until(d -> ((AndroidDriver) d).currentActivity().contains(namePart));
    }
}
