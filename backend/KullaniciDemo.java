package backend;

public class KullaniciDemo {
    public static void main(String[] args) {
        KullaniciSistemi sistem = new KullaniciSistemi();

        System.out.println("--- 1) Admin girisi (dogru sifre) ---");
        Kullanici admin = sistem.girisYap("admin", "1234");
        if (admin != null) {
            System.out.println("Giris basarili, rol: " + admin.getRol());
        } else {
            System.out.println("Giris reddedildi");
        }

        System.out.println("--- 2) Admin girisi (yanlis sifre) ---");
        Kullanici yanlis = sistem.girisYap("admin", "yanlis");
        if (yanlis == null) {
            System.out.println("Giris reddedildi");
        }

        System.out.println("--- 3) Yeni kayit ---");
        Kullanici ali = sistem.kayitOl("ali", "1234");
        if (ali != null) {
            System.out.println("Kayit basarili, rol: " + ali.getRol());
        } else {
            System.out.println("Kayit reddedildi");
        }

        System.out.println("--- 4) Ayni kullanici adi (buyuk harfle) ---");
        Kullanici tekrar = sistem.kayitOl("ALI", "5678");
        if (tekrar == null) {
            System.out.println("Kayit reddedildi (ad zaten var)");
        }

        System.out.println("--- 5) Kisa sifre ---");
        Kullanici kisa = sistem.kayitOl("veli", "12");
        if (kisa == null) {
            System.out.println("Kayit reddedildi (sifre kisa)");
        }

        System.out.println("--- 6) Yeni kullanicinin girisi ---");
        Kullanici aliGiris = sistem.girisYap("ali", "1234");
        if (aliGiris != null) {
            System.out.println("Giris basarili, rol: " + aliGiris.getRol());
        } else {
            System.out.println("Giris reddedildi");
        }
    }
}