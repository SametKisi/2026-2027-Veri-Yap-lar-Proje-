package backend;

public class OtelSistemi {

    private OtelBagliListe liste;
    private DosyaYoneticisi dosyaYoneticisi;
    private int sonId;
    private IslemYigini islemYigini;

    public OtelSistemi() {
        liste = new OtelBagliListe();
        dosyaYoneticisi = new DosyaYoneticisi();
        dosyaYoneticisi.otelleriOku(liste);
        sonIdHesapla();
        this.islemYigini = new IslemYigini();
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
        islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_EKLE, yeniOtel));
        dosyaYoneticisi.otelleriKaydet(liste);
        return yeniOtel;
    }

    public Otel otelSil(int id) {
        Otel silinen = liste.sil(id);

        if (silinen != null) {
            islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_SIL, silinen));
            dosyaYoneticisi.otelleriKaydet(liste);
        }
        return silinen;
    }

    public void otelleriListele() {
        liste.listele();
    }

    // Yağmur ekledi
    public boolean sonIslemiGeriAl() {
        Islem sonIslem = islemYigini.geriAl();
        if (sonIslem == null) {
            return false;
        }

        switch (sonIslem.getTur()) {
            case OTEL_EKLE:
                if (sonIslem.getVeri() instanceof Otel) {
                    Otel eklenenOtel = (Otel) sonIslem.getVeri();
                    Otel silinen = liste.sil(eklenenOtel.getId());
                    if (silinen != null) {
                        dosyaYoneticisi.otelleriKaydet(liste);
                        return true;
                    }
                }
                return false;

            case OTEL_SIL:
                if (sonIslem.getVeri() instanceof Otel) {
                    Otel silinenOtel = (Otel) sonIslem.getVeri();
                    liste.ekle(silinenOtel);
                    dosyaYoneticisi.otelleriKaydet(liste);
                    return true;
                }
                return false;

            case REZERVASYON_TALEP_EKLE:

                return false;

            default:
                return false;
        }
    }

    public Islem sonIslemiGor() {
        return islemYigini.sonIslemiGor();
    }

    public boolean geriAlinabilirMi() {
        return !islemYigini.bosMu();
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