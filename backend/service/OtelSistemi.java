package backend.service;

import backend.file.DosyaYoneticisi;
import backend.model.Islem;
import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.veriyapilari.FiyatBST;
import backend.veriyapilari.IslemYigini;
import backend.veriyapilari.OtelBagliListe;
import backend.veriyapilari.OtelNode;
import backend.veriyapilari.RezervasyonKuyrugu;
import backend.veriyapilari.TreeNode;

public class OtelSistemi {

    private OtelBagliListe liste;
    private FiyatBST bst;
    private IslemYigini islemYigini;
    private RezervasyonKuyrugu beklemeKuyrugu;
    private RezervasyonKuyrugu onayliRezervasyonlar;
    private DosyaYoneticisi dosyaYoneticisi;
    private int sonOtelId;
    private int sonRezervasyonId;

    public OtelSistemi() {
        this.liste = new OtelBagliListe();
        this.bst = new FiyatBST();
        this.islemYigini = new IslemYigini();
        this.beklemeKuyrugu = new RezervasyonKuyrugu();
        this.onayliRezervasyonlar = new RezervasyonKuyrugu();
        this.dosyaYoneticisi = new DosyaYoneticisi();

        otelleriYukle();
        rezervasyonlariYukle();
    }

    private void otelleriYukle() {
        dosyaYoneticisi.otelleriOku(liste);

        OtelNode temp = liste.getHead();
        while (temp != null) {
            bst.ekle(temp.veri);
            if (temp.veri.getId() > sonOtelId) {
                sonOtelId = temp.veri.getId();
            }
            temp = temp.next;
        }
    }

    private void rezervasyonlariYukle() {
        Rezervasyon[] okunanlar = dosyaYoneticisi.rezervasyonlariOku();
        for (Rezervasyon r : okunanlar) {
            if ("SIRADA".equalsIgnoreCase(r.getDurum())) {
                beklemeKuyrugu.ekle(r);
            } else {
                onayliRezervasyonlar.ekle(r);
            }
            if (r.getId() > sonRezervasyonId) {
                sonRezervasyonId = r.getId();
            }
        }
    }

    private boolean noktaliVirgulVarMi(String... metinler) {
        for (String m : metinler) {
            if (m != null && m.contains(";")) {
                return true;
            }
        }
        return false;
    }

    // ==================== OTEL İŞLEMLERİ ====================

