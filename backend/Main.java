package backend;

public class Main {
    public static void main(String[] args) throws Exception {

        
        // - SAMET DELİCE EKLEDİ.
        DosyaYoneticisi dosyaYoneticisi = new DosyaYoneticisi();

        OtelBagliListe dosyadanGelenListe = new OtelBagliListe();
        dosyaYoneticisi.otelleriOku(dosyadanGelenListe);

        dosyadanGelenListe.listele();
    }
}
