package util;

import exception.GecersizDegerException;
import model.Arac;

import java.util.Comparator;
import java.util.List;

/**
 * Servisteki hesaplamaları (işçilik süresi ve ücreti, KDV, indirim, toplam)
 * tek bir yerde toplayan yardımcı sınıf.
 * <p>
 * {@code final}'dır, yani kalıtılamaz; yapıcısı {@code private}'tır, yani
 * nesnesi oluşturulamaz. Tüm üyeler {@code static}'tir ve sınıf adıyla
 * çağrılır: {@code Hesaplayici.kdvHesapla(1000)}.
 * <p>
 * Standart işçilik süreleri, araç tipi × iş türü boyutlarında iki boyutlu bir
 * dizide tutulur ve sınıf belleğe ilk yüklendiğinde static blokta doldurulur.
 */
public final class Hesaplayici {

    // ---------- Sabitler ----------

    /** KDV oranı (%20). Oran değişirse yalnızca burası değiştirilir. */
    public static final double KDV_ORANI = 0.20;

    /** Tablonun satırları: araç tip kodları. Sıra, {@link #STANDART_SURELER} satır sırasıdır. */
    public static final String[] ARAC_TIPLERI = {"OTO", "EV", "TICARI"};

    /** Tablonun sütunları: iş türleri. İndeksler iş türü kodu olarak kullanılır (0-3). */
    public static final String[] IS_TURLERI = {"Periyodik Bakım", "Fren", "Motor", "Elektrik"};

    /**
     * Standart işçilik süreleri (saat): {@code [araç tipi][iş türü]}.
     * <pre>
     *            Bakım  Fren  Motor  Elektrik
     * OTO     →   1.5   2.0    6.0     1.0
     * EV      →   1.0   2.0    3.0     2.5
     * TICARI  →   2.0   2.5    7.0     1.5
     * </pre>
     * Elektrikli araçta motor işi kısa, elektrik işi uzundur (batarya sistemi);
     * ticari araçta işler genel olarak daha uzun sürer.
     */
    private static final double[][] STANDART_SURELER;

    /*
     * Static blok: sınıf belleğe ilk yüklendiğinde bir kez çalışır ve
     * final olan STANDART_SURELER dizisini iç içe döngüyle doldurur.
     */
    static {
        STANDART_SURELER = new double[ARAC_TIPLERI.length][IS_TURLERI.length];
        //                 Bakım  Fren  Motor Elektrik
        double[] oto    = {1.5,  2.0,  6.0,  1.0};
        double[] ev     = {1.0,  2.0,  3.0,  2.5};
        double[] ticari = {2.0,  2.5,  7.0,  1.5};
        double[][] kaynak = {oto, ev, ticari};

        for (int i = 0; i < kaynak.length; i++) {
            for (int j = 0; j < kaynak[i].length; j++) {
                STANDART_SURELER[i][j] = kaynak[i][j];
            }
        }
    }

    /** Nesne oluşturulmasını engeller; sınıf yalnızca static üyelerle kullanılır. */
    private Hesaplayici() {
    }

    // ---------- Tablo işlemleri ----------

    /**
     * Aracın tip kodunu tablodaki satır numarasına çevirir.
     * <p>
     * Örnek: OTO → 0, EV → 1, TICARI → 2.
     *
     * @param arac satırı bulunacak araç
     * @return tablodaki satır indeksi
     * @throws GecersizDegerException araç tipi tabloda yoksa
     */
    private static int aracTipiIndeksi(Arac arac) {
        for (int i = 0; i < ARAC_TIPLERI.length; i++) {
            if (ARAC_TIPLERI[i].equals(arac.aracTipi())) {
                return i;
            }
        }
        throw new GecersizDegerException("Tabloda olmayan araç tipi: " + arac.aracTipi());
    }

