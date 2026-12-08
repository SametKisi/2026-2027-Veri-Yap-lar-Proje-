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
        if (!yeni.getEposta().isEmpty() && epostaIleBul(yeni.getEposta()) != null) {
            return false;
        }
        if (!yeni.getTelefon().isEmpty() && telefonIleBul(yeni.getTelefon()) != null) {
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
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            return null;
        }

        String aranan = kullaniciAdi.trim();
        KullaniciNode temp = head;
        while (temp != null) {
            if (temp.veri.getKullaniciAdi().equalsIgnoreCase(aranan)) {
                return temp.veri;
            }
            temp = temp.next;
        }
        return null;
    }

    public Kullanici epostaIleBul(String eposta) {
        if (eposta == null || eposta.trim().isEmpty()) {
            return null;
        }

        String aranan = eposta.trim();
        KullaniciNode temp = head;
        while (temp != null) {
            if (!temp.veri.getEposta().isEmpty()
                    && temp.veri.getEposta().equalsIgnoreCase(aranan)) {
                return temp.veri;
            }
            temp = temp.next;
        }
        return null;
    }

    public Kullanici telefonIleBul(String telefon) {
        if (telefon == null || telefon.trim().isEmpty()) {
            return null;
        }

        String aranan = telefon.trim();
        KullaniciNode temp = head;
        while (temp != null) {
            if (!temp.veri.getTelefon().isEmpty()
                    && temp.veri.getTelefon().equals(aranan)) {
                return temp.veri;
            }
            temp = temp.next;
        }
        return null;
    }

    // Giriş ekranında kullanıcı adı veya e-posta ile oturum açabilmek için.
    public Kullanici girisKimligiIleBul(String kimlik) {
        Kullanici bulunan = bul(kimlik);
        if (bulunan != null) {
            return bulunan;
        }
        return epostaIleBul(kimlik);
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