package backend.veriyapilari;

import backend.model.Otel;

// - ÇİFT YÖNLÜ BAĞLI LİSTEDEKİ ELEMANLARI TEMSİL EDEN SINIF.
public class OtelNode {

    public Otel veri;
    public OtelNode next;
    public OtelNode prev;

    public OtelNode(Otel yeniOtel) {
        this.veri = yeniOtel;
        this.next = null;
        this.prev = null;
    }
}