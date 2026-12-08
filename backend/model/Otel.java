package backend.model;

// - TEMEL KAYITTAN MİRAS ALINDI.
public class Otel extends TemelKayit {

    private String ad;
    private String sehir;
    private String ilce;
    private double fiyat;
    private int bosOdaSayisi;
    private int yildiz;
    private double puan;
    private int yorumSayisi;
    private String konaklamaTuru;
    private boolean ucretsizIptal;
    private String ozellikler;
    private String aciklama;
    private String gorsel;

    // 14 alanlı tam constructor.
    public Otel(int id, String ad, String sehir, String ilce, double fiyat, int bosOdaSayisi,
            int yildiz, double puan, int yorumSayisi, String konaklamaTuru,
            boolean ucretsizIptal, String ozellikler, String aciklama, String gorsel) {
        super(id);
        this.ad = temizMetin(ad, "");
        this.sehir = temizMetin(sehir, "");
        this.ilce = temizMetin(ilce, "Merkez");
        this.fiyat = fiyat;
        this.bosOdaSayisi = Math.max(0, bosOdaSayisi);
        this.yildiz = sinirlaYildiz(yildiz);
        this.puan = sinirlaPuan(puan);
        this.yorumSayisi = Math.max(0, yorumSayisi);
        this.konaklamaTuru = temizMetin(konaklamaTuru, "Otel");
        this.ucretsizIptal = ucretsizIptal;
        this.ozellikler = temizMetin(ozellikler, "");
        this.aciklama = temizMetin(aciklama, "");
        this.gorsel = temizMetin(gorsel, "");
    }

    // Eski 5 parametreli çağrılarla uyumluluk için varsayılan değerlerle oluşturur.
    public Otel(int id, String ad, String sehir, double fiyat, int bosOdaSayisi) {
        this(id, ad, sehir, "Merkez", fiyat, bosOdaSayisi, 3, 8.0, 0, "Otel", true, "", "", "");
    }

    // Eski 4 parametreli çağrılarla uyumluluk için varsayılan 5 boş odalı constructor.
    public Otel(int id, String ad, String sehir, double fiyat) {
        this(id, ad, sehir, fiyat, 5);
    }

    private static String temizMetin(String metin, String varsayilan) {
        if (metin == null) {
            return varsayilan;
        }
        String temiz = metin.replace("\r", " ").replace("\n", " ").trim();
        return temiz.isEmpty() ? varsayilan : temiz;
    }

    private static int sinirlaYildiz(int yildiz) {
        if (yildiz < 1) {
            return 1;
        }
        if (yildiz > 5) {
            return 5;
        }
        return yildiz;
    }

    private static double sinirlaPuan(double puan) {
        if (!Double.isFinite(puan) || puan < 0.0) {
            return 0.0;
        }
        if (puan > 10.0) {
            return 10.0;
        }
        return puan;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = temizMetin(ad, this.ad);
    }

    public String getSehir() {
        return sehir;
    }

    public void setSehir(String sehir) {
        this.sehir = temizMetin(sehir, this.sehir);
    }

    public String getIlce() {
        return ilce;
    }

