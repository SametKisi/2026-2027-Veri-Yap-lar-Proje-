package backend.service;

import backend.file.KullaniciDosyaYoneticisi;
import backend.model.Kullanici;
import backend.veriyapilari.KullaniciListesi;

public class KullaniciSistemi {

    private KullaniciListesi liste;
    private KullaniciDosyaYoneticisi dosyaYoneticisi;
    private Kullanici aktifKullanici;

    public KullaniciSistemi() {
        this.liste = new KullaniciListesi();
        this.dosyaYoneticisi = new KullaniciDosyaYoneticisi();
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
        if (liste.ekle(new Kullanici("admin", "admin123", "admin"))) {
            dosyaYoneticisi.kullanicilariKaydet(liste);
        }
    }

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

    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || sifre == null) {
            return null;
        }

        Kullanici bulunan = liste.bul(kullaniciAdi.trim());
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