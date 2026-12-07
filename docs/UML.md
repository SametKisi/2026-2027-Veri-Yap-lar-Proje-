# Konaklama Rezervasyon Sistemi
## Syntax Squad — VY-018

Hazırlayan: Esra Kesip
Tarih: 08.12.2026

## 1. Model Sınıfları

```mermaid
classDiagram
class TemelKayit {
    <<abstract>>
    -int id
    +getId() int
    +dosyaSatiriCevir()* String
}
class Otel {
    -String ad
    -String sehir
    -double fiyat
    -int bosOdaSayisi
    +bosOdaVarMi() boolean
    +odaAzalt() boolean
    +odaArtir() void
    +kopyala() Otel
    +metinOtelOlustur(String) Otel
    +dosyaSatiriCevir() String
}
class Rezervasyon {
    -int otelId
    -String musteriAdi
    -String telefon
    -int kisiSayisi
    -String oda
    -String girisTarihi
    -String durum
    +setDurum(String) void
    +dosyaSatiriCevir() String
}
class Kullanici {
    -String kullaniciAdi
    -String sifre
    -String rol
    +adminMi() boolean
    +dosyaSatiriCevir() String
}
class Islem {
    -Tur tur
    -Object veri
    +getTur() Tur
    +getVeri() Object
}
class Tur {
    <<enumeration>>
    OTEL_EKLE
    OTEL_SIL
    OTEL_GUNCELLE
    REZERVASYON_TALEP_EKLE
}
TemelKayit <|-- Otel
TemelKayit <|-- Rezervasyon
Rezervasyon ..> Otel : otelId
Islem --> Tur
Islem ..> Otel
Islem ..> Rezervasyon
```

## 2. Veri Yapıları

```mermaid
classDiagram
class FiyatBST {
    -TreeNode kok
    +ekle(Otel) void
    +sil(Otel) void
    +fiyataGoreSirala() List
    +fiyataGoreAzalanSirala() List
    +fiyataGoreAra(double,double) List
    +enUcuz() Otel
    +enPahali() Otel
    +yukseklik() int
    +getElemanSayisi() int
    +bosMu() boolean
    +temizle() void
}
class TreeNode {
    +Otel otel
    +TreeNode left
    +TreeNode right
}
class OtelBagliListe {
    -OtelNode head
    -OtelNode tail
    -int elemanSayisi
    +ekle(Otel) boolean
    +bul(int) Otel
    +sil(int) Otel
    +tumOtelleriGetir() Otel[]
}
class OtelNode {
    +Otel veri
    +OtelNode next
    +OtelNode prev
}
class RezervasyonKuyrugu {
    -RezervasyonNode head
    -RezervasyonNode tail
    -int elemanSayisi
    +ekle(Rezervasyon) void
    +kaldir() Rezervasyon
    +idIleKaldir(int) Rezervasyon
    +otelIcinSiradakiniKaldir(int) Rezervasyon
}
class RezervasyonNode {
    +Rezervasyon data
    +RezervasyonNode next
}
class IslemYigini {
    -StackNode top
    -int elemanSayisi
    +islemKaydet(Islem) void
    +geriAl() Islem
    +sonIslemiGor() Islem
}
class StackNode {
    ~Islem islemData
    ~StackNode next
}
class KullaniciListesi {
    -KullaniciNode head
    -KullaniciNode tail
    -int elemanSayisi
    +ekle(Kullanici) boolean
    +bul(String) Kullanici
}
class KullaniciNode {
    +Kullanici veri
    +KullaniciNode next
}
FiyatBST *-- TreeNode
TreeNode --> TreeNode : left / right
TreeNode --> Otel
OtelBagliListe *-- OtelNode
OtelNode --> OtelNode : next / prev
OtelNode --> Otel
RezervasyonKuyrugu *-- RezervasyonNode
RezervasyonNode --> RezervasyonNode : next
RezervasyonNode --> Rezervasyon
IslemYigini *-- StackNode
StackNode --> StackNode : next
StackNode --> Islem
KullaniciListesi *-- KullaniciNode
KullaniciNode --> KullaniciNode : next
KullaniciNode --> Kullanici
```

StackNode, IslemYigini içerisinde tanımlanan
private static bir iç sınıftır.

BST ve çift yönlü bağlı liste aynı Otel nesnelerine
referans tutmaktadır.

## 3. Servis ve Arayüz Katmanı

```mermaid
classDiagram
class Application
class AppStarter
class MainController
class LoginController
class DetayController
class OtelSistemi {
    -OtelBagliListe liste
    -FiyatBST bst
    -IslemYigini islemYigini
    -RezervasyonKuyrugu beklemeKuyrugu
    -RezervasyonKuyrugu onayliRezervasyonlar
    -DosyaYoneticisi dosyaYoneticisi
    +otelEkle()
    +otelSil()
    +otelGuncelle()
    +fiyataGoreAra()
    +rezervasyonYap()
    +rezervasyonIptalEt()
    +sonIslemiGeriAl()
}
class KullaniciSistemi {
    -KullaniciListesi liste
    -KullaniciDosyaYoneticisi dosyaYoneticisi
    -Kullanici aktifKullanici
    +kayitOl()
    +girisYap()
    +cikisYap()
}
class DosyaYoneticisi {
    +otelleriKaydet()
    +otelleriOku()
    +rezervasyonlariKaydet()
    +rezervasyonlariOku()
}
class KullaniciDosyaYoneticisi {
    +kullanicilariKaydet()
    +kullanicilariOku()
}
Application <|-- AppStarter
AppStarter ..> MainController : FXML
MainController ..> DetayController
MainController ..> LoginController : FXML
DetayController ..> Otel
OtelSistemi *-- FiyatBST
OtelSistemi *-- OtelBagliListe
OtelSistemi *-- IslemYigini
OtelSistemi *-- "2" RezervasyonKuyrugu
OtelSistemi *-- DosyaYoneticisi
KullaniciSistemi *-- KullaniciListesi
KullaniciSistemi *-- KullaniciDosyaYoneticisi
KullaniciSistemi --> Kullanici
DosyaYoneticisi ..> OtelBagliListe
DosyaYoneticisi ..> RezervasyonKuyrugu
KullaniciDosyaYoneticisi ..> KullaniciListesi
```

## Notlar

- UML, 08.12.2026 tarihindeki kaynak kodlara göre hazırlanmıştır.
- Okunabilirlik için bazı yardımcı metotlar ve getter/setter metotları gösterilmemiştir.
- Frontend ve backend entegrasyonu tamamlandığında diyagram güncellenmelidir.
- Test sınıfları üretim mimarisi diyagramına dahil edilmemiştir.
