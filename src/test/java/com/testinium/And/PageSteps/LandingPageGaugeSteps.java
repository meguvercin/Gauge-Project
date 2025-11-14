package com.testinium.And.PageSteps;

import com.testinium.And.Util.Driver.Driver;
import com.testinium.And.Pages.LandingPage;
import com.thoughtworks.gauge.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LandingPageGaugeSteps {

    private static final Logger log = LoggerFactory.getLogger(LandingPageGaugeSteps.class);
    private LandingPage landingPage = new LandingPage();

    @Step("Kitapyurdu uygulaması açılır")
    public void kitapyurduUygulamasiAcilir() throws Exception {
        log.info("Gauge: Kitapyurdu uygulaması açılıyor...");
        // Driver zaten @BeforeSuite'te başlatıldı ve uygulama açıldı
        Thread.sleep(2000);
        log.info("Gauge: Kitapyurdu uygulaması başarıyla açıldı");
    }

    @Step("Uygulama kapanır")
    public void uygulamaKapanir() {
        log.info("Gauge: Uygulama kapatılıyor...");
        if (Driver.driver != null) {
            try {
                String packageName = "com.mobisoft.kitapyurdu";
                Driver.driver.terminateApp(packageName);
                log.info("Gauge: Uygulama başarıyla kapatıldı: " + packageName);
            } catch (Exception e) {
                log.error("Gauge: Uygulama kapatılırken hata oluştu: " + e.getMessage());
            }
        } else {
            log.warn("Gauge: Driver null, uygulama kapatılamadı");
        }
    }

    @Step("Ana sayfa yüklenir")
    public void anaSayfaYuklenir() {
        log.info("Gauge: Ana sayfa yükleniyor...");
        landingPage.verifyLandingPageExists();
        log.info("Gauge: Ana sayfa başarıyla yüklendi");
    }

    @Step("Kullanıcı bilgileri girilir")
    public void kullaniciGirisBilgileri() throws InterruptedException {
        log.info("Gauge: Kullanıcı giriş bilgileri giriliyor...");
        LandingPage.logoLogin();
    }

    @Step("Kullanıcı giriş işlemleri tamamlanır")
    public void kullaniciGirisIslemleri() {
        log.info("Gauge: Kullanıcı giriş işlemleri yapılıyor...");
        LandingPage.logoIsim();
        log.info("Gauge: Kullanıcı giriş işlemleri tamamlandı");
    }
}