    public void setIlce(String ilce) {
        this.ilce = temizMetin(ilce, "Merkez");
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

    public int getYildiz() {
        return yildiz;
    }

    public void setYildiz(int yildiz) {
        this.yildiz = sinirlaYildiz(yildiz);
    }

    public double getPuan() {
        return puan;
    }

    public void setPuan(double puan) {
        this.puan = sinirlaPuan(puan);
    }

    public int getYorumSayisi() {
        return yorumSayisi;
    }

    public void setYorumSayisi(int yorumSayisi) {
        this.yorumSayisi = Math.max(0, yorumSayisi);
    }

    public String getKonaklamaTuru() {
        return konaklamaTuru;
    }

    public void setKonaklamaTuru(String konaklamaTuru) {
        this.konaklamaTuru = temizMetin(konaklamaTuru, "Otel");
    }

    public boolean isUcretsizIptal() {
        return ucretsizIptal;
    }

    public void setUcretsizIptal(boolean ucretsizIptal) {
        this.ucretsizIptal = ucretsizIptal;
    }

    public String getOzellikler() {
        return ozellikler;
    }

    public void setOzellikler(String ozellikler) {
        this.ozellikler = temizMetin(ozellikler, "");
    }

    // Frontend kartlarında özellik etiketlerini tek tek basmak için yardımcı metot.
    public String[] getOzellikDizisi() {
        if (ozellikler == null || ozellikler.isEmpty()) {
            return new String[0];
        }
        String[] ham = ozellikler.split(",");
        int dolu = 0;
        for (String o : ham) {
            if (!o.trim().isEmpty()) {
                dolu++;
            }
        }
        String[] sonuc = new String[dolu];
        int i = 0;
        for (String o : ham) {
            if (!o.trim().isEmpty()) {
                sonuc[i++] = o.trim();
            }
        }
        return sonuc;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = temizMetin(aciklama, "");
    }

    public String getGorsel() {
        return gorsel;
    }

    public void setGorsel(String gorsel) {
        this.gorsel = temizMetin(gorsel, "");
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

    // Güncelleme işlemini geri alabilmek (Undo) için 14 alanın tamamını kopyalar.
    public Otel kopyala() {
        return new Otel(getId(), ad, sehir, ilce, fiyat, bosOdaSayisi,
                yildiz, puan, yorumSayisi, konaklamaTuru, ucretsizIptal,
                ozellikler, aciklama, gorsel);
    }

    private static boolean booleanCevir(String deger) {
        String temiz = deger.trim().toLowerCase();
        if ("true".equals(temiz) || "evet".equals(temiz) || "1".equals(temiz)) {
            return true;
        }
        if ("false".equals(temiz) || "hayir".equals(temiz) || "hayır".equals(temiz) || "0".equals(temiz)) {
            return false;
        }
        throw new IllegalArgumentException("Gecersiz ucretsizIptal degeri: " + deger);
    }

    // Dosyadaki metin satırından Otel nesnesi oluşturur (eski 4/5'li ve yeni 14'lü formatı destekler).
    public static Otel metinOtelOlustur(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Gecersiz otel kaydi");
        }

        String[] parcalar = satir.split(";", -1);

        // Eski 4 veya 5 sütunlu satırlar için geriye dönük uyumluluk
        if (parcalar.length == 4 || parcalar.length == 5) {
            int id = Integer.parseInt(parcalar[0].trim());
            String ad = parcalar[1].trim();
            String sehir = parcalar[2].trim();
            double fiyat = Double.parseDouble(parcalar[3].trim().replace(',', '.'));
            int bosOda = (parcalar.length == 5) ? Integer.parseInt(parcalar[4].trim()) : 5;

            if (id <= 0 || ad.isEmpty() || sehir.isEmpty()
                    || !Double.isFinite(fiyat) || fiyat <= 0 || bosOda < 0) {
                throw new IllegalArgumentException("Gecersiz otel bilgileri");
            }
            return new Otel(id, ad, sehir, fiyat, bosOda);
        }

        // Yeni 14 sütunlu format:
        // id;ad;sehir;ilce;fiyat;bosOdaSayisi;yildiz;puan;yorumSayisi;konaklamaTuru;ucretsizIptal;ozellikler;aciklama;gorsel
        if (parcalar.length != 14) {
            throw new IllegalArgumentException("Gecersiz otel kaydi (sutun sayisi hatali)");
        }

        int id = Integer.parseInt(parcalar[0].trim());
        String ad = parcalar[1].trim();
        String sehir = parcalar[2].trim();
        String ilce = parcalar[3].trim();
        double fiyat = Double.parseDouble(parcalar[4].trim().replace(',', '.'));
        int bosOda = Integer.parseInt(parcalar[5].trim());
        int yildiz = Integer.parseInt(parcalar[6].trim());
        double puan = Double.parseDouble(parcalar[7].trim().replace(',', '.'));
        int yorumSayisi = Integer.parseInt(parcalar[8].trim());
        String konaklamaTuru = parcalar[9].trim();
        boolean ucretsizIptal = booleanCevir(parcalar[10]);
        String ozellikler = parcalar[11].trim();
        String aciklama = parcalar[12].trim();
        String gorsel = parcalar[13].trim();

        if (id <= 0 || ad.isEmpty() || sehir.isEmpty()
                || !Double.isFinite(fiyat) || fiyat <= 0 || bosOda < 0
                || yildiz < 1 || yildiz > 5
                || !Double.isFinite(puan) || puan < 0.0 || puan > 10.0
                || yorumSayisi < 0) {
            throw new IllegalArgumentException("Gecersiz otel bilgileri");
        }

        return new Otel(id, ad, sehir, ilce, fiyat, bosOda, yildiz, puan,
                yorumSayisi, konaklamaTuru, ucretsizIptal, ozellikler, aciklama, gorsel);
    }

    @Override
    public String dosyaSatiriCevir() {
        return getId() + ";" + ad + ";" + sehir + ";" + ilce + ";"
                + fiyat + ";" + bosOdaSayisi + ";" + yildiz + ";" + puan + ";"
                + yorumSayisi + ";" + konaklamaTuru + ";" + ucretsizIptal + ";"
                + ozellikler + ";" + aciklama + ";" + gorsel;
    }

    @Override
    public String toString() {
        return "ID: " + getId() + " | " + ad + " (" + sehir + ", " + ilce + ")"
                + " | " + yildiz + "★ | Puan: " + puan + " (" + yorumSayisi + " yorum)"
                + " | Fiyat: " + fiyat + " TL | Boş Oda: " + bosOdaSayisi;
    }
}