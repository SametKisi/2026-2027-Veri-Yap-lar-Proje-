package backend.service;

import backend.model.Kullanici;
import backend.model.Otel;

public class SistemContext {

    private static SistemContext instance;

    private OtelSistemi otelSistemi;
    private KullaniciSistemi kullaniciSistemi;
    private Otel seciliOtel;

    private SistemContext() {
        this.otelSistemi = new OtelSistemi();
        this.kullaniciSistemi = new KullaniciSistemi();
    }

    // Tüm JavaFX ekranlarının ortak kullanacağı tekil erişim noktası (Singleton).
    public static SistemContext getInstance() {
        if (instance == null) {
            instance = new SistemContext();
        }
        return instance;
    }

    public OtelSistemi getOtelSistemi() {
        return otelSistemi;
    }

    public KullaniciSistemi getKullaniciSistemi() {
        return kullaniciSistemi;
    }

    public Kullanici getAktifKullanici() {
        return kullaniciSistemi.getAktifKullanici();
    }

    public boolean adminOturumuAcikMi() {
        Kullanici aktif = kullaniciSistemi.getAktifKullanici();
        return aktif != null && aktif.adminMi();
    }

    public Otel getSeciliOtel() {
        return seciliOtel;
    }

    public void setSeciliOtel(Otel seciliOtel) {
        this.seciliOtel = seciliOtel;
    }

    public void oturumuKapat() {
        kullaniciSistemi.cikisYap();
        this.seciliOtel = null;
    }

    // Verileri dosyalardan yeniden yüklemek veya testlerde sıfırlamak için.
    public static void sifirla() {
        instance = null;
    }
}