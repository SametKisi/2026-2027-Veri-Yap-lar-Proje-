package backend.veriyapilari;

import backend.model.Rezervasyon;

public class RezervasyonKuyrugu {

    private RezervasyonNode head;
    private RezervasyonNode tail;
    private int elemanSayisi;

    public RezervasyonKuyrugu() {
        this.head = null;
        this.tail = null;
        this.elemanSayisi = 0;
    }

    public void ekle(Rezervasyon rezervasyon) {
        if (rezervasyon == null) {
            return;
        }

        RezervasyonNode yeni = new RezervasyonNode(rezervasyon);
        if (bosMu()) {
            head = yeni;
            tail = yeni;
        } else {
            tail.next = yeni;
            tail = yeni;
        }
        elemanSayisi++;
    }

    public boolean bosMu() {
        return head == null;
    }

    public Rezervasyon kaldir() {
        if (bosMu()) {
            return null;
        }

        Rezervasyon veri = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        elemanSayisi--;
        return veri;
    }

    // Belirli bir otelde oda boşaldığında o otel için sırada bekleyen ilk kişiyi FIFO sırasıyla çıkarır.
    public Rezervasyon otelIcinSiradakiniKaldir(int otelId) {
        RezervasyonNode prev = null;
        RezervasyonNode curr = head;

        while (curr != null) {
            if (curr.data.getOtelId() == otelId) {
                if (prev == null) {
                    head = curr.next;
                } else {
                    prev.next = curr.next;
                }
                if (curr == tail) {
                    tail = prev;
                }
                elemanSayisi--;
                return curr.data;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    // Geri Al (Undo) veya iptal durumunda ilgili rezervasyonu kuyruktan çıkarır.
    public Rezervasyon idIleKaldir(int rezervasyonId) {
        RezervasyonNode prev = null;
        RezervasyonNode curr = head;

        while (curr != null) {
            if (curr.data.getId() == rezervasyonId) {
                if (prev == null) {
                    head = curr.next;
                } else {
                    prev.next = curr.next;
                }
                if (curr == tail) {
                    tail = prev;
                }
                elemanSayisi--;
                return curr.data;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    public Rezervasyon siradakiKisi() {
        if (bosMu()) {
            return null;
        }
        return head.data;
    }

    public Rezervasyon[] tumKuyruguGetir() {
        Rezervasyon[] sonuc = new Rezervasyon[elemanSayisi];
        RezervasyonNode temp = head;
        int i = 0;

        while (temp != null) {
            sonuc[i++] = temp.data;
            temp = temp.next;
        }
        return sonuc;
    }

    public RezervasyonNode getHead() {
        return head;
    }

    public int getElemanSayisi() {
        return elemanSayisi;
    }

    public void temizle() {
        head = null;
        tail = null;
        elemanSayisi = 0;
    }
}