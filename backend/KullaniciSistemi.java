package backend;

public class KullaniciSistemi {

    private KullaniciListesi liste;
    private KullaniciDosyaYoneticisi dosyaYoneticisi;

    public KullaniciSistemi() {
        liste = new KullaniciListesi();
        dosyaYoneticisi = new KullaniciDosyaYoneticisi();
        dosyaYoneticisi.kullanicilariOku(liste);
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
        liste.ekle(yeni);
        dosyaYoneticisi.kullanicilariKaydet(liste);
        return yeni;
    }

    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || sifre == null) {
            return null;
        }

        Kullanici bulunan = liste.bul(kullaniciAdi.trim());
        if (bulunan == null) {
            return null;
        }
        if (bulunan.getSifre().equals(sifre)) {
            return bulunan;
        }
        return null;
    }
}
