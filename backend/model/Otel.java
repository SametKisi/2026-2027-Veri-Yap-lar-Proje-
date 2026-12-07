package backend.model;

// - TEMEL KAYITTAN MİRAS ALINDI.
public class Otel extends TemelKayit {

    private String ad;
    private String sehir;
    private double fiyat;
    private int bosOdaSayisi;

    public Otel(int id, String ad, String sehir, double fiyat, int bosOdaSayisi) {
        super(id);
        this.ad = ad;
        this.sehir = sehir;
        this.fiyat = fiyat;
        this.bosOdaSayisi = Math.max(0, bosOdaSayisi);
    }

    // Eski çağrılarla uyumluluk için varsayılan 5 boş odalı constructor.
    public Otel(int id, String ad, String sehir, double fiyat) {
        this(id, ad, sehir, fiyat, 5);
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSehir() {
        return sehir;
    }

    public void setSehir(String sehir) {
        this.sehir = sehir;
    }

    public double getFiyat() {
        return fiyat;
    }

    public void setFiyat(double fiyat) {
        this.fiyat = fiyat;
    }

    public int getBosOdaSayisi() {
        return bosOdaSayisi;
    }

    public void setBosOdaSayisi(int bosOdaSayisi) {
        this.bosOdaSayisi = Math.max(0, bosOdaSayisi);
    }

    public boolean bosOdaVarMi() {
        return bosOdaSayisi > 0;
    }

    public boolean odaAzalt() {
        if (bosOdaSayisi <= 0) {
            return false;
        }
        bosOdaSayisi--;
        return true;
    }

    public void odaArtir() {
        bosOdaSayisi++;
    }

    // Güncelleme işlemini geri alabilmek (Undo) için eski halin kopyasını üretir.
    public Otel kopyala() {
        return new Otel(getId(), ad, sehir, fiyat, bosOdaSayisi);
    }

    // Dosyadaki metin satırından Otel nesnesi oluşturur (eski 4'lü ve yeni 5'li formatı destekler).
    public static Otel metinOtelOlustur(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Gecersiz otel kaydi");
        }

        String[] parcalar = satir.split(";", -1);

        if (parcalar.length != 4 && parcalar.length != 5) {
            throw new IllegalArgumentException("Gecersiz otel kaydi");
        }

        int id = Integer.parseInt(parcalar[0].trim());
        String ad = parcalar[1].trim();
        String sehir = parcalar[2].trim();
        double fiyat = Double.parseDouble(parcalar[3].trim());
        int bosOda = (parcalar.length == 5) ? Integer.parseInt(parcalar[4].trim()) : 5;

        if (id <= 0 || ad.isEmpty() || sehir.isEmpty()
                || !Double.isFinite(fiyat) || fiyat <= 0 || bosOda < 0) {
            throw new IllegalArgumentException("Gecersiz otel bilgileri");
        }

        return new Otel(id, ad, sehir, fiyat, bosOda);
    }

    @Override
    public String dosyaSatiriCevir() {
        return getId() + ";" + ad + ";" + sehir + ";" + fiyat + ";" + bosOdaSayisi;
    }

    @Override
    public String toString() {
        return "ID: " + getId() + " | Otel: " + ad + " | Şehir: " + sehir
                + " | Fiyat: " + fiyat + " TL | Boş Oda: " + bosOdaSayisi;
    }
}