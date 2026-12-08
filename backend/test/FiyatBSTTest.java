package backend.test;

import backend.model.Otel;
import backend.veriyapilari.FiyatBST;
import java.util.List;

// Esra Kesip tarafından eklendi 08/12/2026
// BST algoritmalarının ayrıntılı otomatik testleri.
public class FiyatBSTTest {

    private static int gecenTest = 0;
    private static int kalanTest = 0;

    // Test sonucunu kontrol eder ve sayaçları günceller.
    private static void kontrolEt(String testAdi, boolean kosul) {
        if (kosul) {
            gecenTest++;
            System.out.println("[GEÇTİ] " + testAdi);
        } else {
            kalanTest++;
            System.out.println("[KALDI] " + testAdi);
        }
    }

    // Testlerde kullanılacak 15 örnek otel.
    // Fiyatlar gerçek zamanlı fiyatlar değil, demo değerleridir.
    private static Otel[] demoOtelleriOlustur() {
        return new Otel[]{
                new Otel(101, "Mövenpick Malatya", "Malatya", 5000, 10),
                new Otel(102, "İbis Eskişehir", "Eskişehir", 2500, 8),
                new Otel(103, "Pine Beach Belek", "Antalya", 7500, 12),
                new Otel(104, "Hotel El Ruha", "Şanlıurfa", 1500, 5),
                new Otel(105, "İbis İzmir Alsancak", "İzmir", 3500, 7),
                new Otel(106, "Hilton İstanbul Bosphorus", "İstanbul", 6000, 15),
                new Otel(107, "Raffles İstanbul", "İstanbul", 15000, 4),
                new Otel(108, "Park Dedeman Kastamonu", "Kastamonu", 2500, 6),
                new Otel(109, "Tuğcan Otel", "Gaziantep", 4000, 9),
                new Otel(110, "Hilton Garden Inn Yalova", "Yalova", 2000, 8),
                new Otel(111, "Ankara HiltonSA", "Ankara", 5000, 11),
                new Otel(112, "Mersin HiltonSA", "Mersin", 3000, 7),
                new Otel(113, "Adana HiltonSA", "Adana", 4500, 10),
                new Otel(114, "Swissotel Büyük Efes", "İzmir", 8000, 12),
                new Otel(115, "Lonicera City Hotel", "Antalya", 1000, 0)
        };
    }

