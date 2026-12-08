# BST Teknik Raporu

**Proje:** Konaklama Rezervasyon Sistemi (VY-018)

**Ekip:** Syntax Squad

**Hazırlayan:** Esra Kesip

**Tarih:** 08.12.2026

## 1. Amaç

Otellerin gecelik fiyatlarına göre sıralanması,
belirli fiyat aralıklarında aranması ve minimum
ve maksimum fiyatlı otellerin bulunması amacıyla
Binary Search Tree (BST) kullanılmıştır.

## 2. Gerçekleştirilen Çalışmalar

- Rekürsif ekleme ve silme algoritmaları.
- Çocuksuz, tek çocuklu ve iki çocuklu düğüm silme.
- Fiyat ve ID tabanlı karşılaştırma.
- Eşit fiyatlı otellerin desteklenmesi.
- In-Order ve ters In-Order sıralama.
- Sınırlar dahil fiyat aralığında arama.
- Minimum ve maksimum fiyat bulma.
- Ağaç yüksekliği hesaplama.
- Otel nesnesinin dosya formatına dönüştürülmesi.
- BST ve çift yönlü bağlı liste entegrasyonu.
- Fiyat güncellemesinde silme ve yeniden ekleme.
- 15 otellik test veri seti.
- 29 ayrıntılı otomatik BST testi.

## 3. Algoritmanın Çalışma Mantığı

Oteller önce fiyatlarına, fiyatların eşit olması
durumunda ID değerlerine göre karşılaştırılır.

Küçük anahtarlar sol alt ağaca, büyük anahtarlar
sağ alt ağaca yerleştirilir.

İki çocuklu düğüm silinirken sağ alt ağacın
minimum düğümü halef olarak kullanılır.

Fiyat aralığında arama sırasında gereksiz
alt ağaçlar dolaşılmaz.

## 4. Zaman Karmaşıklığı

| İşlem | Dengeli ağaç | En kötü durum |
|---|---|---|
| Ekleme | O(log n) | O(n) |
| Silme | O(log n) | O(n) |
| Minimum | O(log n) | O(n) |
| Maksimum | O(log n) | O(n) |
| Aralık arama | O(log n + k) | O(n) |
| Sıralama | O(n) | O(n) |
| Yükseklik | O(n) | O(n) |
| Eleman sayısı | O(n) | O(n) |

n: Toplam otel sayısı.
k: Arama sonucundaki otel sayısı.

Standart BST kullanıldığından ağacın dengeli
kalması garanti edilmemektedir.

## 5. Test Sonuçları

| Test grubu | Başarılı | Başarısız |
|---|---:|---:|
| Genel backend | 34 | 0 |
| Ayrıntılı BST | 29 | 0 |
| Toplam | 63 | 0 |

Çalıştırılan testlerin tamamı başarıyla geçmiştir.

## 6. Sonuç

BST algoritmaları gerçekleştirilen testlerde
beklenen sonuçları üretmiştir.

JavaFX entegrasyonunun tamamlanması ve uçtan
uca sistem testlerinin yapılması gerekmektedir.
