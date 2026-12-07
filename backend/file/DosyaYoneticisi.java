package backend.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.veriyapilari.OtelBagliListe;
import backend.veriyapilari.OtelNode;
import backend.veriyapilari.RezervasyonKuyrugu;

public class DosyaYoneticisi {

    private static final String OTEL_DOSYA_ADI = "oteller.txt";
    private static final String REZERVASYON_DOSYA_ADI = "rezervasyonlar.txt";

    // - OTELLERİ BAĞLI LİSTEDEN DOSYAYA YAZMA.
    public boolean otelleriKaydet(OtelBagliListe liste) {
        if (liste == null) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OTEL_DOSYA_ADI, StandardCharsets.UTF_8))) {
            OtelNode temp = liste.getHead();

            while (temp != null) {
                writer.write(temp.veri.dosyaSatiriCevir());
                writer.newLine();
                temp = temp.next;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Otel dosyasi yazma hatasi: " + e.getMessage());
            return false;
        }
    }

    // - OTELLERİ DOSYADAN OKUYUP BAĞLI LİSTEYE YÜKLEME.
    public void otelleriOku(OtelBagliListe liste) {
        if (liste == null) {
            return;
        }

        File dosya = new File(OTEL_DOSYA_ADI);
        if (!dosya.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(OTEL_DOSYA_ADI, StandardCharsets.UTF_8))) {
            String satir;

            while ((satir = reader.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }

                try {
                    Otel okunanOtel = Otel.metinOtelOlustur(satir);
                    liste.ekle(okunanOtel);
                } catch (IllegalArgumentException e) {
                    System.out.println("Bozuk otel satiri atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Otel dosyasi okuma hatasi: " + e.getMessage());
        }
    }

    // - TÜM REZERVASYONLARI (ONAYLI + SIRADA) DOSYAYA YAZMA.
    public boolean rezervasyonlariKaydet(Rezervasyon[] rezervasyonlar) {
        if (rezervasyonlar == null) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REZERVASYON_DOSYA_ADI, StandardCharsets.UTF_8))) {
            for (Rezervasyon r : rezervasyonlar) {
                if (r != null) {
                    writer.write(r.dosyaSatiriCevir());
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Rezervasyon dosyasi yazma hatasi: " + e.getMessage());
            return false;
        }
    }

    // - REZERVASYONLARI DOSYADAN OKUMA.
    public Rezervasyon[] rezervasyonlariOku() {
        File dosya = new File(REZERVASYON_DOSYA_ADI);
        if (!dosya.exists()) {
            return new Rezervasyon[0];
        }

        RezervasyonKuyrugu gecici = new RezervasyonKuyrugu();

        try (BufferedReader reader = new BufferedReader(new FileReader(REZERVASYON_DOSYA_ADI, StandardCharsets.UTF_8))) {
            String satir;

            while ((satir = reader.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }

                try {
                    Rezervasyon okunan = Rezervasyon.metinRezervasyonOlustur(satir);
                    gecici.ekle(okunan);
                } catch (IllegalArgumentException e) {
                    System.out.println("Bozuk rezervasyon satiri atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Rezervasyon dosyasi okuma hatasi: " + e.getMessage());
        }

        return gecici.tumKuyruguGetir();
    }
}