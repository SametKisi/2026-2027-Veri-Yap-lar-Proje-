package backend.service;

public class Dogrulama {

    private Dogrulama() {
        // Yardımcı (utility) sınıf olduğu için dışarıdan nesne üretilmesini engeller.
    }

    public static String kullaniciAdiKontrol(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            return "Kullanıcı adı boş bırakılamaz.";
        }
        if (!kullaniciAdi.equals(kullaniciAdi.trim())) {
            return "Kullanıcı adı başında veya sonunda boşluk içeremez.";
        }
        if (kullaniciAdi.length() < 4 || kullaniciAdi.length() > 20) {
            return "Kullanıcı adı 4 ile 20 karakter arasında olmalıdır.";
        }
        if (!Character.isLowerCase(kullaniciAdi.charAt(0))) {
            return "Kullanıcı adı küçük harf ile başlamalıdır.";
        }
        if (kullaniciAdi.endsWith(".") || kullaniciAdi.contains("..")) {
            return "Kullanıcı adı nokta (.) ile bitemez ve art arda nokta içeremez.";
        }

        for (int i = 0; i < kullaniciAdi.length(); i++) {
            char c = kullaniciAdi.charAt(i);
            if (Character.isUpperCase(c)) {
                return "Kullanıcı adı büyük harf içeremez.";
            }
            if (!(Character.isLowerCase(c) || Character.isDigit(c) || c == '_' || c == '.')) {
                return "Kullanıcı adı yalnızca küçük harf, rakam, nokta (.) ve alt çizgi (_) içerebilir.";
            }
        }
        return null;
    }

    public static String sifreKontrol(String sifre) {
        if (sifre == null || sifre.isEmpty()) {
            return "Şifre boş bırakılamaz.";
        }
        if (sifre.length() < 6 || sifre.length() > 20) {
            return "Şifre 6 ile 20 karakter arasında olmalıdır.";
        }
        if (Character.isDigit(sifre.charAt(0))) {
            return "Şifre rakamla başlayamaz.";
        }

        boolean buyukVar = false;
        boolean kucukVar = false;
        boolean rakamVar = false;

        for (int i = 0; i < sifre.length(); i++) {
            char c = sifre.charAt(i);
            if (!Character.isLetterOrDigit(c)) {
                return "Şifre boşluk veya özel karakter içeremez.";
            }
            if (Character.isUpperCase(c)) {
                buyukVar = true;
            } else if (Character.isLowerCase(c)) {
                kucukVar = true;
            } else if (Character.isDigit(c)) {
                rakamVar = true;
            }
        }

        if (!buyukVar) {
            return "Şifre en az bir büyük harf içermelidir.";
        }
        if (!kucukVar) {
            return "Şifre en az bir küçük harf içermelidir.";
        }
        if (!rakamVar) {
            return "Şifre en az bir rakam içermelidir.";
        }
        return null;
    }

    public static String epostaKontrol(String eposta) {
        if (eposta == null || eposta.trim().isEmpty()) {
            return "E-posta adresi boş bırakılamaz.";
        }
        String temiz = eposta.trim();
        if (temiz.length() > 100 || temiz.contains(";") || temiz.contains(" ")) {
            return "Geçersiz e-posta formatı.";
        }
        if (!temiz.matches("^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Geçerli bir e-posta adresi giriniz (Örn: ad@ornek.com).";
        }
        return null;
    }

    public static String telefonKontrol(String telefon) {
        if (telefon == null || telefon.trim().isEmpty()) {
            return "Telefon numarası boş bırakılamaz.";
        }
        String temiz = telefon.trim();
        if (!temiz.matches("^05[0-9]{9}$")) {
            return "Telefon 05 ile başlamalı ve 11 haneli rakam olmalıdır (Örn: 05551234567).";
        }
        return null;
    }

    public static boolean noktaliVirgulIceriyorMu(String... metinler) {
        for (String metin : metinler) {
            if (metin != null && metin.contains(";")) {
                return true;
            }
        }
        return false;
    }

    public static String otelBilgiKontrol(String ad, String sehir, String ilce,
            double fiyat, int bosOdaSayisi, int yildiz, double puan, int yorumSayisi,
            String konaklamaTuru, String ozellikler, String aciklama, String gorsel) {
        if (ad == null || ad.trim().isEmpty()) {
            return "Otel adı boş bırakılamaz.";
        }
        if (sehir == null || sehir.trim().isEmpty()) {
            return "Şehir alanı boş bırakılamaz.";
        }
        if (noktaliVirgulIceriyorMu(ad, sehir, ilce, konaklamaTuru, ozellikler, aciklama, gorsel)) {
            return "Otel bilgilerinde noktalı virgül (;) karakteri kullanılamaz.";
        }
        if (!Double.isFinite(fiyat) || fiyat <= 0) {
            return "Gecelik fiyat 0'dan büyük olmalıdır.";
        }
        if (bosOdaSayisi < 0) {
            return "Boş oda sayısı negatif olamaz.";
        }
        if (yildiz < 1 || yildiz > 5) {
            return "Yıldız sayısı 1 ile 5 arasında olmalıdır.";
        }
        if (!Double.isFinite(puan) || puan < 0.0 || puan > 10.0) {
            return "Müşteri puanı 0.0 ile 10.0 arasında olmalıdır.";
        }
        if (yorumSayisi < 0) {
            return "Yorum sayısı negatif olamaz.";
        }
        return null;
    }
}