    /**
     * Verilen araç ve iş türü için tablodaki standart süreyi döndürür.
     * <p>
     * Örnek: Tesla (EV → satır 1), Fren (sütun 1) → {@code STANDART_SURELER[1][1]} = 2.0 saat.
     *
     * @param arac   işin yapılacağı araç
     * @param isTuru iş türü kodu ({@link #IS_TURLERI} indeksi, 0-3)
     * @return standart süre (saat)
     * @throws GecersizDegerException araç null ise veya iş türü tabloda yoksa
     */
    public static double standartSure(Arac arac, int isTuru) {
        if (arac == null) {
            throw new GecersizDegerException("Araç boş olamaz");
        }
        if (isTuru < 0 || isTuru >= IS_TURLERI.length) {
            throw new GecersizDegerException("Geçersiz iş türü: " + isTuru);
        }
        int satir = aracTipiIndeksi(arac);
        return STANDART_SURELER[satir][isTuru];
    }

    /**
     * Tahmini işçilik ücretini hesaplar:
     * <pre>
     * standart süre × saatlik ücret × aracın işçilik katsayısı
     * </pre>
     * Örnek: Tesla, fren, 500 TL/saat → 2.0 × 500 × 1.25 = 1250 TL.
     * <p>
     * {@code arac.iscilikKatsayisi()} çağrısında aracın gerçek sınıfının
     * sürümü çalışır (dinamik bağlama): Otomobil 1.0, ElektrikliOtomobil 1.25,
     * HafifTicari 1.15.
     *
     * @param arac         işin yapılacağı araç
     * @param isTuru       iş türü kodu (0-3)
     * @param saatlikUcret ustanın saatlik ücreti (TL)
     * @return tahmini işçilik ücreti (TL)
     * @throws GecersizDegerException saatlik ücret pozitif değilse, araç veya iş türü geçersizse
     */
    public static double tahminiIscilikUcreti(Arac arac, int isTuru, double saatlikUcret) {
        if (saatlikUcret <= 0) {
            throw new GecersizDegerException("Saatlik ücret pozitif olmalı: " + saatlikUcret);
        }
        double sure = standartSure(arac, isTuru);
        return sure * saatlikUcret * arac.iscilikKatsayisi();
    }

    // ---------- KDV ve tutar işlemleri ----------

    /**
     * Tutarın KDV'sini hesaplar. Örnek: 1000 TL → 200 TL.
     *
     * @param tutar KDV hariç tutar
     * @return KDV tutarı
     * @throws GecersizDegerException tutar negatifse
     */
    public static double kdvHesapla(double tutar) {
        if (tutar < 0) {
            throw new GecersizDegerException("Tutar negatif olamaz: " + tutar);
        }
        return tutar * KDV_ORANI;
    }

    /**
     * Tutara KDV ekler. Örnek: 1000 TL → 1200 TL.
     * Negatif tutar kontrolünü {@link #kdvHesapla(double)} yapar.
     *
     * @param tutar KDV hariç tutar
     * @return KDV dahil tutar
     * @throws GecersizDegerException tutar negatifse
     */
    public static double kdvDahil(double tutar) {
        return tutar + kdvHesapla(tutar);
    }

    /**
     * Tutara yüzde indirim uygular. Örnek: 1000 TL, %10 → 900 TL.
     * <p>
     * {@code 100.0} ile bölünür; böylece işlem ondalıklı yapılır ve
     * tam sayı bölmesi ({@code 10 / 100 = 0}) tuzağına düşülmez.
     *
     * @param tutar indirim uygulanacak tutar
     * @param yuzde indirim yüzdesi (0-100)
     * @return indirimli tutar
     * @throws GecersizDegerException yüzde 0-100 arasında değilse
     */
    public static double indirimUygula(double tutar, int yuzde) {
        if (yuzde < 0 || yuzde > 100) {
            throw new GecersizDegerException("İndirim yüzdesi 0-100 arasında olmalı: " + yuzde);
        }
        return tutar - tutar * yuzde / 100.0;
    }

    // ---------- Süre biçimlendirme ----------

