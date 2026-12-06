package model;

import exception.GecersizDegerException;

import java.util.Locale;

/**
 * Serviste stokta tutulan bir yedek parçayı temsil eder.
 * <p>
 * Her parçanın kullanıcı tarafından verilen tekil bir kodu vardır (örn. "P001").
 * Stok adedi minimum stok seviyesine indiğinde parça "kritik" sayılır.
 * Stoktan düşme işlemi StokYonetimi sınıfında yapılır; bu sınıfın setter'ı
 * stoğun negatife düşmesini ek bir güvenlik katmanı olarak engeller.
 * <p>
 * Tüm alanlar setter'lar üzerinden atanır; kurala aykırı bir değerde
 * {@link GecersizDegerException} fırlatılır.
 */
public class Parca implements Kayitli {

    /** Minimum stok belirtilmediğinde kullanılan varsayılan kritik seviye. */
    public static final short VARSAYILAN_MIN_STOK = 5;

    /** Dosya satırındaki alan sayısı (parcaKodu;ad;fiyat;stokAdedi;minStok). */
    private static final int DOSYA_ALAN_SAYISI = 5;

    /** Parçanın tekil kodu (örn. "P001"). Oluşturulduktan sonra değişmez. */
    private final String parcaKodu;

    /** Parçanın adı (örn. "Fren Balatası"). */
    private String ad;

    /** Parçanın birim fiyatı (TL). */
    private double fiyat;

    /** Stoktaki adet. */
    private int stokAdedi;

    /** Kritik stok seviyesi; stok bu değere inince uyarı verilir. */
    private short minStok;

    // ---------- Yapıcılar ----------

    /**
     * Minimum stok belirtilmeden yeni bir parça oluşturur;
     * {@link #VARSAYILAN_MIN_STOK} kullanılır.
     * Beş parametreli yapıcıyı {@code this(...)} ile çağırır.
     *
     * @param parcaKodu parçanın tekil kodu (örn. "P001")
     * @param ad        parçanın adı
     * @param fiyat     birim fiyatı (TL, 0'dan büyük)
     * @param stokAdedi stoktaki adet (0 veya daha büyük)
     */
    public Parca(String parcaKodu, String ad, double fiyat, int stokAdedi) {
        this(parcaKodu, ad, fiyat, stokAdedi, VARSAYILAN_MIN_STOK);
    }

    /**
     * Yeni bir parça oluşturur. Parça kodu büyük harfe çevrilip boşlukları
     * temizlenerek kaydedilir; diğer alanlar setter'lar üzerinden atanır.
     * Dosyadan yükleme sırasında da bu yapıcı kullanılır.
     *
     * @param parcaKodu parçanın tekil kodu (örn. "P001")
     * @param ad        parçanın adı
     * @param fiyat     birim fiyatı (TL, 0'dan büyük)
     * @param stokAdedi stoktaki adet (0 veya daha büyük)
     * @param minStok   kritik stok seviyesi (0 veya daha büyük)
     * @throws GecersizDegerException kod veya diğer alanlardan biri geçersizse
     */
    public Parca(String parcaKodu, String ad, double fiyat, int stokAdedi, short minStok) {
        if (parcaKodu == null || parcaKodu.trim().isEmpty()) {
            throw new GecersizDegerException("Parça kodu boş olamaz");
        }
        this.parcaKodu = parcaKodu.trim().toUpperCase(Locale.ROOT);
        setAd(ad);
        setFiyat(fiyat);
        setStokAdedi(stokAdedi);
        setMinStok(minStok);
    }

    /**
     * Dosyadaki tek bir satırdan parça nesnesi oluşturur.
     * {@link #dosyaSatiri()} metodunun tersidir.
     * <p>
     * Örnek satır: {@code P001;Fren Balatası;750.0;12;5}
     *
     * @param satir ';' ile ayrılmış parça satırı
     * @return satırdan oluşturulan parça
     * @throws GecersizDegerException satır biçimi veya içindeki değerler geçersizse
     */
    public static Parca satirdanOlustur(String satir) {
        if (satir == null) {
            throw new GecersizDegerException("Parça satırı boş olamaz");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != DOSYA_ALAN_SAYISI) {
            throw new GecersizDegerException("Hatalı parça satırı (" + parcalar.length
                    + " alan var, " + DOSYA_ALAN_SAYISI + " olmalı): " + satir);
        }
        double fiyatDegeri;
        int stok;
        short min;
        try {
            fiyatDegeri = Double.parseDouble(parcalar[2]);
            stok = Integer.parseInt(parcalar[3]);
            min = Short.parseShort(parcalar[4]);
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("Hatalı sayısal değer içeren parça satırı: " + satir);
        }
        return new Parca(parcalar[0], parcalar[1], fiyatDegeri, stok, min);
    }

