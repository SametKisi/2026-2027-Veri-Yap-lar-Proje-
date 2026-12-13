package backend.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import backend.model.Islem;
import backend.model.Kullanici;
import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.service.Dogrulama;
import backend.service.DogrulamaKodu;
import backend.service.KullaniciSistemi;
import backend.service.OtelSistemi;
import backend.service.SistemContext;
import backend.veriyapilari.FiyatBST;
import backend.veriyapilari.IslemYigini;
import backend.veriyapilari.OtelBagliListe;
import backend.veriyapilari.RezervasyonKuyrugu;

public class BackendTest {

    private static int gecenTest = 0;
    private static int kalanTest = 0;

    private static final String[] VERI_DOSYALARI = {
        "oteller.txt",
        "rezervasyonlar.txt",
        "kullanicilar.txt"
    };

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("     BACKEND OTOMATİK TEST PAKETİ");
        System.out.println("==========================================");

        // 1-4: Sadece RAM üzerinde çalışan saf veri yapısı ve doğrulama testleri
        bagliListeTestleri();
        fiyatBstTestleri();
        kuyrukVeYiginTestleri();
        dogrulamaVeOtpTestleri();

        // 5-7: Dosya kullanan sistem testleri (mevcut .txt dosyaları yedeklenip geri yüklenir)
        byte[][] yedekler = dosyalariYedekleVeTemizle();
        try {
            kullaniciSistemiTestleri();
            otelSistemiEntegrasyonTestleri();
            sistemContextTestleri();
        } finally {
            SistemContext.sifirla();
            dosyalariGeriYukle(yedekler);
        }

