package backend.veriyapilari;

import backend.model.Otel;
import java.util.Locale;

public class OtelBagliListe {

    private static final Locale TR = Locale.forLanguageTag("tr");

    private OtelNode head;
    private OtelNode tail;
    private int elemanSayisi;

    public OtelBagliListe() {
        this.head = null;
        this.tail = null;
        this.elemanSayisi = 0;
    }

    public boolean ekle(Otel yeniOtel) {
        if (yeniOtel == null || bul(yeniOtel.getId()) != null) {
            return false;
        }

        OtelNode yeniVagon = new OtelNode(yeniOtel);

        if (head == null) {
            head = yeniVagon;
            tail = yeniVagon;
        } else {
            tail.next = yeniVagon;
            yeniVagon.prev = tail;
            tail = yeniVagon;
        }

        elemanSayisi++;
        return true;
    }

    public Otel bul(int id) {
        OtelNode temp = head;
        while (temp != null) {
            if (temp.veri.getId() == id) {
                return temp.veri;
            }
            temp = temp.next;
        }
        return null;
    }

    public Otel sil(int silinecekId) {
        OtelNode temp = head;

        while (temp != null && temp.veri.getId() != silinecekId) {
            temp = temp.next;
        }

        if (temp == null) {
            return null;
        }

        Otel silinen = temp.veri;

        if (temp == head && temp == tail) {
            head = null;
            tail = null;
        } else if (temp == head) {
            head = head.next;
            head.prev = null;
        } else if (temp == tail) {
            tail = tail.prev;
            tail.next = null;
        } else {
            temp.prev.next = temp.next;
            temp.next.prev = temp.prev;
        }

        elemanSayisi--;
        return silinen;
    }

    public boolean guncelle(int guncellenecekId, String yeniAd, String yeniSehir) {
        Otel otel = bul(guncellenecekId);
        if (otel == null) {
            return false;
        }

        otel.setAd(yeniAd);
        otel.setSehir(yeniSehir);
        return true;
    }

    public Otel[] tumOtelleriGetir() {
        Otel[] sonuc = new Otel[elemanSayisi];
        OtelNode temp = head;
        int i = 0;

        while (temp != null) {
            sonuc[i++] = temp.veri;
            temp = temp.next;
        }
        return sonuc;
    }

    public Otel[] ismeVeyaSehireGoreAra(String anahtar) {
        if (anahtar == null || anahtar.trim().isEmpty()) {
            return tumOtelleriGetir();
        }

        String aranan = anahtar.trim().toLowerCase(TR);
        int sayac = 0;
        OtelNode temp = head;

        while (temp != null) {
            String ad = temp.veri.getAd().toLowerCase(TR);
            String sehir = temp.veri.getSehir().toLowerCase(TR);
            if (ad.contains(aranan) || sehir.contains(aranan)) {
                sayac++;
            }
            temp = temp.next;
        }

        Otel[] sonuc = new Otel[sayac];
        temp = head;
        int i = 0;

        while (temp != null) {
            String ad = temp.veri.getAd().toLowerCase(TR);
            String sehir = temp.veri.getSehir().toLowerCase(TR);
            if (ad.contains(aranan) || sehir.contains(aranan)) {
                sonuc[i++] = temp.veri;
            }
            temp = temp.next;
        }
        return sonuc;
    }

    public void listele() {
        if (head == null) {
            System.out.println("Otel listesi şu an boş.");
            return;
        }

        OtelNode temp = head;
        System.out.println("----- KAYITLI OTELLER -----");
        while (temp != null) {
            System.out.println(temp.veri);
            temp = temp.next;
        }
        System.out.println("Toplam otel sayısı: " + elemanSayisi);
    }

    public void sehireGoreListele(String sehir) {
        if (head == null || sehir == null || sehir.trim().isEmpty()) {
            System.out.println("Otel listesi boş veya geçersiz şehir.");
            return;
        }

        OtelNode temp = head;
        boolean bulundu = false;
        System.out.println("----- " + sehir.trim().toUpperCase(TR) + " ŞEHRİNDEKİ OTELLER -----");

        while (temp != null) {
            if (temp.veri.getSehir().equalsIgnoreCase(sehir.trim())) {
                System.out.println(temp.veri);
                bulundu = true;
            }
            temp = temp.next;
        }

        if (!bulundu) {
            System.out.println(sehir + " şehrinde kayıtlı otel bulunamadı.");
        }
    }

    public OtelNode getHead() {
        return head;
    }

    public int getElemanSayisi() {
        return elemanSayisi;
    }

    public boolean bosMu() {
        return head == null;
    }

    public void temizle() {
        head = null;
        tail = null;
        elemanSayisi = 0;
    }
}