    // ---------- Getter metotları ----------

    /** @return parçanın kodu (örn. "P001") */
    public String getParcaKodu() {
        return parcaKodu;
    }

    /** @return parçanın adı */
    public String getAd() {
        return ad;
    }

    /** @return birim fiyatı (TL) */
    public double getFiyat() {
        return fiyat;
    }

    /** @return stoktaki adet */
    public int getStokAdedi() {
        return stokAdedi;
    }

    /** @return kritik stok seviyesi */
    public short getMinStok() {
        return minStok;
    }

    // ---------- Setter metotları (parcaKodu final olduğu için setter'ı yok) ----------

    /**
     * Parçanın adını atar; kenar boşlukları temizlenir.
     *
     * @param ad parçanın adı
     * @throws GecersizDegerException ad null veya boşsa
     */
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Parça adı boş olamaz");
        }
        this.ad = ad.trim();
    }

    /**
     * Parçanın birim fiyatını atar.
     *
     * @param fiyat birim fiyatı (TL, 0'dan büyük)
     * @throws GecersizDegerException fiyat 0 veya negatifse
     */
    public void setFiyat(double fiyat) {
        if (fiyat <= 0) {
            throw new GecersizDegerException("Parça fiyatı 0'dan büyük olmalı: " + fiyat);
        }
        this.fiyat = fiyat;
    }

    /**
     * Stok adedini atar. Stoğun negatife düşmesini engeller.
     *
     * @param stokAdedi stoktaki adet (0 veya daha büyük)
     * @throws GecersizDegerException adet negatifse
     */
    public void setStokAdedi(int stokAdedi) {
        if (stokAdedi < 0) {
            throw new GecersizDegerException("Stok adedi negatif olamaz: " + stokAdedi);
        }
        this.stokAdedi = stokAdedi;
    }

    /**
     * Kritik stok seviyesini atar.
     *
     * @param minStok kritik stok seviyesi (0 veya daha büyük)
     * @throws GecersizDegerException değer negatifse
     */
    public void setMinStok(short minStok) {
        if (minStok < 0) {
            throw new GecersizDegerException("Minimum stok negatif olamaz: " + minStok);
        }
        this.minStok = minStok;
    }

    // ---------- Diğer metotlar ----------

    /**
     * Stok adedinin kritik seviyeye inip inmediğini kontrol eder.
     *
     * @return stok adedi minimum stok seviyesine eşit veya altındaysa true
     */
    public boolean kritikSeviyedeMi() {
        return stokAdedi <= minStok;
    }

    // ---------- Kayitli arayüzü ----------

    /**
     * @return parçanın tekil anahtarı olan parça kodu
     */
    @Override
    public String getAnahtar() {
        return parcaKodu;
    }

    /**
     * Parçayı dosyaya yazılacak tek satıra çevirir.
     * Örnek: {@code P001;Fren Balatası;750.0;12;5}
     *
     * @return alanları ';' ile ayrılmış satır
     */
    @Override
    public String dosyaSatiri() {
        return parcaKodu + ";" + ad + ";" + fiyat + ";" + stokAdedi + ";" + minStok;
    }

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "P001 - Fren Balatası (stok: 12)")
     */
    @Override
    public String kisaOzet() {
        return parcaKodu + " - " + ad + " (stok: " + stokAdedi + ")";
    }

    /**
     * @return parçanın tüm bilgilerini içeren okunaklı metin; kritik seviyedeyse uyarı eklenir
     */
    @Override
    public String toString() {
        return "Parca[" + parcaKodu + ", " + ad
                + ", fiyat: " + fiyat + " TL"
                + ", stok: " + stokAdedi + " (min: " + minStok + ")"
                + (kritikSeviyedeMi() ? ", KRİTİK STOK" : "") + "]";
    }
}