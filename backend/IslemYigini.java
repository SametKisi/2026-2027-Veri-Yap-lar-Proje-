package backend;

class StackNode {
    Islem islemData;
    StackNode next;

    public StackNode(Islem islemData) {
        this.islemData = islemData;
        this.next = null;

    }
}

public class IslemYigini {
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

    public int getElemanSayisi() {
        return elemanSayisi;
    }
}
