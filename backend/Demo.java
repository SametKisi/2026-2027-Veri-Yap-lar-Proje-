package backend;

public class Demo {
    public static void main(String[] args) {
        
        // - SAMET KİŞİ EKLEDİ.
        RezervasyonKuyrugu rezervasyonKuyrugu = new RezervasyonKuyrugu();

        rezervasyonKuyrugu.ekle(new Rezervasyon("Adar", "05000000001", "2", "101", "10.12.2026", "Beklemede"));
        rezervasyonKuyrugu.ekle(new Rezervasyon("Mahmut", "05000000002", "1", "102", "11.12.2026", "Beklemede"));

        System.out.println("siradaki kişi : " + rezervasyonKuyrugu.siradakiKisi());
        System.out.println("Kaldirilan kisi : " + rezervasyonKuyrugu.kaldir());
        System.out.println("yeni siradaki kisi :" + rezervasyonKuyrugu.siradakiKisi());



        // - SAMET DELİCE EKLEDİ.
        // - ÇİFT YÖNLÜ BAĞLI LİSTE NESNESİ OLUŞTURDUK.
        System.out.println("===== Otel Rezervasyon Sistemi =====");
        OtelBagliListe yeniListe = new OtelBagliListe();

        // - TEST İÇİN ÖRNEK OTEL NESNELERİ OLUŞTURDUK.
        Otel otel1 = new Otel(1, "Ankara Başkent Otel", "Ankara", 600.0);
        Otel otel2 = new Otel(2, "İzmir Ege Otel", "İzmir", 500.0);
        Otel otel3 = new Otel(3, "Büyük Osmaniye Oteli", "Osmaniye", 300.0);

        // - OTELLERİ BAĞLI LİSTEYE EKLEDİK.
        yeniListe.ekle(otel1);
        yeniListe.ekle(otel2);
        yeniListe.ekle(otel3);

        // - LİSTEDEKİ NODELAR EKRANA YAZDIRILDI.
        System.out.println("\n");
        yeniListe.listele();

        // - 2 ID'Lİ OTELİN BİLGİLERİ GÜNCELLENDİ.
        System.out.println("\n--- Güncelleme Testi ---");
        yeniListe.guncelle(2, "İzmir Kordon Palas", "İzmir");
        yeniListe.listele();

        // - 1 ID'Lİ OTEL LİSTEDEN SİLİNDİ.
        System.out.println("\n--- Silme Testi ---");
        yeniListe.sil(1);
        yeniListe.listele();
        System.out.println("\n");



        // - ESRA KESİP EKLEDİ.
        FiyatBST bst = new FiyatBST();

        // 1. olarak string parcalama methodumuzu test edecegiz
       //Esra Kesip tarafindan guncellendi 06-12-26
        //Otel sinifindaki ortak parsing metodu kulanıldi
        Otel o1=Otel.metinOtelOlustur("101;Mövenpick Malatya;Malatya;5000");
        Otel o2=Otel.metinOtelOlustur("103;Pine Beach Belek;Antalya;7500");
        Otel o3=Otel.metinOtelOlustur("104;Hotel El Ruha;Şanlıurfa;1500");

        // 2. Agaca ekliyoruz
        bst.ekle(o1);
        bst.ekle(o2);
        bst.ekle(o3);

        // 3. Fiyatına gore siraliyoruz
       //Esra Kesipp tarafından guncellendi 06-12-26
        // BST artik yazdirmak yerine liste donduruyor
        for (Otel otel: bst.fiyataGoreSirala()){
            System.out.println(otel);
        }


        // - YAĞMUR YEŞİLKAYA EKLEDİ.
        IslemYigini yigin = new IslemYigini();
        System.out.println("Yiğin Testi Çalişiyor");
        System.out.println("\n");
    }
}
