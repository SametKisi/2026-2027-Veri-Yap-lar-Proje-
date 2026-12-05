package backend;

public class OtelBagliListe {

    // - LİSTENİN İLK VE SON DÜĞÜMÜNÜ VE ELEMAN SAYISINI TUTAN DEĞİŞKENLER.
    private OtelNode head;
    private OtelNode tail;
    private int elemanSayisi;

    public OtelBagliListe() {
        this.head = null;
        this.tail = null;
        this.elemanSayisi = 0;
    }



    public void ekle(Otel yeniOtel) {
        OtelNode yeniVagon = new OtelNode(yeniOtel);

        // - EĞER LİSTE BOŞSA EKLENEN DÜĞÜM HEM BAŞ HEM DE SON DÜĞÜM OLUR.
        if (head == null) {
            head = yeniVagon;
            tail = yeniVagon;
        }

        // - EĞER LİSTE DOLUYSA EKLENEN DÜĞÜMÜ EN SONA ÇİFT YÖNLÜ BAĞLA VE TAİLİ
        // GÜNCELLE.
        else {
            tail.next = yeniVagon;
            yeniVagon.prev = tail;
            tail = yeniVagon;
        }

        elemanSayisi++;
    }



    public void listele() {

        if (head == null) {
            System.out.println("Otel listesi şu an boş.");
            return;
        }

        // - LİSTEYİ GEZMEK İÇİN GEÇİCİ DÜĞÜMÜ İLK DÜĞÜME EŞİTLEDİK.
        OtelNode temp = head;
        System.out.println("----- KAYITLI OTELLER -----");

        // - SON DÜĞÜMÜ GEÇENE KADAR TÜM DÜĞÜMLERİ DOLAŞ.
        while (temp != null) {
            System.out.println("ID: " + temp.veri.getId() + " | Otel Adı: " + temp.veri.getAd() + " | Şehir: "
                    + temp.veri.getSehir() + " | Fiyat: " + temp.veri.getFiyat());

            // - BİR SONRAKİ DÜĞÜME İLERLE.
            temp = temp.next;
        }

        System.out.println("Toplam otel sayısı: " + elemanSayisi);
    }



    public Otel sil(int silinecekId) {

        OtelNode temp = head;

        while (temp != null && temp.veri.getId() != silinecekId) {
            temp = temp.next;
        }

        if (temp == null) {
            System.out.println("Silenecek ID bulunamadi!");
            return null;
        }

        Otel silinen = temp.veri;

        // - LİSTEDE 1 ELEMAN VARSA.
        if (temp == head && temp == tail) {
            head = null;
            tail = null;
        }

        // - SİLİNECEK ELEMAN HEAD'DE İSE.
        else if (temp == head) {
            head = head.next;
            head.prev = null;
        }

        // - SİLİNECEK ELEMAN TAİL'DA İSE.
        else if (temp == tail) {
            tail = tail.prev;
            tail.next = null;
        }

        // - SİLİNECEK ELEMAN ARADAKİ BİR DÜĞÜMSE.
        else {
            temp.prev.next = temp.next;
            temp.next.prev = temp.prev;
        }

        elemanSayisi--;

        System.out.println(silinecekId + " ID'li otel silindi.");
        return silinen;
    }



    public void guncelle(int guncellenecekId, String yeniAd, String yeniSehir) {

        OtelNode temp = head;

        while (temp != null && temp.veri.getId() != guncellenecekId) {
            temp = temp.next;
        }

        if (temp == null) {
            System.out.println("Güncellenecek ID bulunamadi!");
            return;
        }

        // - GÜNCELLEME YAPILACAK OTELİN VERİLERİNİ SET METOTLARIYLA GÜNCELLEME.
        temp.veri.setAd(yeniAd);
        temp.veri.setSehir(yeniSehir);
        System.out.println(guncellenecekId + " ID'li otel bilgileri güncellendi.");
    }


    
    public void sehireGoreListele(String sehir) {

        if (head == null) {
            System.out.println("Otel listesi şu an boş.");
            return;
        }

        // - LİSTEYİ BAŞTAN SONA GEZMEK İÇİN GEÇİCİ İŞARETÇİ VE EŞLEŞME KONTROLÜ.
        OtelNode temp = head;
        boolean bulundu = false;

        System.out.println("----- " + sehir.toUpperCase() + " ŞEHRİNDEKİ OTELLER -----");

        while (temp != null) {
            // - BÜYÜK/KÜÇÜK HARF DUYARLILIĞI OLMADAN ŞEHİR KARŞILAŞTIRMASI.
            if (temp.veri.getSehir().equalsIgnoreCase(sehir)) {
                System.out.println(temp.veri);
                bulundu = true;
            }
            temp = temp.next;
        }

        if (!bulundu) {
            System.out.println(sehir + " şehrinde kayıtlı otel bulunamadı.");
        }
    }


    
    // - DOSYA YÖNETİCİSİ İÇİN.
    public OtelNode getHead() {
        return head;
    }

}
