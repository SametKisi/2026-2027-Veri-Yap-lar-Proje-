package backend;

public class KullaniciListesi {
    private KullaniciNode head;
    private KullaniciNode tail;

    public KullaniciListesi() {
        head = null;
        tail = null;
    }

    public void ekle(Kullanici yeni) {
        KullaniciNode yeniDugum = new KullaniciNode(yeni);

        if (head == null) {
            head = yeniDugum;
            tail = yeniDugum;
        } else {
            tail.next = yeniDugum;
            tail = yeniDugum;
        }
    }

    public Kullanici bul(String kullaniciAdi) {
        KullaniciNode temp = head;
        while (temp != null) {
            if (temp.veri.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi)) {
                return temp.veri;
            }
            temp = temp.next;
        }
        return null;
    }

    // dosyaya kaydederken listeyi gezmek için
    public KullaniciNode getHead() {
        return head;
    }
}
