package backend.veriyapilari;

import backend.model.Kullanici;

public class KullaniciNode {

    public Kullanici veri;
    public KullaniciNode next;

    public KullaniciNode(Kullanici veri) {
        this.veri = veri;
        this.next = null;
    }
}