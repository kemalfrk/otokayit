package service;

import exception.GecersizDegerException;
import model.Arac;
import model.ElektrikliOtomobil;
import model.HafifTicari;
import model.IsEmri;
import model.Otomobil;
import model.Parca;
import model.Usta;
import util.Hesaplayici;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RaporServisi {

    private final Depo<IsEmri> isEmirleri;
    private final Depo<Arac> araclar;
    private final Depo<Usta> ustalar;
    private final Depo<Parca> parcalar;

    public RaporServisi(Depo<IsEmri> isEmirleri, Depo<Arac> araclar,
                        Depo<Usta> ustalar, Depo<Parca> parcalar) {
        if (isEmirleri == null || araclar == null || ustalar == null || parcalar == null) {
            throw new GecersizDegerException("Rapor servisi için depolar boş olamaz");
        }
        this.isEmirleri = isEmirleri;
        this.araclar = araclar;
        this.ustalar = ustalar;
        this.parcalar = parcalar;
    }

    // 1. İki kriterli sıralama: önce genel toplam (büyükten küçüğe), eşitse numara (küçükten büyüğe)
    public List<IsEmri> isEmirleriTutaraGore() {
        return isEmirleri.sirali(new Comparator<IsEmri>() {
            @Override
            public int compare(IsEmri a, IsEmri b) {
                // 1. kriter: tutar, büyükten küçüğe
                int sonuc = Double.compare(b.genelToplam(), a.genelToplam());
                if (sonuc != 0) {
                    return sonuc;
                }
                // 2. kriter: tutarlar eşitse numara, küçükten büyüğe
                return a.getIsEmriNo().compareTo(b.getIsEmriNo());
            }
        });
    }

    // 2. Belirli bir günde açılmış ve tamamlanmış/teslim edilmiş iş emirlerinin genel toplamı
    public double gunlukCiro(LocalDate gun) {
        if (gun == null) {
            throw new GecersizDegerException("Gün boş olamaz");
        }
        double toplam = 0;
        for (IsEmri e : isEmirleri.tumu()) {
            if (e.getAcilisTarihi().equals(gun) && e.getDurum() >= IsEmri.TAMAMLANDI) {
                toplam += e.genelToplam();
            }
        }
        return toplam;
    }

    // 3. Usta iş yükü: satır = usta, sütun = durum, hücre = o durumdaki iş emri sayısı
    public int[][] ustaIsYuku() {
        List<Usta> ustaListesi = ustalar.tumu();
        int[][] tablo = new int[ustaListesi.size()][IsEmri.DURUMLAR.length];

        for (IsEmri e : isEmirleri.tumu()) {
            // 1. Bu iş emrinin ustası listede kaçıncı sırada?
            int satir = -1;
            for (int i = 0; i < ustaListesi.size(); i++) {
                if (ustaListesi.get(i).getUstaNo().equals(e.getUstaNo())) {
                    satir = i;
                    break;
                }
            }
            // 2. Usta bulunduysa, o ustanın o durumdaki sayısını 1 artır
            if (satir != -1) {
                tablo[satir][e.getDurum()]++;
            }
        }
        return tablo;
    }

    // 4. Araç tiplerinin sayısı (instanceof ile)
    public int[] aracTipiDagilimi() {
        int[] sayilar = new int[3];   // [0] Otomobil, [1] Elektrikli, [2] Ticari
        for (Arac a : araclar.tumu()) {
            if (a instanceof ElektrikliOtomobil) {      // ÖNCE alt sınıf!
                sayilar[1]++;
            } else if (a instanceof Otomobil) {
                sayilar[0]++;
            } else if (a instanceof HafifTicari) {
                sayilar[2]++;
            }
        }
        return sayilar;
    }

    // 5. Stoğu kritik seviyede olan parçalar
    public List<Parca> kritikStokluParcalar() {
        List<Parca> kritikler = new ArrayList<>();   // 1. boş liste
        for (Parca p : parcalar.tumu()) {            // 2. her parçayı gez
            if (p.kritikSeviyedeMi()) {              // 3. kritik mi?
                kritikler.add(p);                    //    evetse ekle
            }
        }
        return kritikler;                            // 4. listeyi döndür
    }

    // 6. En yüksek tutarlı iş emri (Hesaplayici.enBuyuk ile)
    public IsEmri enYuksekTutarliIsEmri() {
        if (isEmirleri.boyut() == 0) {
            throw new GecersizDegerException("Henüz kayıtlı iş emri yok");
        }
        return Hesaplayici.enBuyuk(isEmirleri.tumu(), new Comparator<IsEmri>() {
            @Override
            public int compare(IsEmri a, IsEmri b) {
                return Double.compare(a.genelToplam(), b.genelToplam());
            }
        });
    }
}