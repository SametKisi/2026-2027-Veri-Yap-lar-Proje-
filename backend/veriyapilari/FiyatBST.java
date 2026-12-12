package backend.veriyapilari;

import backend.model.Otel;

public class FiyatBST {

    private TreeNode kok;

    public FiyatBST() {
        this.kok = null;
    }

    // Önce fiyatları, fiyatlar eşitse ID değerlerini karşılaştırır.
    private int karsilastir(Otel a, Otel b) {
        int sonuc = Double.compare(a.getFiyat(), b.getFiyat());
        if (sonuc == 0) {
            return Integer.compare(a.getId(), b.getId());
        }
        return sonuc;
    }

    public void ekle(Otel otel) {
        if (otel == null) {
            return;
        }
        kok = ekleRekursif(kok, otel);
    }

    private TreeNode ekleRekursif(TreeNode current, Otel otel) {
        if (current == null) {
            return new TreeNode(otel);
        }

        int sonuc = karsilastir(otel, current.otel);

        if (sonuc < 0) {
            current.left = ekleRekursif(current.left, otel);
        } else if (sonuc > 0) {
            current.right = ekleRekursif(current.right, otel);
        }
        return current;
    }

    public void sil(Otel otel) {
        if (otel == null) {
            return;
        }
        kok = silRekursif(kok, otel);
    }

    private TreeNode silRekursif(TreeNode current, Otel otel) {
        if (current == null) {
            return null;
        }

        int sonuc = karsilastir(otel, current.otel);

        if (sonuc < 0) {
            current.left = silRekursif(current.left, otel);
        } else if (sonuc > 0) {
            current.right = silRekursif(current.right, otel);
        } else {
            // Durum 1: Çocuksuz düğüm
            if (current.left == null && current.right == null) {
                return null;
            }
            // Durum 2: Tek çocuklu düğüm
            if (current.left == null) {
                return current.right;
            }
            if (current.right == null) {
                return current.left;
            }
            // Durum 3: İki çocuklu düğüm (sağ alt ağacın en küçüğü ile değiştir)
            TreeNode halef = minimumDugum(current.right);
            current.otel = halef.otel;
            current.right = silRekursif(current.right, halef.otel);
        }
        return current;
    }

    private TreeNode minimumDugum(TreeNode dugum) {
        while (dugum.left != null) {
            dugum = dugum.left;
        }
        return dugum;
    }

    // Artan fiyat sırasına göre döndürür (In-Order: Sol - Kök - Sağ).
    public Otel[] fiyataGoreSirala() {
        Otel[] dizi = new Otel[getElemanSayisi()];
        int[] index = { 0 };
        inOrder(kok, dizi, index);
        return dizi;
    }

    private void inOrder(TreeNode dugum, Otel[] dizi, int[] index) {
        if (dugum != null) {
            inOrder(dugum.left, dizi, index);
            dizi[index[0]++] = dugum.otel;
            inOrder(dugum.right, dizi, index);
        }
    }

    // Azalan fiyat sırasına göre döndürür (Ters In-Order: Sağ - Kök - Sol).
    public Otel[] fiyataGoreAzalanSirala() {
        Otel[] dizi = new Otel[getElemanSayisi()];
        int[] index = { 0 };
        tersInOrder(kok, dizi, index);
        return dizi;
    }

    private void tersInOrder(TreeNode dugum, Otel[] dizi, int[] index) {
        if (dugum != null) {
            tersInOrder(dugum.right, dizi, index);
            dizi[index[0]++] = dugum.otel;
            tersInOrder(dugum.left, dizi, index);
        }
    }

    // Belirtilen [min, max] fiyat aralığındaki otelleri sıralı döndürür.
    public Otel[] fiyataGoreAra(double min, double max) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max || kok == null) {
            return new Otel[0];
        }
        Otel[] gecici = new Otel[getElemanSayisi()];
        int[] adet = { 0 };
        aralikAra(kok, min, max, gecici, adet);

        Otel[] sonuc = new Otel[adet[0]];
        System.arraycopy(gecici, 0, sonuc, 0, adet[0]);
        return sonuc;
    }

    private void aralikAra(TreeNode dugum, double min, double max, Otel[] gecici, int[] adet) {
        if (dugum == null) {
            return;
        }

        double fiyat = dugum.otel.getFiyat();

        if (fiyat >= min) {
            aralikAra(dugum.left, min, max, gecici, adet);
        }
        if (fiyat >= min && fiyat <= max) {
            gecici[adet[0]++] = dugum.otel;
        }
        if (fiyat <= max) {
            aralikAra(dugum.right, min, max, gecici, adet);
        }
    }

    public Otel enUcuz() {
        if (kok == null) {
            return null;
        }
        return minimumDugum(kok).otel;
    }

    public Otel enPahali() {
        if (kok == null) {
            return null;
        }
        TreeNode mevcut = kok;
        while (mevcut.right != null) {
            mevcut = mevcut.right;
        }
        return mevcut.otel;
    }

    public void enPahaliOteliGoster() {
        Otel otel = enPahali();
        if (otel == null) {
            System.out.println("Sistemde kayıtlı otel bulunmamaktadır.");
            return;
        }
        System.out.println("En pahalı otel: " + otel.getAd() + " | Fiyat: " + otel.getFiyat() + " TL");
    }

    public int yukseklik() {
        return yukseklikHesapla(kok);
    }

    private int yukseklikHesapla(TreeNode dugum) {
        if (dugum == null) {
            return 0;
        }
        return 1 + Math.max(yukseklikHesapla(dugum.left), yukseklikHesapla(dugum.right));
    }

    public int getElemanSayisi() {
        return elemanSay(kok);
    }

    private int elemanSay(TreeNode dugum) {
        if (dugum == null) {
            return 0;
        }
        return 1 + elemanSay(dugum.left) + elemanSay(dugum.right);
    }

    public boolean bosMu() {
        return kok == null;
    }

    public void temizle() {
        kok = null;
    }

    public TreeNode getKok() {
        return kok;
    }
}