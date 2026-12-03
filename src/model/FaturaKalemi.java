package model;

import exception.GecersizDegerException;

/**
 * Bir iş emrinin faturasındaki tek bir satırı (kalemi) temsil eden soyut sınıftır.
 * <p>
 * Faturada iki tür kalem bulunur: ustanın yaptığı işçilik ({@link IscilikKalemi})
 * ve kullanılan parça ({@link ParcaKalemi}). Açıklama, miktar, birim fiyat ve
 * KDV oranı her iki türde de ortak olduğu için bu sınıfta tutulur.
 * <p>
 * Tek başına bir "kalem" türü olmadığı için sınıf abstract tanımlanmıştır.
 * KDV hariç tutar her türde farklı hesaplandığından {@link #tutar()} alt
 * sınıflara bırakılmıştır. İş emri, kalemleri {@code List<FaturaKalemi>}
 * içinde tutar ve her birinde {@code tutar()} çağırır; çalışma anında
 * nesnenin kendi türüne ait hesap çalışır (çok biçimlilik).
 * <p>
 * Tüm alanlar setter'lar üzerinden atanır; kurala aykırı bir değerde
 * {@link GecersizDegerException} fırlatılır.
 */
public abstract class FaturaKalemi {

    /** Miktarın alabileceği en küçük değer. */
    private static final int MIN_MIKTAR = 1;

    /** Miktarın alabileceği en büyük değer. */
    private static final int MAKS_MIKTAR = 100;

    /** Kalemin faturada görünecek açıklaması (örn. "Yağ değişimi"). */
    private String aciklama;

    /** Kalemin adedi; 1-100 arasında olmalıdır. */
    private int miktar;

    /** Bir birimin KDV hariç fiyatı; işçilikte saatlik ücret, parçada adet fiyatı. */
    private double birimFiyat;

    /** Uygulanacak KDV oranı (örn. %20 için 0.20); 0-1 arasında olmalıdır. */
    private float kdvOrani;

    // ---------- Yapıcı ----------

    /**
     * Yeni bir fatura kalemi oluşturur. Alt sınıflar bu yapıcıyı
     * {@code super(...)} ile çağırır. Alanlar setter'lar üzerinden atanır,
     * böylece doğrulama kuralları yapıcıda da uygulanır.
     *
     * @param aciklama   kalemin açıklaması
     * @param miktar     adet (1-100)
     * @param birimFiyat birim fiyat (0'dan büyük)
     * @param kdvOrani   KDV oranı (0-1 arası, örn. 0.20)
     * @throws GecersizDegerException alanlardan biri kurala aykırıysa
     */
    public FaturaKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani) {
        setAciklama(aciklama);
        setMiktar(miktar);
        setBirimFiyat(birimFiyat);
        setKdvOrani(kdvOrani);
    }

    // ---------- Tutar hesabı ----------

    /**
     * Kalemin KDV hariç tutarını hesaplar. Hesap kalem türüne göre
     * değiştiği için her alt sınıf bu metodu kendisi yazar.
     *
     * @return KDV hariç tutar
     */
    public abstract double tutar();

    /**
     * Kalemin türünü tek harfle döndürür. Dosyaya yazarken ve okurken
     * kalemin hangi alt sınıfa ait olduğunu ayırt etmek için kullanılır.
     *
     * @return işçilik için {@code 'I'}, parça için {@code 'P'}
     */
    public abstract char kalemTipi();

    /**
     * KDV tutarını hesaplar. {@code tutar()} abstract olsa da burada
     * çağrılabilir; çalışma anında nesnenin ait olduğu alt sınıfın
     * {@code tutar()} metodu çalışır.
     *
     * @return KDV tutarı
     */
    public double kdvTutari() {
        return tutar() * kdvOrani;
    }

    /**
     * KDV dahil toplam tutarı döndürür.
     * <p>
     * Toplamın formülü her kalem için aynı olmalıdır. Alt sınıfların bu
     * hesabı değiştirip faturayı yanlış hesaplamasını önlemek için metot
     * {@code final} tanımlanmıştır.
     *
     * @return KDV dahil toplam tutar
     */
    public final double toplamTutar() {
        return tutar() + kdvTutari();
    }

    // ---------- Getter metotları ----------

    /** @return kalemin açıklaması */
    public String getAciklama() {
        return aciklama;
    }

    /** @return kalemin adedi */
    public int getMiktar() {
        return miktar;
    }

    /** @return KDV hariç birim fiyat */
    public double getBirimFiyat() {
        return birimFiyat;
    }

    /** @return KDV oranı (örn. 0.20) */
    public float getKdvOrani() {
        return kdvOrani;
    }

    // ---------- Setter metotları ----------

    /**
     * Kalemin açıklamasını atar; kenar boşlukları temizlenir.
     *
     * @param aciklama kalemin açıklaması
     * @throws GecersizDegerException açıklama null veya boşsa
     */
    public void setAciklama(String aciklama) {
        if (aciklama == null || aciklama.trim().isEmpty()) {
            throw new GecersizDegerException("Açıklama boş olamaz");
        }
        this.aciklama = aciklama.trim();
    }

    /**
     * Kalemin miktarını atar.
     *
     * @param miktar adet
     * @throws GecersizDegerException miktar 1-100 aralığı dışındaysa
     */
    public void setMiktar(int miktar) {
        if (miktar < MIN_MIKTAR || miktar > MAKS_MIKTAR) {
            throw new GecersizDegerException("Miktar " + MIN_MIKTAR + "-" + MAKS_MIKTAR
                    + " arasında olmalı: " + miktar);
        }
        this.miktar = miktar;
    }

    /**
     * Kalemin birim fiyatını atar.
     *
     * @param birimFiyat KDV hariç birim fiyat
     * @throws GecersizDegerException birim fiyat 0 veya daha küçükse
     */
    public void setBirimFiyat(double birimFiyat) {
        if (birimFiyat <= 0) {
            throw new GecersizDegerException("Birim fiyat 0'dan büyük olmalı: " + birimFiyat);
        }
        this.birimFiyat = birimFiyat;
    }

    /**
     * Kalemin KDV oranını atar.
     *
     * @param kdvOrani KDV oranı (örn. %20 için 0.20)
     * @throws GecersizDegerException oran 0-1 aralığı dışındaysa
     */
    public void setKdvOrani(float kdvOrani) {
        if (kdvOrani < 0 || kdvOrani > 1) {
            throw new GecersizDegerException("KDV oranı 0-1 arasında olmalı: " + kdvOrani);
        }
        this.kdvOrani = kdvOrani;
    }

    // ---------- Object metotları ----------

    /**
     * @return kalemin ortak bilgilerini içeren okunaklı metin
     */
    @Override
    public String toString() {
        return "FaturaKalemi{" + "aciklama='" + aciklama + '\'' + ", miktar=" + miktar
                + ", birimFiyat=" + birimFiyat + ", kdvOrani=" + kdvOrani + '}';
    }
}