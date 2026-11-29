package com.edfaaly.uitest;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * اختبارات Selenium للوحة تحكم الإدارة (Web Dashboard).
 * الافتراضات: الـ backend شغال وقاعدة البيانات متعملها seed (سائقين + راكبين + مشاوير + مدفوعات + تقييمات)
 * وفيه حساب إدارة. كل ده بيتحكم فيه بخواص النظام:
 *   -Dbase.url=http://localhost:8080  -Dadmin.phone=01000000000  -Dadmin.password=admin123
 *   -Drider.phone=01000000013  -Drider.password=password123
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DashboardSeleniumTest {

    private static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080");
    private static final String ADMIN_PHONE = System.getProperty("admin.phone", "01000000000");
    private static final String ADMIN_PASSWORD = System.getProperty("admin.password", "admin123");
    private static final String RIDER_PHONE = System.getProperty("rider.phone", "01000000013");
    private static final String RIDER_PASSWORD = System.getProperty("rider.password", "password123");
    private static final String DASHBOARD_URL = BASE_URL + "/dashboard/";

    private static WebDriver driver;
    private static WebDriverWait wait;

    @BeforeAll
    static void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1400,900");
        // تعطيل مدير كلمات السر في Chrome - بيمسك الكيبورد بعد أول login ناجح وبيضيّع الاختبارات
        options.setExperimentalOption("prefs", java.util.Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    static void tearDown() {
        if (driver != null) driver.quit();
    }

    private void openLoggedOut() {
        driver.get(DASHBOARD_URL);
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear();");
        driver.get(DASHBOARD_URL);
    }

    private void loginAs(String phone, String password) {
        openLoggedOut();
        driver.findElement(By.id("phone")).sendKeys(phone);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-btn")).click();
    }

    private void loginAsAdmin() {
        loginAs(ADMIN_PHONE, ADMIN_PASSWORD);
        try {
            wait.until(d -> d.findElement(By.id("dashboard-section")).isDisplayed()
                    || d.findElement(By.id("login-error")).isDisplayed());
        } catch (Exception e) {
            System.out.println("DEBUG page=" + driver.getCurrentUrl()
                    + " loginError=" + driver.findElement(By.id("login-error")).getText()
                    + " dashHidden=" + driver.findElement(By.id("dashboard-section")).getAttribute("hidden"));
            throw e;
        }
        if (driver.findElement(By.id("login-error")).isDisplayed()) {
            fail("Admin login showed error: " + driver.findElement(By.id("login-error")).getText());
        }
    }

    private void openTab(String tab) {
        driver.findElement(By.cssSelector(".tab-btn[data-tab='" + tab + "']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tab-" + tab)));
    }

    private int rowCount(String tableId) {
        List<WebElement> rows = driver.findElements(By.cssSelector("#" + tableId + " tbody tr"));
        return rows.size();
    }

    @Test
    @Order(1)
    void loginPage_rendersAllElements() {
        openLoggedOut();
        assertTrue(driver.getTitle().contains("ادفعلي"));
        assertTrue(driver.findElement(By.id("login-section")).isDisplayed());
        assertTrue(driver.findElement(By.id("phone")).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());
        assertTrue(driver.findElement(By.id("login-btn")).isDisplayed());
        assertFalse(driver.findElement(By.id("dashboard-section")).isDisplayed());
    }

    @Test
    @Order(2)
    void login_wrongPassword_showsError() {
        loginAs(ADMIN_PHONE, "wrong-password");
        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-error")));
        assertFalse(error.getText().isBlank());
        assertTrue(driver.findElement(By.id("login-section")).isDisplayed());
    }

    @Test
    @Order(3)
    void login_nonAdminAccount_showsNotAdminError() {
        loginAs(RIDER_PHONE, RIDER_PASSWORD);
        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-error")));
        assertTrue(error.getText().contains("مش حساب إدارة"));
        assertTrue(driver.findElement(By.id("login-section")).isDisplayed());
    }

    @Test
    @Order(4)
    void login_admin_showsDashboardWithStats() {
        loginAsAdmin();
        assertTrue(driver.findElement(By.id("dashboard-section")).isDisplayed());
        // كروت الإحصائيات بتتملى من الـ API
        wait.until(d -> !d.findElement(By.id("stat-drivers")).getText().equals("-"));
        assertEquals("2", driver.findElement(By.id("stat-drivers")).getText());
        assertEquals("2", driver.findElement(By.id("stat-riders")).getText());
        assertFalse(driver.findElement(By.id("stat-trips")).getText().equals("-"));
        assertFalse(driver.findElement(By.id("stat-revenue")).getText().equals("-"));
    }

    @Test
    @Order(5)
    void tripsTab_listsSeededTrips() {
        loginAsAdmin();
        openTab("trips");
        assertTrue(rowCount("table-trips") >= 2);
        String tableText = driver.findElement(By.id("table-trips")).getText();
        assertTrue(tableText.contains("Ahmed Hassan"));
        assertTrue(tableText.contains("ACTIVE") || tableText.contains("CLOSED"));
    }

    @Test
    @Order(6)
    void transactionsTab_listsSeededPayments() {
        loginAsAdmin();
        openTab("transactions");
        assertTrue(rowCount("table-transactions") >= 4);
        String tableText = driver.findElement(By.id("table-transactions")).getText();
        assertTrue(tableText.contains("SUCCESS"));
        assertTrue(tableText.contains("WALLET"));
    }

    @Test
    @Order(7)
    void driversTab_listsSeededDrivers() {
        loginAsAdmin();
        openTab("drivers");
        assertEquals(2, rowCount("table-drivers"));
        String tableText = driver.findElement(By.id("table-drivers")).getText();
        assertTrue(tableText.contains("Ahmed Hassan"));
        assertTrue(tableText.contains("ABC1234"));
    }

    @Test
    @Order(8)
    void feedbackTab_listsRatings() {
        loginAsAdmin();
        openTab("feedback");
        assertTrue(rowCount("table-feedback") >= 2);
        String tableText = driver.findElement(By.id("table-feedback")).getText();
        assertTrue(tableText.contains("Ahmed Hassan"));
    }

    @Test
    @Order(9)
    void logout_returnsToLoginScreen() {
        loginAsAdmin();
        driver.findElement(By.id("logout-btn")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-section")));
        assertTrue(driver.findElement(By.id("login-section")).isDisplayed());
        // بعد الخروج الصفحة بتحميلها من الأول بترجع لشاشة الدخول مش للوحة
        driver.get(DASHBOARD_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-section")));
        assertTrue(driver.findElement(By.id("login-section")).isDisplayed());
    }
}
