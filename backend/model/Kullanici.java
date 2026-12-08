package backend.model;

public class Kullanici {

    private String kullaniciAdi;
    private String sifre;
    private String rol;
    private String eposta;
    private String telefon;

    public Kullanici(String kullaniciAdi, String sifre, String rol, String eposta, String telefon) {
        this.kullaniciAdi = (kullaniciAdi == null) ? "" : kullaniciAdi.trim();
        this.sifre = (sifre == null) ? "" : sifre;
        this.rol = (rol == null || rol.trim().isEmpty()) ? "musteri" : rol.trim();
        this.eposta = (eposta == null) ? "" : eposta.trim();
        this.telefon = (telefon == null) ? "" : telefon.trim();
    }

    // Eski 3 parametreli çağrılarla uyumluluk için.
    public Kullanici(String kullaniciAdi, String sifre, String rol) {
        this(kullaniciAdi, sifre, rol, "", "");
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getRol() {
        return rol;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = (eposta == null) ? "" : eposta.trim();
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = (telefon == null) ? "" : telefon.trim();
    }

    public boolean adminMi() {
        return "admin".equalsIgnoreCase(rol);
    }

    // Dosyaya yazarken kullanılacak satır: ad;sifre;rol;eposta;telefon
    public String dosyaSatiriCevir() {
        return kullaniciAdi + ";" + sifre + ";" + rol + ";" + eposta + ";" + telefon;
    }

    @Override
    public String toString() {
        return kullaniciAdi + " (" + rol + ")";
    }
}