    // Yeni 14 alanlı tam otel ekleme metodu.
    public Otel otelEkle(String ad, String sehir, String ilce, double fiyat, int bosOdaSayisi,
            int yildiz, double puan, int yorumSayisi, String konaklamaTuru,
            boolean ucretsizIptal, String ozellikler, String aciklama, String gorsel) {
        if (ad == null || sehir == null || ad.trim().isEmpty() || sehir.trim().isEmpty()) {
            return null;
        }
        if (noktaliVirgulVarMi(ad, sehir, ilce, konaklamaTuru, ozellikler, aciklama, gorsel)) {
            return null;
        }
        if (!Double.isFinite(fiyat) || fiyat <= 0 || bosOdaSayisi < 0
                || yildiz < 1 || yildiz > 5
                || !Double.isFinite(puan) || puan < 0.0 || puan > 10.0
                || yorumSayisi < 0) {
            return null;
        }

        sonOtelId++;
        Otel yeniOtel = new Otel(sonOtelId, ad.trim(), sehir.trim(), ilce, fiyat, bosOdaSayisi,
                yildiz, puan, yorumSayisi, konaklamaTuru, ucretsizIptal, ozellikler, aciklama, gorsel);
        liste.ekle(yeniOtel);
        bst.ekle(yeniOtel);
        islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_EKLE, yeniOtel));
        dosyaYoneticisi.otelleriKaydet(liste);
        return yeniOtel;
    }

    // Eski 4 parametreli çağrılarla uyumluluk için.
    public Otel otelEkle(String ad, String sehir, double fiyat, int bosOdaSayisi) {
        return otelEkle(ad, sehir, "Merkez", fiyat, bosOdaSayisi, 3, 8.0, 0, "Otel", true, "", "", "");
    }

    // Eski 3 parametreli çağrılarla uyumluluk için varsayılan 5 boş odalı ekleme.
    public Otel otelEkle(String ad, String sehir, double fiyat) {
        return otelEkle(ad, sehir, fiyat, 5);
    }

    // Otele ait onaylı veya sırada bekleyen aktif rezervasyon var mı kontrolü.
    public boolean otelinAktifRezervasyonuVarMi(int otelId) {
        Rezervasyon[] hepsi = tumRezervasyonlariGetir();
        for (Rezervasyon r : hepsi) {
            if (r.getOtelId() == otelId) {
                return true;
            }
        }
        return false;
    }

    public Otel otelSil(int id) {
        // Aktif veya bekleme kuyruğunda rezervasyonu olan otelin silinmesini engelle.
        if (otelinAktifRezervasyonuVarMi(id)) {
            return null;
        }

        Otel silinen = liste.sil(id);
        if (silinen != null) {
            bst.sil(silinen);
            islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_SIL, silinen));
            dosyaYoneticisi.otelleriKaydet(liste);
        }
        return silinen;
    }

    // Yeni 14 alanlı tam otel güncelleme metodu.
    public boolean otelGuncelle(int id, String yeniAd, String yeniSehir, String yeniIlce,
            double yeniFiyat, int yeniBosOda, int yeniYildiz, double yeniPuan,
            int yeniYorumSayisi, String yeniKonaklamaTuru, boolean yeniUcretsizIptal,
            String yeniOzellikler, String yeniAciklama, String yeniGorsel) {
        if (yeniAd == null || yeniSehir == null || yeniAd.trim().isEmpty() || yeniSehir.trim().isEmpty()) {
            return false;
        }
        if (noktaliVirgulVarMi(yeniAd, yeniSehir, yeniIlce, yeniKonaklamaTuru,
                yeniOzellikler, yeniAciklama, yeniGorsel)) {
            return false;
        }
        if (!Double.isFinite(yeniFiyat) || yeniFiyat <= 0 || yeniBosOda < 0
                || yeniYildiz < 1 || yeniYildiz > 5
                || !Double.isFinite(yeniPuan) || yeniPuan < 0.0 || yeniPuan > 10.0
                || yeniYorumSayisi < 0) {
            return false;
        }

        Otel otel = liste.bul(id);
        if (otel == null) {
            return false;
        }

        // Geri Al (Undo) için güncelleme öncesi tüm alanların kopyasını sakla.
        Otel eskiHali = otel.kopyala();
        boolean fiyatDegisti = Double.compare(otel.getFiyat(), yeniFiyat) != 0;

        if (fiyatDegisti) {
            bst.sil(otel);
        }

        otel.setAd(yeniAd.trim());
        otel.setSehir(yeniSehir.trim());
        otel.setIlce(yeniIlce);
        otel.setFiyat(yeniFiyat);
        otel.setBosOdaSayisi(yeniBosOda);
        otel.setYildiz(yeniYildiz);
        otel.setPuan(yeniPuan);
        otel.setYorumSayisi(yeniYorumSayisi);
        otel.setKonaklamaTuru(yeniKonaklamaTuru);
        otel.setUcretsizIptal(yeniUcretsizIptal);
        otel.setOzellikler(yeniOzellikler);
        otel.setAciklama(yeniAciklama);
        otel.setGorsel(yeniGorsel);

        if (fiyatDegisti) {
            bst.ekle(otel);
        }

        islemYigini.islemKaydet(new Islem(Islem.Tur.OTEL_GUNCELLE, eskiHali));
        dosyaYoneticisi.otelleriKaydet(liste);
        return true;
    }

    // Eski 5 parametreli çağrılarla uyumluluk için ekstra alanları korur.
    public boolean otelGuncelle(int id, String yeniAd, String yeniSehir, double yeniFiyat, int yeniBosOda) {
        Otel otel = liste.bul(id);
        if (otel == null) {
            return false;
        }
        return otelGuncelle(id, yeniAd, yeniSehir, otel.getIlce(), yeniFiyat, yeniBosOda,
                otel.getYildiz(), otel.getPuan(), otel.getYorumSayisi(), otel.getKonaklamaTuru(),
                otel.isUcretsizIptal(), otel.getOzellikler(), otel.getAciklama(), otel.getGorsel());
    }

    // Eski 4 parametreli çağrılarla uyumluluk için mevcut oda sayısını ve ekstra alanları korur.
    public boolean otelGuncelle(int id, String yeniAd, String yeniSehir, double yeniFiyat) {
        Otel otel = liste.bul(id);
        if (otel == null) {
            return false;
        }
        return otelGuncelle(id, yeniAd, yeniSehir, yeniFiyat, otel.getBosOdaSayisi());
    }

    public Otel otelBul(int id) {
        return liste.bul(id);
    }

    public Otel[] otelleriGetir() {
        return liste.tumOtelleriGetir();
    }

    public Otel[] otelleriAra(String anahtar) {
        return liste.ismeVeyaSehireGoreAra(anahtar);
    }

    public Otel[] fiyataGoreAra(double min, double max) {
        return bst.fiyataGoreAra(min, max);
    }

    public Otel[] fiyataGoreSirala() {
        return bst.fiyataGoreSirala();
    }

    public Otel[] fiyataGoreAzalanSirala() {
        return bst.fiyataGoreAzalanSirala();
    }

    public Otel enUcuz() {
        return bst.enUcuz();
    }

    public Otel enPahali() {
        return bst.enPahali();
    }

    public void otelleriListele() {
        liste.listele();
    }

    // ==================== REZERVASYON & KUYRUK (FIFO) ====================

    // Eski 6 parametreli çağrılar ve testlerle uyumluluk için.
    public Rezervasyon rezervasyonYap(int otelId, String musteriAdi, String telefon,
            int kisiSayisi, String oda, String girisTarihi) {
        return rezervasyonYap(otelId, musteriAdi, telefon, kisiSayisi, oda, girisTarihi, "");
    }

    // Müşteri ad soyadını ve işlemi yapan hesabın kullanıcı adını ayrı saklar.
    public Rezervasyon rezervasyonYap(int otelId, String musteriAdi, String telefon,
            int kisiSayisi, String oda, String girisTarihi, String kullaniciAdi) {
        Otel otel = liste.bul(otelId);
        if (otel == null || musteriAdi == null || musteriAdi.trim().isEmpty() || kisiSayisi <= 0) {
            return null;
        }

        String temizAd = musteriAdi.trim();
        String temizTel = (telefon == null) ? "" : telefon.trim();
        String temizOda = (oda == null || oda.trim().isEmpty()) ? "Standart" : oda.trim();
        String temizTarih = (girisTarihi == null) ? "" : girisTarihi.trim();
        String temizKullanici = (kullaniciAdi == null) ? "" : kullaniciAdi.trim();

        if (noktaliVirgulVarMi(temizAd, temizTel, temizOda, temizTarih, temizKullanici)) {
            return null;
        }

        sonRezervasyonId++;
        Rezervasyon yeni;

        if (otel.bosOdaVarMi()) {
            otel.odaAzalt();
            yeni = new Rezervasyon(sonRezervasyonId, otelId, temizAd, temizTel,
                    kisiSayisi, temizOda, temizTarih, "ONAYLANDI", temizKullanici);
            onayliRezervasyonlar.ekle(yeni);
        } else {
            yeni = new Rezervasyon(sonRezervasyonId, otelId, temizAd, temizTel,
                    kisiSayisi, temizOda, temizTarih, "SIRADA", temizKullanici);
            beklemeKuyrugu.ekle(yeni);
        }

        islemYigini.islemKaydet(new Islem(Islem.Tur.REZERVASYON_TALEP_EKLE, yeni));
        tumVerileriKaydet();
        return yeni;
    }

    public boolean rezervasyonIptalEt(int rezervasyonId) {
        // Önce bekleme kuyruğunda ara
        Rezervasyon kuyruktan = beklemeKuyrugu.idIleKaldir(rezervasyonId);
        if (kuyruktan != null) {
            tumVerileriKaydet();
            return true;
        }

        // Onaylı rezervasyonlarda ara
        Rezervasyon onaylidan = onayliRezervasyonlar.idIleKaldir(rezervasyonId);
        if (onaylidan != null) {
            Otel otel = liste.bul(onaylidan.getOtelId());
            if (otel != null) {
                // Bu otel için sırada bekleyen ilk kişiyi FIFO sırasıyla içeri al
                Rezervasyon siradaki = beklemeKuyrugu.otelIcinSiradakiniKaldir(otel.getId());
                if (siradaki != null) {
                    siradaki.setDurum("ONAYLANDI");
                    onayliRezervasyonlar.ekle(siradaki);
                } else {
                    otel.odaArtir();
                }
            }
            tumVerileriKaydet();
            return true;
        }

        return false;
    }

    // Admin panelinden belirli bir otel için sıradaki ilk kişiyi manuel onaylamak için.
    public Rezervasyon otelIcinSiradakiniOnayla(int otelId) {
        Rezervasyon siradaki = beklemeKuyrugu.otelIcinSiradakiniKaldir(otelId);
        if (siradaki == null) {
            return null;
        }

        Otel otel = liste.bul(otelId);
        if (otel != null && otel.bosOdaVarMi()) {
            otel.odaAzalt();
        }

        siradaki.setDurum("ONAYLANDI");
        onayliRezervasyonlar.ekle(siradaki);
        tumVerileriKaydet();
        return siradaki;
    }

    public Rezervasyon[] bekleyenRezervasyonlariGetir() {
        return beklemeKuyrugu.tumKuyruguGetir();
    }

    public Rezervasyon[] onayliRezervasyonlariGetir() {
        return onayliRezervasyonlar.tumKuyruguGetir();
    }

    public Rezervasyon[] tumRezervasyonlariGetir() {
        Rezervasyon[] onaylilar = onayliRezervasyonlar.tumKuyruguGetir();
        Rezervasyon[] bekleyenler = beklemeKuyrugu.tumKuyruguGetir();
        Rezervasyon[] hepsi = new Rezervasyon[onaylilar.length + bekleyenler.length];

        System.arraycopy(onaylilar, 0, hepsi, 0, onaylilar.length);
        System.arraycopy(bekleyenler, 0, hepsi, onaylilar.length, bekleyenler.length);
        return hepsi;
    }

    private boolean rezervasyonKullaniciyaAitMi(Rezervasyon r, String arananKullanici) {
        if (r == null) return false;
        String hesap = r.getKullaniciAdi();
        if (hesap != null && !hesap.isEmpty()) {
            return hesap.equalsIgnoreCase(arananKullanici);
        }
        // Eski 8 sütunlu kayıtlarda kullanıcı adı boş olacağından müşteri adına göre eşleştir.
        return r.getMusteriAdi().equalsIgnoreCase(arananKullanici);
    }

    public Rezervasyon[] kullaniciRezervasyonlariniGetir(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            return new Rezervasyon[0];
        }

        String aranan = kullaniciAdi.trim();
        Rezervasyon[] hepsi = tumRezervasyonlariGetir();
        int sayac = 0;

        for (Rezervasyon r : hepsi) {
            if (rezervasyonKullaniciyaAitMi(r, aranan)) {
                sayac++;
            }
        }

        Rezervasyon[] sonuc = new Rezervasyon[sayac];
        int i = 0;
        for (Rezervasyon r : hepsi) {
            if (rezervasyonKullaniciyaAitMi(r, aranan)) {
                sonuc[i++] = r;
            }
        }
        return sonuc;
    }

    public boolean tumVerileriKaydet() {
        boolean otelOk = dosyaYoneticisi.otelleriKaydet(liste);
        boolean rezOk = dosyaYoneticisi.rezervasyonlariKaydet(tumRezervasyonlariGetir());
        return otelOk && rezOk;
    }

    // ==================== GERİ AL (STACK / UNDO) ====================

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
                        bst.sil(silinen);
                        dosyaYoneticisi.otelleriKaydet(liste);
                        return true;
                    }
                }
                return false;

            case OTEL_SIL:
                if (sonIslem.getVeri() instanceof Otel) {
                    Otel silinenOtel = (Otel) sonIslem.getVeri();
                    if (liste.ekle(silinenOtel)) {
                        bst.ekle(silinenOtel);
                        dosyaYoneticisi.otelleriKaydet(liste);
                        return true;
                    }
                }
                return false;

            case OTEL_GUNCELLE:
                if (sonIslem.getVeri() instanceof Otel) {
                    Otel eskiHali = (Otel) sonIslem.getVeri();
                    Otel mevcut = liste.bul(eskiHali.getId());
                    if (mevcut != null) {
                        boolean fiyatDegisti = Double.compare(mevcut.getFiyat(), eskiHali.getFiyat()) != 0;
                        if (fiyatDegisti) {
                            bst.sil(mevcut);
                        }
                        mevcut.setAd(eskiHali.getAd());
                        mevcut.setSehir(eskiHali.getSehir());
                        mevcut.setIlce(eskiHali.getIlce());
                        mevcut.setFiyat(eskiHali.getFiyat());
                        mevcut.setBosOdaSayisi(eskiHali.getBosOdaSayisi());
                        mevcut.setYildiz(eskiHali.getYildiz());
                        mevcut.setPuan(eskiHali.getPuan());
                        mevcut.setYorumSayisi(eskiHali.getYorumSayisi());
                        mevcut.setKonaklamaTuru(eskiHali.getKonaklamaTuru());
                        mevcut.setUcretsizIptal(eskiHali.isUcretsizIptal());
                        mevcut.setOzellikler(eskiHali.getOzellikler());
                        mevcut.setAciklama(eskiHali.getAciklama());
                        mevcut.setGorsel(eskiHali.getGorsel());
                        if (fiyatDegisti) {
                            bst.ekle(mevcut);
                        }
                        dosyaYoneticisi.otelleriKaydet(liste);
                        return true;
                    }
                }
                return false;

            case REZERVASYON_TALEP_EKLE:
                if (sonIslem.getVeri() instanceof Rezervasyon) {
                    Rezervasyon rez = (Rezervasyon) sonIslem.getVeri();
                    if (beklemeKuyrugu.idIleKaldir(rez.getId()) != null) {
                        tumVerileriKaydet();
                        return true;
                    }
                    if (onayliRezervasyonlar.idIleKaldir(rez.getId()) != null) {
                        Otel otel = liste.bul(rez.getOtelId());
                        if (otel != null) {
                            otel.odaArtir();
                        }
                        tumVerileriKaydet();
                        return true;
                    }
                }
                return false;

            default:
                return false;
        }
    }

    public Islem sonIslemiGor() {
        return islemYigini.sonIslemiGor();
    }

    public Islem[] islemGecmisiniGetir() {
        return islemYigini.tumIslemleriGetir();
    }

    public boolean geriAlinabilirMi() {
        return !islemYigini.bosMu();
    }

    public TreeNode getFiyatBstKok() {
        return bst.getKok();
    }

    public int getFiyatBstYukseklik() {
        return bst.yukseklik();
    }

    public int getFiyatBstElemanSayisi() {
        return bst.getElemanSayisi();
    }
}