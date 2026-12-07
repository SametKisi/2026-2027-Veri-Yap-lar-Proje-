package backend.model;

public class Islem {

    public enum Tur {
        OTEL_EKLE,
        OTEL_SIL,
        OTEL_GUNCELLE,
        REZERVASYON_TALEP_EKLE
    }

    private final Tur tur;
    private final Object veri;

    public Islem(Tur tur, Object veri) {
        this.tur = tur;
        this.veri = veri;
    }

    public Tur getTur() {
        return tur;
    }

    public Object getVeri() {
        return veri;
    }

    @Override
    public String toString() {
        return tur + " -> " + veri;
    }
}