    /**
     * Dakika cinsinden süreyi "X saat Y dakika" biçiminde metne çevirir.
     * <p>
     * Saat, tam sayı bölmesiyle ({@code /}), artan dakika ise mod
     * operatörüyle ({@code %}) bulunur. Örnek: 150 dakika → 150 / 60 = 2 saat,
     * 150 % 60 = 30 dakika → "2 saat 30 dakika". Dakika 0 ise saat,
     * saat 0 ise dakika kısmı yazılmaz.
     *
     * @param dakika süre (dakika, 0 veya daha büyük)
     * @return okunaklı süre metni (örn. "2 saat 30 dakika", "45 dakika", "3 saat")
     * @throws GecersizDegerException dakika negatifse
     */
    public static String sureMetni(int dakika) {
        if (dakika < 0) {
            throw new GecersizDegerException("Süre negatif olamaz: " + dakika);
        }
        int saat = dakika / 60;
        int kalanDakika = dakika % 60;
        if (saat == 0) {
            return kalanDakika + " dakika";
        } else if (kalanDakika == 0) {
            return saat + " saat";
        } else {
            return saat + " saat " + kalanDakika + " dakika";
        }
    }

    /**
     * Bir işin standart süresini okunaklı metin olarak verir.
     * <p>
     * Tablodaki süre ondalıklı saattir (örn. 1.5); {@code (int)} ile yapılan
     * açık (explicit) tip dönüşümüyle dakikaya çevrilip {@link #sureMetni(int)}
     * ile biçimlendirilir. Örnek: Otomobil, periyodik bakım → 1.5 saat →
     * 90 dakika → "1 saat 30 dakika".
     *
     * @param arac   işin yapılacağı araç
     * @param isTuru iş türü kodu ({@link #IS_TURLERI} indeksi, 0-3)
     * @return standart süre metni
     * @throws GecersizDegerException araç null ise veya iş türü tabloda yoksa
     */
    public static String standartSureMetni(Arac arac, int isTuru) {
        int dakika = (int) Math.round(standartSure(arac, isTuru) * 60);
        return sureMetni(dakika);
    }

    /**
     * Değişken sayıda tutarı toplar (varargs).
     * <p>
     * Örnek: {@code toplam(100, 250.5, 49.5)} → 400.0.
     * Hiç argüman verilmezse 0.0 döner.
     *
     * @param tutarlar toplanacak tutarlar
     * @return tutarların toplamı
     */
    public static double toplam(double... tutarlar) {
        double toplam = 0;
        for (double tutar : tutarlar) {
            toplam += tutar;
        }
        return toplam;
    }

    // ---------- Generic metot ----------

    /**
     * Listedeki en büyük elemanı, verilen kurala göre bulur.
     * <p>
     * Generic bir metottur: {@code T} çağrıldığı yere göre belirlenir.
     * Aynı metot en pahalı iş emrini, en deneyimli ustayı veya stoğu en
     * fazla parçayı bulmak için kullanılabilir. Dönüş tipi {@code T}
     * olduğu için cast gerekmez.
     * <p>
     * "En büyük"ün neye göre belirleneceğini çağıran {@link Comparator}
     * ile verir. İlk eleman geçici en büyük kabul edilir, sonraki elemanlar
     * onunla karşılaştırılır.
     *
     * @param <T>            listedeki elemanların tipi
     * @param liste          aranacak liste
     * @param karsilastirici karşılaştırma kuralı
     * @return kurala göre en büyük eleman
     * @throws GecersizDegerException liste null/boşsa veya karşılaştırıcı null ise
     */
    public static <T> T enBuyuk(List<T> liste, Comparator<? super T> karsilastirici) {
        if (liste == null || liste.isEmpty()) {
            throw new GecersizDegerException("Liste boş olamaz");
        }
        if (karsilastirici == null) {
            throw new GecersizDegerException("Karşılaştırma kuralı boş olamaz");
        }

        T enIyi = liste.get(0);
        for (int i = 1; i < liste.size(); i++) {
            if (karsilastirici.compare(liste.get(i), enIyi) > 0) {
                enIyi = liste.get(i);
            }
        }
        return enIyi;
    }
}