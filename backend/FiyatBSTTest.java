package backend;

import java.util.List;

//Esra Kesip tarafindan olusturuldu 06-12-26
//BST algoritmalarinin demo verileriyle test edilmesi
public class FiyatBSTTest {

    public static void main(String[] args) {

        FiyatBST bst= new FiyatBST();
        Otel[] oteller={
                new Otel(101,"Mövenpick Malatya","Malatya",5000.0),
                new Otel(102,"İbis Eskişehir","Eskişehir",2500.0),
                new Otel(103,"Pine Beach Belek","Antalya",7500.0),
                new Otel(104,"Hotel El Ruha","Şanlıurfa",1500.0),
                new Otel(105,"İbis İzmir Alsancak", "İzmir",3500.0),
                new Otel(106,"Hilton İstanbul Bosphorus","İstanbul",6000.0),
                new Otel(107,"Raffles İstanbul","İstanbul",15000.0),
                new Otel(108,"Park Dedeman Kastamonu","Kastamonu",2500.0),
                new Otel(109,"Tuğcan Otel ","Gaziantep",4000.0),
                new Otel(110,"Hilton Garden Inn Yalova","Yalova",2000.0),
                new Otel(111,"Ankara HiltonSA","Ankara",5000.0),
                new Otel(112,"Mersin HiltonSA","Mersin",3000.0),
                new Otel(113,"Adana HiltonSA","Adana",4500.0),
                new Otel(114,"Swissotel Büyük Efes","İzmir",8000.0),
                new Otel(115,"Lonicera City Hotel","Antalya",1000.0)

        };

        //1. ekleme testi
        for (Otel otel : oteller){
            bst.ekle(otel);
        }

        //2. fiyata gore siralama testi
        System.out.println("\n ---Sıralı Oteller----");

        for (Otel otel: bst.fiyataGoreSirala()){
            System.out.println(otel);
        }

        //3.Fiyat araligi testi
        System.out.println("\n----2000-5000 TL Arasi ----");

        List<Otel> bulunanlar= bst.fiyataGoreAra(2000,5000);

        for (Otel otel: bulunanlar){
            System.out.println(otel);
        }

        System.out.println("Bulunan Otel Sayisi: "+ bulunanlar.size());

        //4. En ucuz ve en pahali otel testi
        System.out.println("\n---En Ucuz Otel---");
        System.out.println(bst.enUcuz());

        System.out.println("\n---En Pahali Otel---");
        System.out.println(bst.enPahali());

        //5. Esit fiyatli otellerin Testi
        System.out.println("\n---2500 TL Olan Oteller----");

        for (Otel otel: bst.fiyataGoreAra(2500,2500)){
            System.out.println(otel);
        }

        //6. Agac yuksejlıgı testi
        System.out.println("\nAgac yuksekligi: "+bst.yukseklik());

        //7. Cocuksuz dugum Silme
        bst.sil(oteller[14]);

        System.out.println("\n Cocuksuz dugum silindi");
        System.out.println("Kalan otel sayisi: "+bst.fiyataGoreSirala().size());

        //8.Tek cocuklu dugum silme
        bst.sil(oteller[3]);

        System.out.println("\nTek cocuklu dugum silindi");
        System.out.println("Kalan otel sayısı: "+bst.fiyataGoreSirala().size());

        //9. Iki cocuklu kok dugumu silme
        bst.sil(oteller[0]);

        System.out.println("\nIki cocuklu kok dugum silindi");
        System.out.println("Kalan otel sayisi: "+bst.fiyataGoreSirala().size());

        //10. Silme sonrasi siralama
        System.out.println("\n---Silme Sonrası ----");

        for (Otel otel :bst.fiyataGoreSirala()){
            System.out.println(otel);
        }

        //11.Bos agac testi
        FiyatBST bosAgac= new FiyatBST();

        System.out.println("\n---Bos Agac Testi---");
        bosAgac.enPahaliOteliGoster();
        System.out.println("Yukseklik: "+bosAgac.yukseklik());
        System.out.println("En ucuz: "+bosAgac.enUcuz());
        System.out.println("En pahali: "+bosAgac.enPahali());
        System.out.println("Otel sayisi: "+ bosAgac.fiyataGoreSirala().size());
        System.out.println("Arama Sonucu: "+ bosAgac.fiyataGoreAra(2000,5000).size());

    }
}