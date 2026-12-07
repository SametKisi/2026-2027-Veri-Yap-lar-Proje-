package backend.model;

// - ATA SINIF.
public abstract class TemelKayit {

    private int id;

    public TemelKayit(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    // - ALT SINIFLARDA DOSYA FORMATINA GÖRE DOLDURULUR.
    public abstract String dosyaSatiriCevir();
}