package backend;

public class OtelSistemi {

    private OtelBagliListe liste;
    private DosyaYoneticisi dosyaYoneticisi;
    private int sonId;

    public OtelSistemi() {
        liste = new OtelBagliListe();
        dosyaYoneticisi = new DosyaYoneticisi();
        dosyaYoneticisi.otelleriOku(liste);
        sonIdHesapla();
    }

    private void sonIdHesapla() {
        OtelNode temp = liste.getHead();
        while (temp != null) {
            if (temp.veri.getId() > sonId) {
                sonId = temp.veri.getId();
            }
            temp = temp.next;
        }
    }

    public Otel otelEkle(String ad, String sehir, double fiyat) {
        if (ad == null || sehir == null || ad.trim().isEmpty() || sehir.trim().isEmpty()) {
            return null;
        }
        if (ad.contains(";") || sehir.contains(";") || fiyat <= 0) {
            return null;
        }

        sonId++;
        Otel yeniOtel = new Otel(sonId, ad.trim(), sehir.trim(), fiyat);
        liste.ekle(yeniOtel);
        dosyaYoneticisi.otelleriKaydet(liste);
        return yeniOtel;
    }

    public Otel otelSil(int id) {
        Otel silinen = liste.sil(id);
        if (silinen != null) {
            dosyaYoneticisi.otelleriKaydet(liste);
        }
        return silinen;
    }

    public void otelleriListele() {
        liste.listele();
    }

    public Otel[] otelleriGetir() {
        // - OTELLERİ SAYMA
        int sayac = 0;
        OtelNode temp = liste.getHead();
        while (temp != null) {
            sayac++;
            temp = temp.next;
        }

        // - DİZİ BOYUTU.
        Otel[] sonuc = new Otel[sayac];

        // - OTELLERİ DİZİYE EKLE.
        temp = liste.getHead();
        int i = 0;
        while (temp != null) {
            sonuc[i] = temp.veri;
            i++;
            temp = temp.next;
        }

        return sonuc;
    }
}