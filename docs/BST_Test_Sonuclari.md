# BST Otomatik Test Sonuçları

**Hazırlayan:** Esra Kesip

**Tarih:** 08.12.2026

**Test sınıfı:** backend.test.FiyatBSTTest

**Test veri seti:** 15 otel

| No | Test senaryosu | Beklenen sonuç | Durum |
|---:|---|---|---|
| 1 | Boş ağaç kontrolü | true | GEÇTİ |
| 2 | Boş ağaç yüksekliği | 0 | GEÇTİ |
| 3 | Boş ağaç eleman sayısı | 0 | GEÇTİ |
| 4 | Boş ağaç minimum | null | GEÇTİ |
| 5 | Boş ağaç maksimum | null | GEÇTİ |
| 6 | Boş ağaç sıralama | Boş liste | GEÇTİ |
| 7 | Boş ağaç arama | Boş liste | GEÇTİ |
| 8 | Otel ekleme | 15 kayıt | GEÇTİ |
| 9 | Tekrarlı kayıt | Engellenmesi | GEÇTİ |
| 10 | Artan sıralama | Küçükten büyüğe | GEÇTİ |
| 11 | Azalan sıralama | Büyükten küçüğe | GEÇTİ |
| 12 | En ucuz otel | 1000 TL | GEÇTİ |
| 13 | En pahalı otel | 15000 TL | GEÇTİ |
| 14 | 2000-5000 TL aralığı | 9 otel | GEÇTİ |
| 15 | Eşit fiyatlı oteller | İki farklı kayıt | GEÇTİ |
| 16 | Sonuçsuz fiyat aralığı | Boş liste | GEÇTİ |
| 17 | Geçersiz fiyat aralığı | Boş liste | GEÇTİ |
| 18 | NaN fiyat sınırı | Boş liste | GEÇTİ |
| 19 | Sonsuz fiyat sınırı | Boş liste | GEÇTİ |
| 20 | Ağaç yüksekliği | 5 | GEÇTİ |
| 21 | Çocuksuz düğüm silme | Başarılı silme | GEÇTİ |
| 22 | Tek çocuklu düğüm silme | BST yapısı korunur | GEÇTİ |
| 23 | İki çocuklu kök silme | BST yapısı korunur | GEÇTİ |
| 24 | Eşit fiyatlı oteli silme | ID bazlı silme | GEÇTİ |
| 25 | Olmayan oteli silme | Ağaç değişmez | GEÇTİ |
| 26 | Null ekleme ve silme | Ağaç değişmez | GEÇTİ |
| 27 | Ağacı temizleme | Boş ağaç | GEÇTİ |
| 28 | Tek düğümlü ağaç yüksekliği | 1 | GEÇTİ |
| 29 | Son düğümü silme | Boş ağaç | GEÇTİ |

## Gerçek Terminal Sonucu

SONUÇ: 29 GEÇTİ | 0 KALDI

## Genel Sonuç

- Genel backend: 34 başarılı, 0 başarısız.
- Ayrıntılı BST: 29 başarılı, 0 başarısız.
- Toplam: 63 başarılı, 0 başarısız.
- Çalıştırılan testlerde başarı oranı: %100.

Bu sonuçlar tüm olası hata senaryolarının
elendiğini garanti etmez.
