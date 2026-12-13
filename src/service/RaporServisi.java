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

/**
 * Depolardaki verilerden yönetim raporları üreten servis sınıfı.
 * <p>
 * Kendi verisini tutmaz; yapıcıda aldığı depolar üzerinden çalışır. Böylece
 * depolara eklenen her yeni kayıt, raporlarda kendiliğinden görünür.
 * <p>
 * Üretilen raporlar:
 * <ul>
 *   <li>İş emirlerinin tutara göre sıralanmış listesi (iki kriterli Comparator)</li>
 *   <li>Günlük ciro ({@link LocalDate} ile)</li>
 *   <li>Usta iş yükü tablosu (iki boyutlu dizi)</li>
 *   <li>Araç tipi dağılımı ({@code instanceof} ile)</li>
 *   <li>Kritik stoktaki parçalar</li>
 *   <li>En yüksek tutarlı iş emri (generic {@link Hesaplayici#enBuyuk})</li>
 * </ul>
 */
public class RaporServisi {

    /** Raporlanacak iş emirleri. */
    private final Depo<IsEmri> isEmirleri;

    /** Raporlanacak araçlar. */
    private final Depo<Arac> araclar;

    /** Raporlanacak ustalar. */
    private final Depo<Usta> ustalar;

    /** Raporlanacak parçalar. */
    private final Depo<Parca> parcalar;

    /**
     * Rapor servisini, raporlanacak depolarla oluşturur.
     *
     * @param isEmirleri iş emri deposu
     * @param araclar    araç deposu
     * @param ustalar    usta deposu
     * @param parcalar   parça deposu
     * @throws GecersizDegerException depolardan herhangi biri null ise
     */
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

    /**
     * İş emirlerini iki kritere göre sıralar:
     * <ol>
     *   <li>Genel toplam, büyükten küçüğe</li>
     *   <li>Genel toplamlar eşitse iş emri numarası, küçükten büyüğe</li>
     * </ol>
     * Örnek: IE001 (1200), IE002 (3600), IE003 (1200) → IE002, IE001, IE003.
     * <p>
     * Büyükten küçüğe sıralamak için {@code Double.compare(b, a)} yazılır;
     * argümanların yeri değişince karşılaştırmanın işareti ters döner.
     * Sıralama kuralı anonim bir {@link Comparator} sınıfıyla verilir.
     *
     * @return sıralanmış iş emri listesi (depo sırası değişmez)
     */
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

    /**
     * Verilen günde açılmış ve tamamlanmış ya da teslim edilmiş iş emirlerinin
     * genel toplamlarını (KDV dahil) toplar.
     * <p>
     * Açık veya işlemdeki işler sayılmaz, çünkü tutarları henüz kesinleşmemiştir.
     * Tarihler {@code ==} ile değil {@code equals} ile karşılaştırılır;
     * {@code LocalDate} bir nesnedir ve {@code ==} yalnızca aynı nesne olup
     * olmadığına bakar.
     *
     * @param gun cirosu hesaplanacak gün
     * @return o günün cirosu (TL)
     * @throws GecersizDegerException gün null ise
     */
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

    /**
     * Her ustanın hangi durumda kaç iş emri olduğunu iki boyutlu bir tabloda verir.
     * <p>
     * Satırlar ustalardır ({@code ustalar.tumu()} sırasıyla), sütunlar
     * {@link IsEmri#DURUMLAR} dizisindeki durumlardır. Örneğin
     * {@code tablo[0][1] = 2}: ilk ustanın "İşlemde" durumunda 2 işi var.
     * <p>
     * Depoda olmayan bir ustaya ait iş emirleri tabloya eklenmez.
     *
     * @return {@code [usta sayısı][durum sayısı]} boyutlu iş yükü tablosu
     */
    public int[][] ustaIsYuku() {
        List<Usta> ustaListesi = ustalar.tumu();
        int[][] tablo = new int[ustaListesi.size()][IsEmri.DURUMLAR.length];

        for (IsEmri e : isEmirleri.tumu()) {
            // Bu iş emrinin ustası listede kaçıncı sırada? (-1: bulunamadı)
            int satir = -1;
            for (int i = 0; i < ustaListesi.size(); i++) {
                if (ustaListesi.get(i).getUstaNo().equals(e.getUstaNo())) {
                    satir = i;
                    break;
                }
            }
            // Usta bulunduysa, o ustanın o durumdaki sayısını 1 artır
            if (satir != -1) {
                tablo[satir][e.getDurum()]++;
            }
        }
        return tablo;
    }

    /**
     * Depodaki araçların tiplerine göre sayısını verir.
     * <p>
     * {@code instanceof} kontrolünde sıra önemlidir: ElektrikliOtomobil,
     * Otomobil'den türediği için bir elektrikli araç için
     * {@code instanceof Otomobil} de true döner. Bu yüzden önce en alt
     * sınıf ({@link ElektrikliOtomobil}) kontrol edilir; aksi hâlde
     * elektrikli araçlar otomobil olarak sayılırdı.
     *
     * @return üç elemanlı dizi: [0] Otomobil, [1] ElektrikliOtomobil, [2] HafifTicari
     */
    public int[] aracTipiDagilimi() {
        int[] sayilar = new int[3];
        for (Arac a : araclar.tumu()) {
            if (a instanceof ElektrikliOtomobil) {      // önce alt sınıf
                sayilar[1]++;
            } else if (a instanceof Otomobil) {
                sayilar[0]++;
            } else if (a instanceof HafifTicari) {
                sayilar[2]++;
            }
        }
        return sayilar;
    }

    /**
     * Stoğu minimum seviyeye ulaşmış veya altına düşmüş parçaları listeler
     * ({@link Parca#kritikSeviyedeMi()}).
     * <p>
     * Kritik parça yoksa null değil boş liste döner; böylece çağıranın
     * null kontrolü yapmasına gerek kalmaz.
     *
     * @return kritik stoktaki parçalar
     */
    public List<Parca> kritikStokluParcalar() {
        List<Parca> kritikler = new ArrayList<>();
        for (Parca p : parcalar.tumu()) {
            if (p.kritikSeviyedeMi()) {
                kritikler.add(p);
            }
        }
        return kritikler;
    }

    /**
     * Genel toplamı en yüksek olan iş emrini bulur.
     * <p>
     * Generic {@link Hesaplayici#enBuyuk} metodu kullanılır; "en büyük"ün
     * genel toplama göre belirleneceğini anonim bir {@link Comparator} söyler.
     * Burada sıralama yapılmadığı için karşılaştırma normal yönde
     * ({@code Double.compare(a, b)}) yazılır.
     *
     * @return en yüksek tutarlı iş emri
     * @throws GecersizDegerException hiç iş emri yoksa
     */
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