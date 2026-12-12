package backend.veriyapilari;

import backend.model.Otel;
import java.util.ArrayList;
import java.util.List;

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
    public List<Otel> fiyataGoreSirala() {
        List<Otel> liste = new ArrayList<>();
        inOrder(kok, liste);
        return liste;
    }

    private void inOrder(TreeNode dugum, List<Otel> liste) {
        if (dugum != null) {
            inOrder(dugum.left, liste);
            liste.add(dugum.otel);
            inOrder(dugum.right, liste);
        }
    }

    // Azalan fiyat sırasına göre döndürür (Ters In-Order: Sağ - Kök - Sol).
    public List<Otel> fiyataGoreAzalanSirala() {
        List<Otel> liste = new ArrayList<>();
        tersInOrder(kok, liste);
        return liste;
    }

    private void tersInOrder(TreeNode dugum, List<Otel> liste) {
        if (dugum != null) {
            tersInOrder(dugum.right, liste);
            liste.add(dugum.otel);
            tersInOrder(dugum.left, liste);
        }
    }

    // Belirtilen [min, max] fiyat aralığındaki otelleri sıralı döndürür.
    public List<Otel> fiyataGoreAra(double min, double max) {
        List<Otel> sonuc = new ArrayList<>();
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            return sonuc;
        }
        aralikAra(kok, min, max, sonuc);
        return sonuc;
    }

    private void aralikAra(TreeNode dugum, double min, double max, List<Otel> sonuc) {
        if (dugum == null) {
            return;
        }

        double fiyat = dugum.otel.getFiyat();

        if (fiyat >= min) {
            aralikAra(dugum.left, min, max, sonuc);
        }
        if (fiyat >= min && fiyat <= max) {
            sonuc.add(dugum.otel);
        }
        if (fiyat <= max) {
            aralikAra(dugum.right, min, max, sonuc);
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