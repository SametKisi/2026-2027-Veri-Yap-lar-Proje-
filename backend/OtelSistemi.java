package backend;

public class OtelSistemi {

    private OtelBagliListe liste;
    private DosyaYoneticisi dosyaYoneticisi;
    private int sonId;
    private IslemYigini islemYigini;
    //Esra Kesip tarafindan eklendi 06-12
    //otellerin fiyat tabanli yönetimi icin BST
    private FiyatBST bst;

    public OtelSistemi() {
        liste = new OtelBagliListe();
        dosyaYoneticisi = new DosyaYoneticisi();
        dosyaYoneticisi.otelleriOku(liste);
        //Esra Kesip tarafindan eklendi 06-12
        //Dosyadan okunan oteller BST'ye de aktarilir
        bst =new FiyatBST();

        OtelNode temp= liste.getHead();
        while (temp!= null){
            bst.ekle(temp.veri);
            temp=temp.next;
        }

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
        //Esra Kesip tarfindan eklendi 06-12
        //Sonsuz ve NaN fiyat degerleri de engllenir
        if (ad.contains(";") || sehir.contains(";") || !Double.isFinite(fiyat) || fiyat<=0){
            return null;
        }

        sonId++;
        Otel yeniOtel = new Otel(sonId, ad.trim(), sehir.trim(), fiyat);
        liste.ekle(yeniOtel);
        bst.ekle(yeniOtel);// Esra Kesip taradından eklendi / Yeni otel BST'ye de eklenir
        islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_EKLE, yeniOtel));
        dosyaYoneticisi.otelleriKaydet(liste);
        return yeniOtel;
    }

    public Otel otelSil(int id) {
        Otel silinen = liste.sil(id);

        if (silinen != null) {
            bst.sil(silinen); //Esra Kesip tarafindan eklendi 06-12 / Bagli listeden silinen otel BST' den de silinir

            islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_SIL, silinen));
            dosyaYoneticisi.otelleriKaydet(liste);
        }
        return silinen;
    }

    //Esra ekledi 06-12
    //Otel bilgileirni gunceller ve BST duzenini korur
    public boolean otelGuncelle(int id, String yeniAd, String yeniSehir,double yeniFiyat){
        // yeni bilgileirn gecerliligi kontrol edilir
        if (yeniAd ==null || yeniSehir== null || yeniAd.trim().isEmpty() || yeniSehir.trim().isEmpty()){
            return false;
        }

        //Gecersiz fiyat ve dosya ayraclari engellenir
        if (yeniAd.contains(";") || yeniSehir.contains(";") || !Double.isFinite(yeniFiyat) || yeniFiyat<=0){
            return false;
        }

        //Otel bagli listede ID numarasiyla aranir
        OtelNode temp= liste.getHead();

        while (temp!=null){
            if (temp.veri.getId()== id){
                Otel otel =temp.veri;

                //Fiyatin degisip degismedigi kontrol edilir
                boolean fiyatDegisti= Double.compare(otel.getFiyat(),yeniFiyat)!=0;

                //Otel eski fiyatiyla BST den silinir
                if (fiyatDegisti){
                    bst.sil(otel);
                }

                //Otel bilgileri guncellenir
                otel.setAd(yeniAd.trim());
                otel.setSehir(yeniSehir.trim());
                otel.setFiyat(yeniFiyat);

                //Yeni fiyatiyla BST ye tekrar eklenir
                if (fiyatDegisti){
                    bst.ekle(otel);
                }

                //Guncel bilgiler dosyaya kaydedilir
                dosyaYoneticisi.otelleriKaydet(liste);

                return true;
            }
            temp=temp.next;
        }
        //Belirtilen ID ye sahip otel bulunamadi
        return false;
    }


    //Esra ekledi 06-12 /Belirtilen fiyat araligindaki otelleri dondurur
    public Otel[] fiyataGoreAra(double min, double max){
        return bst.fiyataGoreAra(min,max).toArray(new Otel[0]);
    }

    //Otelleri artan fiyat sirasina gore dondurur
    public Otel[] fiyataGoreSirala(){
        return bst.fiyataGoreSirala().toArray(new Otel[0]);
    }

    //En dusuk fiyatli oteli dondurur
    public Otel enUcuz(){
        return bst.enUcuz();
    }

    //En yuksek fiyatli oteli dondurur
    public Otel enPahali(){
        return bst.enPahali();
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
                        bst.sil(silinen);//Esra ekledi 06-12 /Ekleme geri alindiginda otel BST den de silinir
                        dosyaYoneticisi.otelleriKaydet(liste);
                        return true;
                    }
                }
                return false;

            case OTEL_SIL:
                if (sonIslem.getVeri() instanceof Otel) {
                    Otel silinenOtel = (Otel) sonIslem.getVeri();
                    liste.ekle(silinenOtel);
                    bst.ekle(silinenOtel);  //EEsra ekledşi 06-12/ Silme geri alindiginda otel BSTye de eklenir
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