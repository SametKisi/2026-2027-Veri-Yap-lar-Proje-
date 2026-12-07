package backend.veriyapilari;

import backend.model.Islem;

public class IslemYigini {

    private static class StackNode {
        Islem islemData;
        StackNode next;

        StackNode(Islem islemData) {
            this.islemData = islemData;
            this.next = null;
        }
    }

    private StackNode top;
    private int elemanSayisi;

    public IslemYigini() {
        this.top = null;
        this.elemanSayisi = 0;
    }

    public void islemKaydet(Islem islem) {
        if (islem == null) {
            return;
        }
        StackNode yeniDugum = new StackNode(islem);
        yeniDugum.next = top;
        top = yeniDugum;
        elemanSayisi++;
    }

    public Islem geriAl() {
        if (top == null) {
            return null;
        }
        Islem cikarilan = top.islemData;
        top = top.next;
        elemanSayisi--;
        return cikarilan;
    }

    public boolean bosMu() {
        return top == null;
    }

    public Islem sonIslemiGor() {
        if (top == null) {
            return null;
        }
        return top.islemData;
    }

    public Islem[] tumIslemleriGetir() {
        Islem[] sonuc = new Islem[elemanSayisi];
        StackNode temp = top;
        int i = 0;

        while (temp != null) {
            sonuc[i++] = temp.islemData;
            temp = temp.next;
        }
        return sonuc;
    }

    public int getElemanSayisi() {
        return elemanSayisi;
    }

    public void temizle() {
        top = null;
        elemanSayisi = 0;
    }
}