        System.out.println("\n==========================================");
        System.out.println("SONUÇ: " + gecenTest + " GEÇTİ | " + kalanTest + " KALDI");
        System.out.println("==========================================");
    }

    // ==================== 1. BAĞLI LİSTE TESTLERİ ====================
    private static void bagliListeTestleri() {
        baslik("1. OtelBagliListe (Çift Yönlü Bağlı Liste)");

        OtelBagliListe liste = new OtelBagliListe();
        Otel o1 = new Otel(1, "Ataşehir Otel", "İstanbul", 2500, 3);
        Otel o2 = new Otel(2, "Delice Otel", "Malatya", 1500, 2);
        Otel o3 = new Otel(3, "Demirel Otel", "Ankara", 3200, 4);

        kontrolEt("Ekleme çalışıyor", liste.ekle(o1) && liste.ekle(o2) && liste.ekle(o3) && liste.getElemanSayisi() == 3);
        kontrolEt("Aynı ID tekrar eklenemiyor", !liste.ekle(new Otel(2, "Sahte", "İzmir", 1000, 1)));
        kontrolEt("ID ile bulma çalışıyor", liste.bul(2) != null && liste.bul(2).getAd().equals("Delice Otel"));
        kontrolEt("Türkçe karakterli şehir/isim araması çalışıyor", liste.ismeVeyaSehireGoreAra("istanbul").length == 1);

        kontrolEt("Ortadan silme çalışıyor", liste.sil(2) != null && liste.getElemanSayisi() == 2);
        kontrolEt("Baştan (head) silme çalışıyor", liste.sil(1) != null && liste.getElemanSayisi() == 1);
        kontrolEt("Sondan (tail) silme çalışıyor", liste.sil(3) != null && liste.bosMu());
    }

    // ==================== 2. FİYAT BST TESTLERİ ====================
    private static void fiyatBstTestleri() {
        baslik("2. FiyatBST (İkili Arama Ağacı)");

        FiyatBST bst = new FiyatBST();
        Otel o1 = new Otel(1, "Otel A", "Malatya", 2000, 3);
        Otel o2 = new Otel(2, "Otel B", "Ankara", 1000, 3);
        Otel o3 = new Otel(3, "Otel C", "İzmir", 3000, 3);
        Otel o4 = new Otel(4, "Otel D", "Antalya", 2000, 3); // Eşit fiyat, farklı ID

        bst.ekle(o1);
        bst.ekle(o2);
        bst.ekle(o3);
        bst.ekle(o4);

        kontrolEt("Eşit fiyatlı oteller ID farkıyla eklendi", bst.getElemanSayisi() == 4);
        kontrolEt("En ucuz otel doğru", bst.enUcuz() == o2);
        kontrolEt("En pahalı otel doğru", bst.enPahali() == o3);

        Otel[] artan = bst.fiyataGoreSirala();
        kontrolEt("Artan sıralama (In-Order) doğru",
                artan[0] == o2 && artan[1] == o1 && artan[2] == o4 && artan[3] == o3);

        Otel[] azalan = bst.fiyataGoreAzalanSirala();
        kontrolEt("Azalan sıralama doğru", azalan[0] == o3 && azalan[3] == o2);

        Otel[] aralik = bst.fiyataGoreAra(1500, 2500);
        kontrolEt("Fiyat aralığı araması (1500-2500) doğru", aralik.length == 2);

        bst.sil(o1); // İki çocuklu kök düğüm silme testi
        kontrolEt("İki çocuklu düğüm silme sonrası ağaç düzeni korundu",
                bst.getElemanSayisi() == 3 && bst.fiyataGoreSirala()[1] == o4);
    }

    // ==================== 3. KUYRUK VE YIĞIN TESTLERİ ====================
    private static void kuyrukVeYiginTestleri() {
        baslik("3. RezervasyonKuyrugu (FIFO) & IslemYigini (LIFO)");

        RezervasyonKuyrugu kuyruk = new RezervasyonKuyrugu();
        Rezervasyon r1 = new Rezervasyon(1, 10, "Ali", "0555", 2, "Standart", "2026-12-10", "SIRADA");
        Rezervasyon r2 = new Rezervasyon(2, 20, "Veli", "0555", 1, "Standart", "2026-12-10", "SIRADA");
        Rezervasyon r3 = new Rezervasyon(3, 10, "Ayşe", "0555", 2, "Suit", "2026-12-11", "SIRADA");

        kuyruk.ekle(r1);
        kuyruk.ekle(r2);
        kuyruk.ekle(r3);

        kontrolEt("Kuyruk sıradaki kişi (FIFO) doğru", kuyruk.siradakiKisi() == r1 && kuyruk.getElemanSayisi() == 3);
        kontrolEt("Otel bazlı sıradakini çıkarma (Otel 20) doğru", kuyruk.otelIcinSiradakiniKaldir(20) == r2);
        kontrolEt("Kalanlardan ilk giren (Ali) önce çıkıyor", kuyruk.kaldir() == r1 && kuyruk.kaldir() == r3 && kuyruk.bosMu());

        IslemYigini yigin = new IslemYigini();
        Islem i1 = new Islem(Islem.Tur.OTEL_EKLE, "İlk");
        Islem i2 = new Islem(Islem.Tur.OTEL_SIL, "Son");
        yigin.islemKaydet(i1);
        yigin.islemKaydet(i2);

        kontrolEt("Yığın LIFO (son giren ilk çıkar) doğru",
                yigin.sonIslemiGor() == i2 && yigin.geriAl() == i2 && yigin.geriAl() == i1 && yigin.bosMu());
    }

    // ==================== 4. DOĞRULAMA & OTP TESTLERİ ====================
    private static void dogrulamaVeOtpTestleri() {
        baslik("4. Dogrulama (Kurallar) & DogrulamaKodu (OTP)");

        kontrolEt("Kullanıcı adı kuralları (büyük/küçük harf serbest, boşluk ve özel karakter yasak) doğru çalışıyor",
                Dogrulama.kullaniciAdiKontrol("samet_01") == null
                        && Dogrulama.kullaniciAdiKontrol("Samet_01") == null
                        && Dogrulama.kullaniciAdiKontrol("samet 01") != null
                        && Dogrulama.kullaniciAdiKontrol("1samet") != null
                        && Dogrulama.kullaniciAdiKontrol("abc") != null
                        && Dogrulama.kullaniciAdiKontrol("samet!1") != null);

        kontrolEt("Şifre kuralları (rakamla başlama, özel karakter, büyük/küçük/rakam) çalışıyor",
                Dogrulama.sifreKontrol("Samet123") == null
                        && Dogrulama.sifreKontrol("1Samet23") != null
                        && Dogrulama.sifreKontrol("Samet!12") != null
                        && Dogrulama.sifreKontrol("samet123") != null
                        && Dogrulama.sifreKontrol("SametAbc") != null
                        && Dogrulama.sifreKontrol("Ab1") != null);

        kontrolEt("E-posta doğrulama kuralları çalışıyor",
                Dogrulama.epostaKontrol("samet@ornek.com") == null
                        && Dogrulama.epostaKontrol("gecersiz.com") != null
                        && Dogrulama.epostaKontrol("sa;met@ornek.com") != null);

        kontrolEt("Telefon doğrulama (05 + 11 hane) çalışıyor",
                Dogrulama.telefonKontrol("05551234567") == null
                        && Dogrulama.telefonKontrol("04551234567") != null
                        && Dogrulama.telefonKontrol("0555123456") != null
                        && Dogrulama.telefonKontrol("0555abc4567") != null);

        kontrolEt("Otel bilgi doğrulama sınırları (yıldız, puan, ;) çalışıyor",
                Dogrulama.otelBilgiKontrol("Test", "Antalya", "Kemer", 2500, 3, 5, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") == null
                        && Dogrulama.otelBilgiKontrol("Test", "Antalya", "Kemer", 2500, 3, 6, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null
                        && Dogrulama.otelBilgiKontrol("Test", "Antalya", "Kemer", 2500, 3, 5, 10.5, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null
                        && Dogrulama.otelBilgiKontrol("Test;1", "Antalya", "Kemer", 2500, 3, 5, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null);

        kontrolEt("Otel üst/alt sınırları (oda <= 500, fiyat 100-250.000, şehirde rakam yok) çalışıyor",
                Dogrulama.otelBilgiKontrol("Test", "Antalya", "Kemer", 2500, 1000000, 5, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null
                        && Dogrulama.otelBilgiKontrol("Test", "Antalya", "Kemer", 50, 3, 5, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null
                        && Dogrulama.otelBilgiKontrol("Test", "Antalya", "Kemer", 300000, 3, 5, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null
                        && Dogrulama.otelBilgiKontrol("Test", "Antalya34", "Kemer", 2500, 3, 5, 9.2, 120, "Otel", "Wi-Fi", "Güzel", "otel_1.jpg") != null);

        DogrulamaKodu otp = new DogrulamaKodu();
        String kod = otp.yeniKodUret();
        kontrolEt("OTP tam 6 haneli sayısal kod üretiyor", kod != null && kod.matches("^[0-9]{6}$"));

        String yanlis = kod.equals("000000") ? "111111" : "000000";
        otp.dogrula(yanlis);
        otp.dogrula(yanlis);
        String ucuncuHata = otp.dogrula(yanlis);
        kontrolEt("3 hatalı denemede OTP iptal ediliyor", ucuncuHata != null && !otp.aktifKodVarMi());

        String yeniKod = otp.yeniKodUret();
        kontrolEt("Doğru OTP onaylanıp sıfırlanıyor", otp.dogrula(yeniKod) == null && !otp.aktifKodVarMi());

        DogrulamaKodu kisaOtp = new DogrulamaKodu(30);
        String kisaKod = kisaOtp.yeniKodUret();
        try {
            Thread.sleep(60);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        kontrolEt("Süresi dolan OTP reddediliyor", kisaOtp.dogrula(kisaKod) != null && !kisaOtp.aktifKodVarMi());

        Otel satirOtel = Otel.metinOtelOlustur(
                "99;Test Otel;İzmir;Çeşme;4500,5;3;4;8,7;250;Butik Otel;Evet;Wi-Fi,Plaj;Denize yakın.;otel_99.jpg");
        kontrolEt("14 alanlı satır (virgüllü puan ve Evet dahil) doğru ayrıştırılıyor",
                satirOtel.getIlce().equals("Çeşme")
                        && satirOtel.getFiyat() == 4500.5
                        && satirOtel.getPuan() == 8.7
                        && satirOtel.isUcretsizIptal()
                        && satirOtel.getOzellikDizisi().length == 2);
    }

    // ==================== 5. KULLANICI SİSTEMİ TESTLERİ ====================
    private static void kullaniciSistemiTestleri() {
        baslik("5. KullaniciSistemi (Kayıt, Giriş, Admin, 2 Aşamalı OTP)");

        KullaniciSistemi ks = new KullaniciSistemi();

        Kullanici admin = ks.girisYap("admin", "admin123");
        kontrolEt("Varsayılan admin hesabı otomatik oluştu", admin != null && admin.adminMi());

        Kullanici musteri = ks.kayitOl("samet", "12345");
        kontrolEt("Yeni müşteri kaydı başarılı", musteri != null && !musteri.adminMi());
        kontrolEt("Aynı kullanıcı adıyla ikinci kayıt (büyük/küçük harf dahil) engellendi",
                ks.kayitOl("samet", "99999") == null && ks.kayitOl("SAMET", "99999") == null);
        kontrolEt("Hatalı şifre reddedildi", ks.girisYap("samet", "yanlis") == null);
        kontrolEt("Doğru giriş (harf büyüklüğünden bağımsız) sonrası aktif kullanıcı atandı",
                ks.girisYap("SAMET", "12345") != null && ks.getAktifKullanici().getKullaniciAdi().equals("samet"));

        ks.cikisYap();
        kontrolEt("Çıkış işlemi aktif kullanıcıyı temizledi", ks.getAktifKullanici() == null);

        // Yeni 2 aşamalı doğrulamalı kayıt testleri
        kontrolEt("Kurallara aykırı şifreyle kod üretimi engellendi",
                ks.kayitKoduOlustur("ahmet_01", "1Ahmet23", "ahmet@test.com", "05559876543") == null
                        && ks.getSonHataMesaji() != null);

        String otpKodu = ks.kayitKoduOlustur("Ahmet_01", "Ahmet123", "ahmet@test.com", "05559876543");
        kontrolEt("Büyük harfli kullanıcı adıyla kod üretildi, onay öncesi kullanıcı kaydedilmedi",
                otpKodu != null && ks.bekleyenKayitVarMi() && ks.girisYap("Ahmet_01", "Ahmet123") == null);

        String yanlisKod = otpKodu.equals("123456") ? "654321" : "123456";
        String hata = ks.kayitKoduDogrulaVeTamamla(yanlisKod);
        kontrolEt("Yanlış kodda kayıt tamamlanmadı ve kalan hak 2'ye düştü",
                hata != null && ks.getKalanKodDenemeHakki() == 2);

        String sonuc = ks.kayitKoduDogrulaVeTamamla(otpKodu);
        Kullanici epostaIleGiris = ks.girisYap("ahmet@test.com", "Ahmet123");
        kontrolEt("Doğru kodla kayıt tamamlandı ve e-posta ile giriş başarılı",
                sonuc == null && !ks.bekleyenKayitVarMi()
                        && epostaIleGiris != null
                        && epostaIleGiris.getKullaniciAdi().equals("Ahmet_01"));

        kontrolEt("Aynı kullanıcı adı (küçük harfle), e-posta veya telefonla ikinci kayıt engellendi",
                ks.kayitKoduOlustur("ahmet_01", "Mehmet123", "farkli@test.com", "05551112244") == null
                        && ks.kayitKoduOlustur("mehmet_02", "Mehmet123", "ahmet@test.com", "05551112233") == null
                        && ks.kayitKoduOlustur("mehmet_02", "Mehmet123", "mehmet@test.com", "05559876543") == null);

        KullaniciSistemi yeniKs = new KullaniciSistemi();
        Kullanici yuklenen = yeniKs.girisYap("ahmet@test.com", "Ahmet123");
        kontrolEt("5 alanlı kullanıcı (e-posta + telefon) dosyadan eksiksiz yüklendi",
                yuklenen != null
                        && yuklenen.getEposta().equals("ahmet@test.com")
                        && yuklenen.getTelefon().equals("05559876543"));
    }

    // ==================== 6. UÇTAN UCA ENTEGRASYON TESTLERİ ====================
    private static void otelSistemiEntegrasyonTestleri() {
        baslik("6. OtelSistemi (14 Alan + Silme Koruması + BST + Kuyruk + Undo + Dosya)");

        OtelSistemi sistem = new OtelSistemi();

        Otel o1 = sistem.otelEkle("Delice Otel", "Malatya", 2000, 1); // Tek odalı (kuyruk testi için)
        Otel o2 = sistem.otelEkle("Ataşehir Otel", "İstanbul", 3500, 2);
        kontrolEt("Otel ekleme başarılı", o1 != null && o2 != null && sistem.otelleriGetir().length == 2);

        // Güncelleme + BST senkronu + Undo testi
        sistem.otelGuncelle(o1.getId(), "Delice Grand", "Malatya", 5000, 1);
        kontrolEt("Fiyat güncellenince BST de güncellendi", sistem.enPahali().getId() == o1.getId());

        sistem.sonIslemiGeriAl();
        kontrolEt("Güncelleme geri alındı (eski ad, eski fiyat ve BST düzeni döndü)",
                sistem.otelBul(o1.getId()).getAd().equals("Delice Otel") && sistem.enUcuz().getId() == o1.getId());

        // Rezervasyon + Kuyruk (FIFO) testi
        Rezervasyon r1 = sistem.rezervasyonYap(o1.getId(), "Ali", "05551112233", 2, "Standart", "2026-12-10");
        Rezervasyon r2 = sistem.rezervasyonYap(o1.getId(), "Veli", "05554445566", 1, "Standart", "2026-12-10");
        Rezervasyon r3 = sistem.rezervasyonYap(o1.getId(), "Ayşe", "05557778899", 2, "Suit", "2026-12-11");

        kontrolEt("Boş oda varken ilk rezervasyon ONAYLANDI",
                r1 != null && r1.getDurum().equals("ONAYLANDI") && sistem.otelBul(o1.getId()).getBosOdaSayisi() == 0);
        kontrolEt("Oda dolunca sonraki rezervasyonlar SIRADA kuyruğuna girdi",
                r2.getDurum().equals("SIRADA") && r3.getDurum().equals("SIRADA")
                        && sistem.bekleyenRezervasyonlariGetir().length == 2);

        // Son rezervasyonu (Ayşe) geri al
        sistem.sonIslemiGeriAl();
        kontrolEt("Rezervasyon geri alma (Undo) kuyruktan kaldırdı",
                sistem.bekleyenRezervasyonlariGetir().length == 1);

        // Ali iptal edince sıradaki ilk kişi (Veli) otomatik onaylanmalı
        sistem.rezervasyonIptalEt(r1.getId());
        kontrolEt("İptal sonrası kuyruktaki ilk kişi (Veli) otomatik ONAYLANDI",
                sistem.bekleyenRezervasyonlariGetir().length == 0
                        && sistem.onayliRezervasyonlariGetir().length == 1
                        && sistem.onayliRezervasyonlariGetir()[0].getMusteriAdi().equals("Veli"));

        // Aktif rezervasyonu olan o1 silinememeli
        kontrolEt("Aktif rezervasyonu olan otelin silinmesi engellendi",
                sistem.otelinAktifRezervasyonuVarMi(o1.getId()) && sistem.otelSil(o1.getId()) == null);

        // Rezervasyonu olmayan o2 silinip geri alınabilmeli
        sistem.otelSil(o2.getId());
        kontrolEt("Otel silme çalışıyor", sistem.otelleriGetir().length == 1);
        sistem.sonIslemiGeriAl();
        kontrolEt("Otel silme geri alındı (Linked List + BST geri yüklendi)",
                sistem.otelleriGetir().length == 2 && sistem.enPahali().getId() == o2.getId());

        // 14 alanlı yeni otel ekleme, güncelleme ve Undo testi
        Otel o3 = sistem.otelEkle("Maxx Royal Kemer", "Antalya", "Kemer", 8500, 4,
                5, 9.4, 1240, "Tatil Köyü", true,
                "Ücretsiz Wi-Fi,Havuz,SPA", "Denize sıfır lüks tatil.", "otel_1.jpg");
        kontrolEt("14 alanlı otel ekleme ve özellik dizisi çalışıyor",
                o3 != null && o3.getIlce().equals("Kemer") && o3.getOzellikDizisi().length == 3);

        sistem.otelGuncelle(o3.getId(), "Maxx Royal Belek", "Antalya", "Belek", 9500, 2,
                4, 8.9, 1300, "Otel", false, "Wi-Fi", "Güncel açıklama.", "otel_2.jpg");
        sistem.sonIslemiGeriAl();
        Otel geriDonen = sistem.otelBul(o3.getId());
        kontrolEt("14 alanlı güncelleme geri alındığında tüm yeni alanlar eski haline döndü",
                geriDonen.getIlce().equals("Kemer")
                        && geriDonen.getYildiz() == 5
                        && geriDonen.getPuan() == 9.4
                        && geriDonen.getYorumSayisi() == 1240
                        && geriDonen.isUcretsizIptal()
                        && geriDonen.getGorsel().equals("otel_1.jpg"));

        // Kalıcılık testi: Program kapanıp yeniden açılmış gibi yeni nesne oluştur
        OtelSistemi yeniOturum = new OtelSistemi();
        Otel yuklenenO3 = yeniOturum.otelBul(o3.getId());
        kontrolEt("Dosyadan yeniden yükleme (kalıcılık) 14 alan ve rezervasyonlarla eksiksiz çalışıyor",
                yeniOturum.otelleriGetir().length == 3
                        && yuklenenO3 != null
                        && yuklenenO3.getIlce().equals("Kemer")
                        && yuklenenO3.getPuan() == 9.4
                        && yuklenenO3.getGorsel().equals("otel_1.jpg")
                        && yeniOturum.onayliRezervasyonlariGetir().length == 1
                        && yeniOturum.onayliRezervasyonlariGetir()[0].getMusteriAdi().equals("Veli"));
    }

    // ==================== 7. SİSTEM CONTEXT (SINGLETON) TESTLERİ ====================
    private static void sistemContextTestleri() {
        baslik("7. SistemContext (Frontend Singleton Köprüsü)");

        SistemContext.sifirla();
        SistemContext c1 = SistemContext.getInstance();
        SistemContext c2 = SistemContext.getInstance();
        kontrolEt("SistemContext tekil (Singleton) nesne döndürüyor", c1 == c2);

        c1.getKullaniciSistemi().girisYap("admin", "admin123");
        kontrolEt("Admin oturumu tüm ekranlar arasında ortak paylaşılıyor",
                c2.adminOturumuAcikMi() && c2.getAktifKullanici().getKullaniciAdi().equals("admin"));

        Otel secilen = c1.getOtelSistemi().otelleriGetir()[0];
        c1.setSeciliOtel(secilen);
        boolean seciliAktarildi = (c2.getSeciliOtel() == secilen);
        c1.oturumuKapat();
        kontrolEt("Seçili otel aktarımı ve oturum kapatma çalışıyor",
                seciliAktarildi && c2.getAktifKullanici() == null && c2.getSeciliOtel() == null);
    }

    // ==================== YARDIMCI METOTLAR ====================
    private static void baslik(String metin) {
        System.out.println("\n--- " + metin + " ---");
    }

    private static void kontrolEt(String testAdi, boolean kosul) {
        if (kosul) {
            gecenTest++;
            System.out.println("  [GEÇTİ] " + testAdi);
        } else {
            kalanTest++;
            System.out.println("  [KALDI] " + testAdi);
        }
    }

    private static byte[][] dosyalariYedekleVeTemizle() {
        byte[][] yedekler = new byte[VERI_DOSYALARI.length][];
        for (int i = 0; i < VERI_DOSYALARI.length; i++) {
            Path p = Path.of(VERI_DOSYALARI[i]);
            try {
                if (Files.exists(p)) {
                    yedekler[i] = Files.readAllBytes(p);
                    Files.delete(p);
                }
            } catch (IOException e) {
                System.out.println("Yedekleme hatası: " + e.getMessage());
            }
        }
        return yedekler;
    }

    private static void dosyalariGeriYukle(byte[][] yedekler) {
        for (int i = 0; i < VERI_DOSYALARI.length; i++) {
            Path p = Path.of(VERI_DOSYALARI[i]);
            try {
                if (yedekler[i] != null) {
                    Files.write(p, yedekler[i]);
                } else {
                    Files.deleteIfExists(p);
                }
            } catch (IOException e) {
                System.out.println("Geri yükleme hatası: " + e.getMessage());
            }
        }
    }
}