package backend.model;

public class Rezervasyon extends TemelKayit {

    private int otelId;
    private String musteriAdi;
    private String telefon;
    private int kisiSayisi;
    private String oda;
    private String girisTarihi;
    private String durum;
    private String kullaniciAdi;

    // Mevcut testler ve eski çağrılarla uyumluluk için 8 parametreli kurucu.
    public Rezervasyon(int id, int otelId, String musteriAdi, String telefon,
            int kisiSayisi, String oda, String girisTarihi, String durum) {
        this(id, otelId, musteriAdi, telefon, kisiSayisi, oda, girisTarihi, durum, "");
    }

    // Rezervasyonu oluşturan kullanıcı hesabını da saklayan 9 parametreli kurucu.
    public Rezervasyon(int id, int otelId, String musteriAdi, String telefon,
            int kisiSayisi, String oda, String girisTarihi, String durum, String kullaniciAdi) {
        super(id);
        this.otelId = otelId;
        this.musteriAdi = musteriAdi;
        this.telefon = telefon;
        this.kisiSayisi = kisiSayisi;
        this.oda = oda;
        this.girisTarihi = girisTarihi;
        this.durum = durum;
        this.kullaniciAdi = (kullaniciAdi == null) ? "" : kullaniciAdi.trim();
    }

    public int getOtelId() {
        return otelId;
    }

    public String getMusteriAdi() {
        return musteriAdi;
    }

    public String getTelefon() {
        return telefon;
    }

    public int getKisiSayisi() {
        return kisiSayisi;
    }

    public String getOda() {
        return oda;
    }

    public String getGirisTarihi() {
        return girisTarihi;
    }

    public String getDurum() {
        return durum;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public static Rezervasyon metinRezervasyonOlustur(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Gecersiz rezervasyon kaydi");
        }

        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 8 && parcalar.length != 9) {
            throw new IllegalArgumentException("Gecersiz rezervasyon kaydi");
        }

        int id = Integer.parseInt(parcalar[0].trim());
        int otelId = Integer.parseInt(parcalar[1].trim());
        String musteriAdi = parcalar[2].trim();
        String telefon = parcalar[3].trim();
        int kisiSayisi = Integer.parseInt(parcalar[4].trim());
        String oda = parcalar[5].trim();
        String girisTarihi = parcalar[6].trim();
        String durum = parcalar[7].trim();
        String kullaniciAdi = (parcalar.length == 9) ? parcalar[8].trim() : "";

        if (id <= 0 || otelId <= 0 || musteriAdi.isEmpty() || kisiSayisi <= 0 || durum.isEmpty()) {
            throw new IllegalArgumentException("Gecersiz rezervasyon bilgileri");
        }

        return new Rezervasyon(id, otelId, musteriAdi, telefon, kisiSayisi, oda, girisTarihi, durum, kullaniciAdi);
    }

    @Override
    public String dosyaSatiriCevir() {
        return getId() + ";" + otelId + ";" + musteriAdi + ";" + telefon + ";"
                + kisiSayisi + ";" + oda + ";" + girisTarihi + ";" + durum + ";" + kullaniciAdi;
    }

    @Override
    public String toString() {
        return "#" + getId() + " | Otel ID: " + otelId + " | " + musteriAdi
                + " | Oda: " + oda + " | Giriş: " + girisTarihi + " | Durum: " + durum;
    }
}