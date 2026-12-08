package backend.service;

import java.security.SecureRandom;

public class DogrulamaKodu {

    public static final long VARSAYILAN_SURE_MS = 2 * 60 * 1000L; // 2 dakika
    public static final int MAX_DENEME = 3;

    private final SecureRandom random;
    private final long gecerlilikSuresiMs;
    private String bekleyenKod;
    private long olusturmaZamani;
    private int kalanHak;

    public DogrulamaKodu() {
        this(VARSAYILAN_SURE_MS);
    }

    // Otomatik testlerde süre dolumunu hızlıca test edebilmek için.
    public DogrulamaKodu(long gecerlilikSuresiMs) {
        this.random = new SecureRandom();
        this.gecerlilikSuresiMs = Math.max(1L, gecerlilikSuresiMs);
    }

    // 100000 - 999999 arası tam 6 haneli kod üretir.
    public String yeniKodUret() {
        int sayi = 100000 + random.nextInt(900000);
        this.bekleyenKod = String.valueOf(sayi);
        this.olusturmaZamani = System.currentTimeMillis();
        this.kalanHak = MAX_DENEME;
        return this.bekleyenKod;
    }

    // Girilen kodu kontrol eder. Başarılıysa null, hatalıysa uyarı mesajı döner.
    public String dogrula(String girilenKod) {
        if (bekleyenKod == null) {
            return "Aktif bir doğrulama kodu yok. Önce yeni kod isteyiniz.";
        }
        if (suresiDolduMu()) {
            sifirla();
            return "Doğrulama kodunun süresi doldu. Lütfen yeni kod isteyiniz.";
        }
        if (girilenKod == null || girilenKod.trim().isEmpty()) {
            return "Doğrulama kodu boş bırakılamaz.";
        }
        if (bekleyenKod.equals(girilenKod.trim())) {
            sifirla();
            return null;
        }

        kalanHak--;
        if (kalanHak <= 0) {
            sifirla();
            return "3 kez hatalı kod girdiniz. Kod iptal edildi, yeni kod isteyiniz.";
        }
        return "Hatalı kod! Kalan deneme hakkınız: " + kalanHak;
    }

    public boolean aktifKodVarMi() {
        if (bekleyenKod == null) {
            return false;
        }
        if (suresiDolduMu()) {
            sifirla();
            return false;
        }
        return true;
    }

    public boolean suresiDolduMu() {
        return bekleyenKod != null
                && (System.currentTimeMillis() - olusturmaZamani > gecerlilikSuresiMs);
    }

    public int getKalanHak() {
        return aktifKodVarMi() ? kalanHak : 0;
    }

    public long getKalanSureSaniye() {
        if (!aktifKodVarMi()) {
            return 0;
        }
        long kalanMs = gecerlilikSuresiMs - (System.currentTimeMillis() - olusturmaZamani);
        return Math.max(0L, (kalanMs + 999L) / 1000L);
    }

    public void sifirla() {
        this.bekleyenKod = null;
        this.olusturmaZamani = 0L;
        this.kalanHak = 0;
    }
}