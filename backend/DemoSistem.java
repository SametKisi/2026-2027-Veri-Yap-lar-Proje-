package backend;

public class DemoSistem {

    public static void main(String[] args) {
        OtelSistemi sistem = new OtelSistemi();

        System.out.println("--- 1) Açılışta dosyadan gelenler ---");
        sistem.otelleriListele();

        System.out.println("--- 2) Otel ekleme ---");
        Otel yeni = sistem.otelEkle("Demo Otel", "Malatya", 2000.0);
        sistem.otelleriListele();

        System.out.println("--- 3) Geçersiz girişler ---");
        Otel bos = sistem.otelEkle("", "Malatya", 100.0);
        if (bos == null) {
            System.out.println("Boş ad reddedildi");
        }
        Otel bozuk = sistem.otelEkle("Bozuk;Otel", "Malatya", -5.0);
        if (bozuk == null) {
            System.out.println("Geçersiz otel reddedildi");
        }

        System.out.println("--- 4) Silme ---");
        sistem.otelSil(yeni.getId());
        sistem.otelleriListele();
    }
}
