package backend.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import backend.model.Islem;
import backend.model.Kullanici;
import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.service.KullaniciSistemi;
import backend.service.OtelSistemi;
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

        // 1-3: Sadece RAM üzerinde çalışan saf veri yapısı testleri
        bagliListeTestleri();
        fiyatBstTestleri();
        kuyrukVeYiginTestleri();

        // 4-5: Dosya kullanan sistem testleri (mevcut .txt dosyaları yedeklenip geri yüklenir)
        byte[][] yedekler = dosyalariYedekleVeTemizle();
        try {
            kullaniciSistemiTestleri();
            otelSistemiEntegrasyonTestleri();
        } finally {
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

        List<Otel> artan = bst.fiyataGoreSirala();
        kontrolEt("Artan sıralama (In-Order) doğru",
                artan.get(0) == o2 && artan.get(1) == o1 && artan.get(2) == o4 && artan.get(3) == o3);

        List<Otel> azalan = bst.fiyataGoreAzalanSirala();
        kontrolEt("Azalan sıralama doğru", azalan.get(0) == o3 && azalan.get(3) == o2);

        List<Otel> aralik = bst.fiyataGoreAra(1500, 2500);
        kontrolEt("Fiyat aralığı araması (1500-2500) doğru", aralik.size() == 2);

        bst.sil(o1); // İki çocuklu kök düğüm silme testi
        kontrolEt("İki çocuklu düğüm silme sonrası ağaç düzeni korundu",
                bst.getElemanSayisi() == 3 && bst.fiyataGoreSirala().get(1) == o4);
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

    // ==================== 4. KULLANICI SİSTEMİ TESTLERİ ====================
    private static void kullaniciSistemiTestleri() {
        baslik("4. KullaniciSistemi (Kayıt, Giriş, Admin)");

        KullaniciSistemi ks = new KullaniciSistemi();

        Kullanici admin = ks.girisYap("admin", "admin123");
        kontrolEt("Varsayılan admin hesabı otomatik oluştu", admin != null && admin.adminMi());

        Kullanici musteri = ks.kayitOl("samet", "12345");
        kontrolEt("Yeni müşteri kaydı başarılı", musteri != null && !musteri.adminMi());
        kontrolEt("Aynı kullanıcı adıyla ikinci kayıt engellendi", ks.kayitOl("samet", "99999") == null);
        kontrolEt("Hatalı şifre reddedildi", ks.girisYap("samet", "yanlis") == null);
        kontrolEt("Doğru giriş sonrası aktif kullanıcı atandı",
                ks.girisYap("samet", "12345") != null && ks.getAktifKullanici().getKullaniciAdi().equals("samet"));

        ks.cikisYap();
        kontrolEt("Çıkış işlemi aktif kullanıcıyı temizledi", ks.getAktifKullanici() == null);
    }

    // ==================== 5. UÇTAN UCA ENTEGRASYON TESTLERİ ====================
    private static void otelSistemiEntegrasyonTestleri() {
        baslik("5. OtelSistemi (Tam Akış: BST + Kuyruk + Undo + Dosya)");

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

        // Otel silme + Undo testi
        sistem.otelSil(o2.getId());
        kontrolEt("Otel silme çalışıyor", sistem.otelleriGetir().length == 1);
        sistem.sonIslemiGeriAl();
        kontrolEt("Otel silme geri alındı (Linked List + BST geri yüklendi)",
                sistem.otelleriGetir().length == 2 && sistem.enPahali().getId() == o2.getId());

        // Kalıcılık testi: Program kapanıp yeniden açılmış gibi yeni nesne oluştur
        OtelSistemi yeniOturum = new OtelSistemi();
        kontrolEt("Dosyadan yeniden yükleme (kalıcılık) eksiksiz çalışıyor",
                yeniOturum.otelleriGetir().length == 2
                        && yeniOturum.onayliRezervasyonlariGetir().length == 1
                        && yeniOturum.onayliRezervasyonlariGetir()[0].getMusteriAdi().equals("Veli"));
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