package backend;

public class Rezervasyon {
    private String musteriAdi,telefon,kisiSayisi,oda,girisTarihi,durum;

    public Rezervasyon(String musteriAdi,String telefon,String kisiSayisi,String oda,String girisTarihi,String durum ){
        this.musteriAdi = musteriAdi;
        this.telefon = telefon;
        this.kisiSayisi = kisiSayisi;
        this.girisTarihi = girisTarihi;
        this.durum = durum;
    }

    public String getMusteriAdi() { return musteriAdi; }
    public String getTelefon() { return telefon; }
    public String getKisiSayisi() { return kisiSayisi; }
    public String getGirisTarihi() { return girisTarihi; }
    public String getDurum() { return durum; }

    @Override
    public String toString() {
        return musteriAdi + " - "  + " - " + girisTarihi + " - " + durum;
    }

}