    // Döndürülen otellerin ID sırasını doğrular.
    private static boolean idleriDogrula(
            List<Otel> oteller, int... beklenenIdler) {

        if (oteller.size() != beklenenIdler.length) {
            return false;
        }

        for (int i = 0; i < beklenenIdler.length; i++) {
            if (oteller.get(i).getId() != beklenenIdler[i]) {
                return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {

        FiyatBST bst = new FiyatBST();

        System.out.println("====================================");
        System.out.println("      AYRINTILI FİYAT BST TESTLERİ");
        System.out.println("====================================");

        // 1. Boş ağaç testleri
        kontrolEt("Boş ağaç kontrolü", bst.bosMu());
        kontrolEt("Boş ağaç yüksekliği", bst.yukseklik() == 0);
        kontrolEt("Boş ağaç eleman sayısı", bst.getElemanSayisi() == 0);
        kontrolEt("Boş ağaç minimum", bst.enUcuz() == null);
        kontrolEt("Boş ağaç maksimum", bst.enPahali() == null);
        kontrolEt("Boş ağaç sıralama", bst.fiyataGoreSirala().isEmpty());
        kontrolEt("Boş ağaç arama", bst.fiyataGoreAra(1000, 5000).isEmpty());

        // 2. Demo verilerinin eklenmesi
        Otel[] oteller = demoOtelleriOlustur();

        for (Otel otel : oteller) {
            bst.ekle(otel);
        }

        kontrolEt("15 otel eklendi", bst.getElemanSayisi() == 15);

        // Aynı fiyat ve ID'ye sahip kayıt tekrar eklenmemeli.
        bst.ekle(oteller[0]);

        kontrolEt("Tekrarlı kayıt engellendi",
                bst.getElemanSayisi() == 15);

        // 3. Sıralama testleri
        kontrolEt("Artan fiyat sıralaması",
                idleriDogrula(bst.fiyataGoreSirala(),
                        115, 104, 110, 102, 108,
                        112, 105, 109, 113, 101,
                        111, 106, 103, 114, 107));

        kontrolEt("Azalan fiyat sıralaması",
                idleriDogrula(bst.fiyataGoreAzalanSirala(),
                        107, 114, 103, 106, 111,
                        101, 113, 109, 105, 112,
                        108, 102, 110, 104, 115));

        // 4. Minimum ve maksimum
        kontrolEt("En ucuz otel",
                bst.enUcuz().getId() == 115);

        kontrolEt("En pahalı otel",
                bst.enPahali().getId() == 107);

        // 5. Fiyat aralığı testleri
        kontrolEt("2000-5000 TL aralığı ve sınır değerleri",
                idleriDogrula(bst.fiyataGoreAra(2000, 5000),
                        110, 102, 108, 112, 105,
                        109, 113, 101, 111));

        kontrolEt("Eşit fiyatlı oteller",
                idleriDogrula(bst.fiyataGoreAra(2500, 2500),
                        102, 108));

        kontrolEt("Sonuç bulunmayan fiyat aralığı",
                bst.fiyataGoreAra(16000, 20000).isEmpty());

        kontrolEt("Geçersiz fiyat aralığı",
                bst.fiyataGoreAra(5000, 2000).isEmpty());

        kontrolEt("NaN fiyat sınırı",
                bst.fiyataGoreAra(Double.NaN, 5000).isEmpty());

        kontrolEt("Sonsuz fiyat sınırı",
                bst.fiyataGoreAra(1000,
                        Double.POSITIVE_INFINITY).isEmpty());

        // 6. Ağaç yüksekliği
        kontrolEt("15 otellik ağacın yüksekliği",
                bst.yukseklik() == 5);

        // 7. Çocuksuz düğüm silme
        bst.sil(oteller[14]);

        kontrolEt("Çocuksuz düğüm silme",
                bst.getElemanSayisi() == 14
                        && bst.enUcuz().getId() == 104);

        // 8. Tek çocuklu düğüm silme
        bst.sil(oteller[3]);

        kontrolEt("Tek çocuklu düğüm silme",
                bst.getElemanSayisi() == 13
                        && bst.enUcuz().getId() == 110);

        // 9. İki çocuklu kök düğümü silme
        bst.sil(oteller[0]);

        kontrolEt("İki çocuklu kök düğümü silme",
                idleriDogrula(bst.fiyataGoreSirala(),
                        110, 102, 108, 112, 105, 109,
                        113, 111, 106, 103, 114, 107));

        // 10. Eşit fiyatlı otellerden yalnızca birini silme
        bst.sil(oteller[1]);

        kontrolEt("Eşit fiyatlı otelin ID ile silinmesi",
                idleriDogrula(bst.fiyataGoreAra(2500, 2500),
                        108)
                        && bst.getElemanSayisi() == 11);

        // 11. Var olmayan oteli silme
        bst.sil(new Otel(999, "Test", "Ankara", 2500, 1));

        kontrolEt("Var olmayan oteli silme",
                bst.getElemanSayisi() == 11);

        // 12. Null kontrolü
        bst.ekle(null);
        bst.sil(null);

        kontrolEt("Null ekleme ve silme",
                bst.getElemanSayisi() == 11);

        // 13. Ağacı temizleme
        bst.temizle();

        kontrolEt("Ağacı temizleme",
                bst.bosMu()
                        && bst.getElemanSayisi() == 0
                        && bst.yukseklik() == 0);

        // 14. Tek düğümlü ağaç
        bst.ekle(oteller[0]);

        kontrolEt("Tek düğümlü ağacın yüksekliği",
                bst.yukseklik() == 1);

        bst.sil(oteller[0]);

        kontrolEt("Son düğümü silme", bst.bosMu());

        System.out.println("\n====================================");
        System.out.println("SONUÇ: " + gecenTest + " GEÇTİ | "
                + kalanTest + " KALDI");
        System.out.println("====================================");

        if (kalanTest > 0) {
            throw new AssertionError("Başarısız BST testleri var.");
        }
    }
}