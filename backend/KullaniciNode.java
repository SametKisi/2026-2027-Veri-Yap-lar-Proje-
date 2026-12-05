package backend;

public class KullaniciNode {
    Kullanici veri;
    KullaniciNode next;

    public KullaniciNode(Kullanici veri) {
        this.veri = veri;
        this.next = null;
    }
}
