package backend.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import backend.model.Kullanici;
import backend.veriyapilari.KullaniciListesi;
import backend.veriyapilari.KullaniciNode;

public class KullaniciDosyaYoneticisi {

    private static final String DOSYA_ADI = "kullanicilar.txt";

    // - BAĞLI LİSTEYİ DOSYAYA YAZMA.
    public boolean kullanicilariKaydet(KullaniciListesi liste) {
        if (liste == null) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOSYA_ADI, StandardCharsets.UTF_8))) {
            KullaniciNode temp = liste.getHead();

            while (temp != null) {
                writer.write(temp.veri.dosyaSatiriCevir());
                writer.newLine();
                temp = temp.next;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Kullanici dosyasi yazma hatasi: " + e.getMessage());
            return false;
        }
    }

    // - DOSYAYI OKUYUP BAĞLI LİSTEYE YÜKLEME (eski 3'lü ve yeni 5'li formatı destekler).
    public void kullanicilariOku(KullaniciListesi liste) {
        if (liste == null) {
            return;
        }

        File dosya = new File(DOSYA_ADI);
        if (!dosya.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(DOSYA_ADI, StandardCharsets.UTF_8))) {
            String satir;

            while ((satir = reader.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";", -1);
                if (parcalar.length != 3 && parcalar.length != 5) {
                    System.out.println("Bozuk kullanici satiri atlandi: " + satir);
                    continue;
                }

                String kullaniciAdi = parcalar[0].trim();
                String sifre = parcalar[1].trim();
                String rol = parcalar[2].trim();
                String eposta = (parcalar.length == 5) ? parcalar[3].trim() : "";
                String telefon = (parcalar.length == 5) ? parcalar[4].trim() : "";

                if (kullaniciAdi.isEmpty() || sifre.isEmpty() || rol.isEmpty()) {
                    continue;
                }

                liste.ekle(new Kullanici(kullaniciAdi, sifre, rol, eposta, telefon));
            }
        } catch (IOException e) {
            System.out.println("Kullanici dosyasi okuma hatasi: " + e.getMessage());
        }
    }
}