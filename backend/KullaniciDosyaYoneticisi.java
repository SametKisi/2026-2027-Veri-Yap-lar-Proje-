package backend;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class KullaniciDosyaYoneticisi {

    // - DOSYA TANIMI.
    private static final String DOSYA_ADI = "kullanicilar.txt";

    // - BAĞLI LİSTEYİ DOSYAYA YAZMA.
    public void kullanicilariKaydet(KullaniciListesi liste) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOSYA_ADI, StandardCharsets.UTF_8))) {
            KullaniciNode temp = liste.getHead();

            while (temp != null) {
                writer.write(temp.veri.dosyaSatiriCevir());
                writer.newLine();
                temp = temp.next;
            }
        }

        catch (IOException e) {
            System.out.println("Kullanici dosyasi yazma hatasi: " + e.getMessage());
        }
    }

    // - DOSYAYI OKUYUP LİSTEYE GERİ YAZMA.
    public void kullanicilariOku(KullaniciListesi liste) {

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

                String[] parcalar = satir.split(";");

                if (parcalar.length < 3) {
                    continue;
                }

                String kullaniciAdi = parcalar[0].trim();
                String sifre = parcalar[1].trim();
                String rol = parcalar[2].trim();

                liste.ekle(new Kullanici(kullaniciAdi, sifre, rol));
            }
        }

        catch (IOException e) {
            System.out.println("Kullanici dosyasi okuma hatasi: " + e.getMessage());
        }
    }
}