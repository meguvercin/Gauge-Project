package com.testinium.And.Util.Driver;

import com.testinium.And.Backend.TestiniumAutomationContext;
import com.thoughtworks.gauge.BeforeSuite;
import com.thoughtworks.gauge.AfterSuite;
import com.thoughtworks.gauge.BeforeScenario;
import com.thoughtworks.gauge.AfterScenario;
import com.thoughtworks.gauge.ExecutionContext;
import io.appium.java_client.android.AndroidDriver;
import java.net.MalformedURLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import com.testinium.And.Backend.ContextKeys;
import com.testinium.And.Util.Report.ExcelUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Driver {
    private static final Logger log = LoggerFactory.getLogger(Driver.class);
    public static AndroidDriver driver; // Generic AppiumDriver yerine AndroidDriver

    @BeforeSuite
    public void initializeDriver() throws MalformedURLException {
        log.info("Gauge: Driver başlatılıyor...");
        driver = DriverFactory.getDriver(); // DriverFactory'den driver alma (implicit wait içinde ayarlanıyor)
        log.info("Gauge: Driver başarıyla başlatıldı");
    }

    @BeforeScenario
    public void beforeScenario(ExecutionContext executionContext) {
        TestiniumAutomationContext.initializeContext();
        String scenarioName = executionContext.getCurrentScenario().getName();
        TestiniumAutomationContext.addContext(ContextKeys.CASENAME, scenarioName);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        TestiniumAutomationContext.addContext(ContextKeys.STARTTIME, sdf.format(Calendar.getInstance().getTime()));
        log.info("Gauge: Senaryo başlatılıyor: " + scenarioName);
    }

    @AfterScenario
    public void afterScenario(ExecutionContext executionContext) {
        if (driver != null) {
            String currentContext = driver.getContext();
            if (currentContext != null && !currentContext.equals("NATIVE_APP")) {
                driver.context("NATIVE_APP");
            }
        }

        ExcelUtil excelUtil = ExcelUtil.getInstance();
        String domain = executionContext.getCurrentSpecification().getName();
        String testCase = executionContext.getCurrentScenario().getName();
        boolean isFailed = executionContext.getCurrentScenario().getIsFailing();
        String message = TestiniumAutomationContext.getContextValue(ContextKeys.EXCEPTION);
        String ssLink = TestiniumAutomationContext.getContextValue(ContextKeys.SSLINK);
        String loginData = TestiniumAutomationContext.getContextValue(ContextKeys.EMAIL);
        String startTime = TestiniumAutomationContext.getContextValue(ContextKeys.STARTTIME);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        long startLong = 0L;
        try {
            startLong = sdf.parse(startTime).getTime();
        } catch (ParseException e) {
            log.error("Zaman parse edilemedi: " + e.getMessage());
        }
        long endLong = Calendar.getInstance().getTime().getTime();
        long durationLong = endLong - startLong;
        long durationSeconds = durationLong / 1000 % 60;
        long durationMinutes = durationLong / (60 * 1000) % 60;
        String duration = durationMinutes + ":" + durationSeconds;
        excelUtil.createReportSheet(domain, testCase, isFailed, message, ssLink, loginData, startTime, duration);
        log.info("Gauge: Senaryo tamamlandı: " + testCase);
    }

    @AfterSuite
    public void closeDriver() {
        // Test bitince uygulamayı kapatmıyoruz, açık bırakıyoruz
        if (driver != null) {
            log.info("Gauge: Testler tamamlandı, uygulama açık bırakılıyor...");
            // driver.quit(); // Bu satırı kaldırdık - uygulama açık kalacak
        }
    }
}
