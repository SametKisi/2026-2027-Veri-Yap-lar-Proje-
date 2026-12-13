package backend.service;

public class Dogrulama {

    public static final double MIN_OTEL_FIYAT = 100.0;
    public static final double MAX_OTEL_FIYAT = 250000.0;
    public static final int MAX_BOS_ODA = 500;
    public static final int MAX_YORUM_SAYISI = 100000;

    private Dogrulama() {
        // Yardımcı (utility) sınıf olduğu için dışarıdan nesne üretilmesini engeller.
    }

    public static String kullaniciAdiKontrol(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            return "Kullanıcı adı boş bırakılamaz.";
        }
        if (kullaniciAdi.contains(" ")) {
            return "Kullanıcı adı boşluk içeremez.";
        }
        if (kullaniciAdi.length() < 4 || kullaniciAdi.length() > 20) {
            return "Kullanıcı adı 4 ile 20 karakter arasında olmalıdır.";
        }
        if (!Character.isLetter(kullaniciAdi.charAt(0))) {
            return "Kullanıcı adı harf ile başlamalıdır.";
        }
        if (kullaniciAdi.endsWith(".") || kullaniciAdi.contains("..")) {
            return "Kullanıcı adı nokta (.) ile bitemez ve art arda nokta içeremez.";
        }

        for (int i = 0; i < kullaniciAdi.length(); i++) {
            char c = kullaniciAdi.charAt(i);
            if (!(Character.isLetterOrDigit(c) || c == '_' || c == '.')) {
                return "Kullanıcı adı yalnızca harf, rakam, nokta (.) ve alt çizgi (_) içerebilir.";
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

        String temizAd = ad.trim();
        String temizSehir = sehir.trim();
        if (temizAd.length() < 2 || temizAd.length() > 80) {
            return "Otel adı 2 ile 80 karakter arasında olmalıdır.";
        }
        if (temizSehir.length() < 2 || temizSehir.length() > 40 || temizSehir.matches(".*\\d.*")) {
            return "Şehir adı 2 ile 40 karakter arasında olmalı ve rakam içermemelidir.";
        }
        if (ilce != null && !ilce.trim().isEmpty()) {
            String temizIlce = ilce.trim();
            if (temizIlce.length() < 2 || temizIlce.length() > 40 || temizIlce.matches(".*\\d.*")) {
                return "İlçe adı 2 ile 40 karakter arasında olmalı ve rakam içermemelidir.";
            }
        }
        if (ozellikler != null && ozellikler.trim().length() > 250) {
            return "Özellikler alanı en fazla 250 karakter olabilir.";
        }
        if (aciklama != null && aciklama.trim().length() > 500) {
            return "Açıklama alanı en fazla 500 karakter olabilir.";
        }
        if (!Double.isFinite(fiyat) || fiyat < MIN_OTEL_FIYAT || fiyat > MAX_OTEL_FIYAT) {
            return "Gecelik fiyat 100 ₺ ile 250.000 ₺ arasında olmalıdır.";
        }
        if (bosOdaSayisi < 0 || bosOdaSayisi > MAX_BOS_ODA) {
            return "Boş oda sayısı 0 ile " + MAX_BOS_ODA + " arasında olmalıdır.";
        }
        if (yildiz < 1 || yildiz > 5) {
            return "Yıldız sayısı 1 ile 5 arasında olmalıdır.";
        }
        if (!Double.isFinite(puan) || puan < 0.0 || puan > 10.0) {
            return "Müşteri puanı 0.0 ile 10.0 arasında olmalıdır.";
        }
        if (yorumSayisi < 0 || yorumSayisi > MAX_YORUM_SAYISI) {
            return "Yorum sayısı 0 ile " + MAX_YORUM_SAYISI + " arasında olmalıdır.";
        }
        return null;
    }
}