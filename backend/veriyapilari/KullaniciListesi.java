package backend.veriyapilari;

import backend.model.Kullanici;

public class KullaniciListesi {

    private KullaniciNode head;
    private KullaniciNode tail;
    private int elemanSayisi;

    public KullaniciListesi() {
        this.head = null;
        this.tail = null;
        this.elemanSayisi = 0;
    }

    public boolean ekle(Kullanici yeni) {
        if (yeni == null || bul(yeni.getKullaniciAdi()) != null) {
            return false;
        }

        KullaniciNode yeniDugum = new KullaniciNode(yeni);
        if (head == null) {
            head = yeniDugum;
            tail = yeniDugum;
        } else {
            tail.next = yeniDugum;
            tail = yeniDugum;
        }
        elemanSayisi++;
        return true;
    }

    public Kullanici bul(String kullaniciAdi) {
        if (kullaniciAdi == null) {
            return null;
        }

        KullaniciNode temp = head;
        while (temp != null) {
            if (temp.veri.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi.trim())) {
                return temp.veri;
            }
            temp = temp.next;
        }
        return null;
    }

    public Kullanici[] tumKullanicilariGetir() {
        Kullanici[] sonuc = new Kullanici[elemanSayisi];
        KullaniciNode temp = head;
        int i = 0;

        while (temp != null) {
            sonuc[i++] = temp.veri;
            temp = temp.next;
        }
        return sonuc;
    }

    public KullaniciNode getHead() {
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