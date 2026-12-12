package backend.service;

import java.util.Locale;

import backend.file.KullaniciDosyaYoneticisi;
import backend.model.Kullanici;
import backend.veriyapilari.KullaniciListesi;

public class KullaniciSistemi {

    private KullaniciListesi liste;
    private KullaniciDosyaYoneticisi dosyaYoneticisi;
    private Kullanici aktifKullanici;

    private DogrulamaKodu dogrulamaKodu;
    private Kullanici bekleyenKullanici;
    private String sonHataMesaji;

    public KullaniciSistemi() {
        this.liste = new KullaniciListesi();
        this.dosyaYoneticisi = new KullaniciDosyaYoneticisi();
        this.dogrulamaKodu = new DogrulamaKodu();
        this.dosyaYoneticisi.kullanicilariOku(liste);
        varsayilanAdminKontrol();
    }

    // Sistemde hiç admin yoksa giriş yapılabilmesi için varsayılan admin ekler.
    private void varsayilanAdminKontrol() {
        for (Kullanici k : liste.tumKullanicilariGetir()) {
            if (k.adminMi()) {
                return;
            }
        }
        if (liste.ekle(new Kullanici("admin", "admin123", "admin", "admin@otelsistemi.com", "05000000000"))) {
            dosyaYoneticisi.kullanicilariKaydet(liste);
        }
    }

    // Tüm kayıt alanlarını ve benzersizlik kurallarını kontrol eder. Hata yoksa null döner.
    public String kayitBilgileriniKontrolEt(String kullaniciAdi, String sifre, String eposta, String telefon) {
        String hata = Dogrulama.kullaniciAdiKontrol(kullaniciAdi);
        if (hata != null) {
            return hata;
        }

        hata = Dogrulama.sifreKontrol(sifre);
        if (hata != null) {
            return hata;
        }

        hata = Dogrulama.epostaKontrol(eposta);
        if (hata != null) {
            return hata;
        }

        hata = Dogrulama.telefonKontrol(telefon);
        if (hata != null) {
            return hata;
        }

        if (liste.bul(kullaniciAdi.trim()) != null) {
            return "Bu kullanıcı adı zaten alınmış.";
        }
        if (liste.epostaIleBul(eposta.trim()) != null) {
            return "Bu e-posta adresi ile kayıtlı bir hesap zaten var.";
        }
        if (liste.telefonIleBul(telefon.trim()) != null) {
            return "Bu telefon numarası ile kayıtlı bir hesap zaten var.";
        }

        return null;
    }

    // Aşama 1: Bilgileri doğrular, geçici kullanıcıyı beklemeye alır ve 6 haneli kod döndürür.
    // Hata varsa null döner; hata metni getSonHataMesaji() ile alınır.
    public String kayitKoduOlustur(String kullaniciAdi, String sifre, String eposta, String telefon) {
        String hata = kayitBilgileriniKontrolEt(kullaniciAdi, sifre, eposta, telefon);
        if (hata != null) {
            this.sonHataMesaji = hata;
            return null;
        }

        this.sonHataMesaji = null;
        this.bekleyenKullanici = new Kullanici(
                kullaniciAdi.trim(), sifre, "musteri", eposta.trim(), telefon.trim());
        return dogrulamaKodu.yeniKodUret();
    }

    // Aşama 2: 6 haneli kodu doğrular; doğruysa kullanıcıyı kalıcı olarak kaydeder ve null döner.
    public String kayitKoduDogrulaVeTamamla(String girilenKod) {
        if (bekleyenKullanici == null) {
            this.sonHataMesaji = "Önce kayıt bilgilerinizi girip doğrulama kodu isteyiniz.";
            return this.sonHataMesaji;
        }

        String hata = dogrulamaKodu.dogrula(girilenKod);
        if (hata != null) {
            this.sonHataMesaji = hata;
            // Kod süresi dolduysa veya 3 deneme hakkı bittiyse bekleyen kaydı da temizle.
            if (!dogrulamaKodu.aktifKodVarMi()) {
                this.bekleyenKullanici = null;
            }
            return hata;
        }

        boolean eklendi = liste.ekle(bekleyenKullanici);
        this.bekleyenKullanici = null;

        if (!eklendi) {
            this.sonHataMesaji = "Kayıt tamamlanamadı: bilgiler başka bir hesapla çakışıyor.";
            return this.sonHataMesaji;
        }

        dosyaYoneticisi.kullanicilariKaydet(liste);
        this.sonHataMesaji = null;
        return null;
    }

    public void bekleyenKaydiIptalEt() {
        this.bekleyenKullanici = null;
        this.dogrulamaKodu.sifirla();
        this.sonHataMesaji = null;
    }

    public boolean bekleyenKayitVarMi() {
        return bekleyenKullanici != null && dogrulamaKodu.aktifKodVarMi();
    }

    public int getKalanKodDenemeHakki() {
        return dogrulamaKodu.getKalanHak();
    }

    public long getKalanKodSureSaniye() {
        return dogrulamaKodu.getKalanSureSaniye();
    }

    public String getSonHataMesaji() {
        return sonHataMesaji;
    }

    // Eski 2 parametreli çağrılarla (mevcut testler ve eski ekranlar) uyumluluk için.
    public Kullanici kayitOl(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || sifre == null) {
            return null;
        }

        kullaniciAdi = kullaniciAdi.trim();

        if (kullaniciAdi.isEmpty() || sifre.length() < 4) {
            return null;
        }
        if (kullaniciAdi.contains(";") || sifre.contains(";")) {
            return null;
        }
        if (liste.bul(kullaniciAdi) != null) {
            return null;
        }

        Kullanici yeni = new Kullanici(kullaniciAdi, sifre, "musteri");
        if (liste.ekle(yeni)) {
            dosyaYoneticisi.kullanicilariKaydet(liste);
            return yeni;
        }
        return null;
    }

    // Hem kullanıcı adı hem e-posta ile giriş yapılabilir.
    public Kullanici girisYap(String kullaniciAdiVeyaEposta, String sifre) {
        if (kullaniciAdiVeyaEposta == null || sifre == null) {
            return null;
        }

        String temiz = kullaniciAdiVeyaEposta.trim();
        Kullanici bulunan = liste.girisKimligiIleBul(temiz);
        if (bulunan == null) {
            bulunan = liste.girisKimligiIleBul(temiz.toLowerCase(Locale.ENGLISH));
        }

        if (bulunan != null && bulunan.getSifre().equals(sifre)) {
            this.aktifKullanici = bulunan;
            return bulunan;
        }
        return null;
    }

    public void cikisYap() {
        this.aktifKullanici = null;
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    public Kullanici[] tumKullanicilariGetir() {
        return liste.tumKullanicilariGetir();
    }
}