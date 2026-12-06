package backend;

//Esra ekledi 06-12
//Bagli liste, BST, yigin ve dosya entegrasyon testi
public class OtelSistemiTest {

    private static void kontrol(boolean kosul, String mesaj){
        if (!kosul){
            throw new AssertionError("Başarısız : "+mesaj);
        }

        System.out.println("Basarili: "+ mesaj);
    }

    public static void main(String[] args) {
        OtelSistemi sistem= new OtelSistemi();

        //1. Otel ekleme Testi
        Otel o1= sistem.otelEkle("Test Otel A","Malatya",2500);
        Otel o2=sistem.otelEkle("Test Otel B","Antalya",5000);
        Otel o3=sistem.otelEkle("Test Otel C","Ankara",2500);

        kontrol(sistem.otelleriGetir().length==3, "Bagli listeye 3 otel eklendi");
        kontrol(sistem.fiyataGoreSirala().length==3,"BST ye 3 otel eklendi");

        //2. Esit fiyat testi
        kontrol(sistem.fiyataGoreAra(2500,2500).length==2,"Esit fiyatli oteller korundu");

        //3.En ucuz ve en pahali otel Testi
        kontrol(sistem.enUcuz().getFiyat()==2500,"En ucuz otel dogru");
        kontrol(sistem.enPahali().getFiyat()==5000,"En pahali otel dogru");

        //4.Fiyat guncelleme testi
        boolean guncellendi= sistem.otelGuncelle(o1.getId(),"Test Otel A","Malatya",9000);
        kontrol(guncellendi,"Otel guncellendi");
        kontrol(sistem.enPahali().getId()== o1.getId(),"Guncellenen otel BST de dogru konuma tasındi");
        kontrol(sistem.fiyataGoreAra(2500,2500).length==1,"Eski fiyat kaydi BST den kaldirildi");

        //5. Gecersiz fiyat testi
        kontrol(!sistem.otelGuncelle(o1.getId(),"Test Otel A","Malatya",-500),"Negatif fiyat reddedildi");
        kontrol(sistem.enPahali().getFiyat()==9000,"Gecersiz guncelleme veriyi bozmadı");

        //6.Otel silme testi
        sistem.otelSil(o2.getId());

        kontrol(sistem.otelleriGetir().length==2,"Otel bagli listeden silindi");
        kontrol(sistem.fiyataGoreSirala().length==2,"Otel BST den silindi");

        //7. Silme islemiini geri alma
        kontrol(sistem.sonIslemiGeriAl(),"Silme islemi geri alindi");
        kontrol(sistem.otelleriGetir().length==3 && sistem.fiyataGoreSirala().length==3,"Otel her iki veri yapısına geri eklendi");

        //8. Ekleme islemini geri alma
        Otel o4= sistem.otelEkle("Test Otel D","Izmir",1000);

        kontrol(sistem.sonIslemiGeriAl(),"Ekleme islemi geri alindi");
        kontrol(sistem.otelleriGetir().length==3 && sistem.fiyataGoreAra(1000,1000).length==0,
                "Eklenen otel her iki yapidan da silind");

        //9. Dosyadan yeniden yukleme
        OtelSistemi yeniSistem= new OtelSistemi();

        kontrol(yeniSistem.otelleriGetir().length==3,"Oteller dosyadan yeniden yuklendi");
        kontrol(yeniSistem.fiyataGoreSirala().length==3, "BST dosyadaki otellerle yeniden olusturuldu");
        kontrol(yeniSistem.enPahali().getFiyat()==9000,"Guncellenen fiyat dosyada korundu");

        //10. Olmayan ID testi
        kontrol(!sistem.otelGuncelle(9999,"Olmayan otel" ,"Ankara",3000),"Olmayan ID reddedildi");
        System.out.println("\n Tum entegrasyon Testleri Basarili");
    }
}
