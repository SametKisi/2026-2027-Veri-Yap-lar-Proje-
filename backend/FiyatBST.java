package backend;

import java.util.ArrayList;
import java.util.List;

public class FiyatBST {

    private TreeNode kok; // Agacin en tepesindeki kök dügümdür.

    public FiyatBST() {
        this.kok = null; // ilk basta agac bos
    }
    //Esra Kesip tarafindan eklendi 06/12/2026
    //Once fiyatları, fiyatlar esitse ID' leri karsilastir
    private  int karsilastir(Otel a,Otel b){
        int sonuc=Double.compare(a.getFiyat(),b.getFiyat());

        if (sonuc==0){
            return Integer.compare(a.getId(),b.getId());
        }
        return sonuc;
    }

    // 1-Ekleme
    public void ekle(Otel otel) {
        kok = ekleRekursif(kok, otel);
    }

    //Esra Kesip tarafindan gucenllendi 06/12/2026
    //Esit fiyatli otellerin ID' ye göre yerleştirilmesi saglandi
    //Ayni fiyat ve ID' ye sahip kayitlarim tekrar eklenmesi onlendi
    private TreeNode ekleRekursif(TreeNode current, Otel otel){

        if (current== null){
            return new TreeNode(otel);
        }

        int sonuc= karsilastir(otel, current.otel);

        if (sonuc<0){
            current.left=ekleRekursif(current.left, otel);
        }
        else if (sonuc>0){
            current.right= ekleRekursif(current.right,otel);
        }

        return current;
    }

    //Esra Kesip tarafindan eklendi 06/12/2026
    //Belirtilen veya istenilen oteli BST den siler
    public void sil(Otel otel){
        kok=silRekursif(kok, otel);
    }

    //Silme isleminin 3 farkli durumunu yönetir
    private TreeNode silRekursif(TreeNode current, Otel otel){

        //Agac bossa veya otel bulunamadıysa
        if (current==null){
            return null;
        }

        //Once fiyat, esitlik durumunda ID karsılastirilir
        int sonuc= karsilastir(otel, current.otel);
        if (sonuc<0){
            current.left=silRekursif(current.left, otel);
        }
        else if (sonuc>0){
            current.right=silRekursif(current.right,otel);
        }
        else {
            //Durum1: Cocuksuz dugum
            if (current.left==null && current.right== null){
                return null;
            }

            //Durum2: Tek cocuklu dugum
            if (current.left==null){
                return current.right;
            }

            if (current.right==null){
                return current.left;
            }

            //Durum3: 2 cocuklu dugum
            TreeNode halef= minimumDugum(current.right);

            current.otel= halef.otel;
            current.right= silRekursif(current.right, halef.otel);

        }
        return current;
    }

    //Sag alt agacin en kucuk dugumunu bulur.
    private  TreeNode minimumDugum(TreeNode dugum){

        while (dugum.left !=null){
            dugum= dugum.left;
        }
        return  dugum;
    }

    //Esra Kesip tarafından güncellendi 06/12/2026
    // Otelleri fiyatlarina göre siralayarak liste halinde dondurur.
    public List<Otel> fiyataGoreSirala(){
        List<Otel> liste= new ArrayList<>();
        inOrder(kok,liste);
        return liste;
    }

    //In-Order traversal: sol-kok-sag
    private void inOrder(TreeNode dugum, List<Otel> liste){

        if (dugum !=null){
            inOrder(dugum.left, liste);
            liste.add(dugum.otel);  //+++++Eskiden System.out.println() kullanıyorduk. Şimdi liste.add() kullanarak otelleri bir listede topluyoruz ve bu listeyi döndürüyoruz.
            inOrder(dugum.right, liste);
        }
    }

    //Esra Kesip tarafından eklendi 06/12/26
    //Belirtilem fiyat aralıgındaki(2000-5000 ör) otelleri sırali olarak dondurur
    public List<Otel> fiyataGoreAra(double  min, double max){

        List<Otel> sonuc= new ArrayList<>();

        if (!Double.isFinite(min) || !Double.isFinite(max) || min>max) {
            return sonuc;
        }

        aralikAra(kok,min,max,sonuc);
        return sonuc;

    }

    //BST ozelligini kullanarak gereksiz dallari ziyaret etmez.
    private void aralikAra(TreeNode dugum, double min, double max, List<Otel> sonuc){

        if (dugum== null){
            return;
        }

        double fiyat= dugum.otel.getFiyat();

        if (fiyat>= min){
            aralikAra(dugum.left, min,max, sonuc);
        }

        if (fiyat>=min && fiyat<= max){
            sonuc.add(dugum.otel);
        }

        if (fiyat<=max){
            aralikAra(dugum.right, min, max,sonuc);
        }
    }

    // ++++koşullarda >= ve <= kullandık. Çünkü hem sınır fiyatlarını dahil etmek hem de aynı fiyatlı, farklı ID'li otelleri kaçırmamak istiyoruz.



    //Esra Kesip tarafından eklendi 06-12-26
    //BST nin en solundaki, en ucuz oteli döndürür
    public Otel enUcuz(){

        if (kok== null){
            return null;
        }
        return minimumDugum(kok).otel;
    }

    //Esra Kesip tarafindan eklendi 06-12-26
    //BST nin en sagindakş, en pahali oteli dondurur

    public Otel enPahali(){

        if (kok==null){
            return null;
        }

        TreeNode mevcut= kok;

        while (mevcut.right!= null){
            mevcut= mevcut.right;
        }

        return  mevcut.otel;

    }

    //Esra Kesip tarafindan guncellendi 06-12-26
    public void enPahaliOteliGoster(){

        Otel otel= enPahali();

        if (otel== null){
            System.out.println("Sistemde kayitli otel bulunmamaktadir");
            return;
        }

        System.out.println("En pahali otel: "+otel.getAd()+ "  Fiyat: "+otel.getFiyat()+"TL");
    }

    //Esra Kesip tarafindan eklendi 06-12-26
    //Agacin yuksekligini hesaplar
    public int yukseklik(){

        return  yukseklikHesapla(kok);
    }
    private int yukseklikHesapla(TreeNode dugum){
        if (dugum==null){
            return 0;
        }

        int sol= yukseklikHesapla(dugum.left);
        int sag= yukseklikHesapla(dugum.right);

        return 1+Math.max(sol, sag);
    }
    //+++++++Burada yüksekliği düğüm seviyelerinin sayısı olarak tanımladık. Boş ağacın yüksekliği 0, tek düğümlü ağacın yüksekliği 1 olacak.
}
//+++++Burada daha önce silme algoritması için yazdığımız minimumDugum() metodunu tekrar kullandık. Aynı işi yapan kodu yeniden yazmamıza gerek yok.
