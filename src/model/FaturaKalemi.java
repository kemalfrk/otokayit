package model;

import exception.GecersizDegerException;

/**
 * İşçilik ve parça kalemlerinin ortak üst sınıfıdır.
 * <p>
 * Tek başına bir kalem türü olmadığı için abstract tanımlanmıştır; tutar
 * hesabı alt sınıflarda ({@link IscilikKalemi}, {@link ParcaKalemi}) yapılır.
 */
public abstract class FaturaKalemi {
    private String aciklama;
    private int miktar;
    private double birimFiyat;
    private float kdvOrani;

    /**
     * Yeni bir fatura kalemi oluşturur. Alanlar setter'lar üzerinden atanır,
     * böylece doğrulamalar yapıcıda da çalışır.
     *
     * @param aciklama   kalemin açıklaması
     * @param miktar     adet (1-100)
     * @param birimFiyat birim fiyat (0'dan büyük)
     * @param kdvOrani   uygulanacak KDV oranı (ör. 0.20)
     */
    public FaturaKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani) {
        setAciklama(aciklama);
        setMiktar(miktar);
        setBirimFiyat(birimFiyat);
        setKdvOrani(kdvOrani);
    }

    /**
     * Kalemin KDV hariç tutarını hesaplar. Her alt sınıf kendine göre hesaplar.
     *
     * @return KDV hariç tutar
     */
    public abstract double tutar();

    /**
     * Kalemin türünü döndürür.
     *
     * @return işçilik için {@code 'I'}, parça için {@code 'P'}
     */
    public abstract char kalemTipi();

    /**
     * KDV tutarını hesaplar. Çalışma anında nesnenin ait olduğu alt sınıfın
     * {@code tutar()} metodu çağrılır.
     *
     * @return KDV tutarı
     */
    public double kdvTutari() {
        return tutar() * kdvOrani;
    }

    /**
     * KDV dahil toplam tutarı döndürür. Hesaplama yönteminin alt sınıflarda
     * değiştirilmemesi için final tanımlanmıştır.
     *
     * @return KDV dahil toplam tutar
     */
    public final double toplamTutar() {
        return tutar() + kdvTutari();
    }

    public String getAciklama() {
        return aciklama;
    }

    /**
     * Kalemin açıklamasını atar.
     *
     * @param aciklama kalemin açıklaması
     * @throws GecersizDegerException açıklama null ya da boşsa
     */
    public void setAciklama(String aciklama) {
        if (aciklama == null || aciklama.trim().isEmpty()) {
            throw new GecersizDegerException("Açıklama boş olamaz");
        }
        this.aciklama = aciklama;
    }

    public int getMiktar() {
        return miktar;
    }

    /**
     * Kalemin miktarını atar.
     *
     * @param miktar adet
     * @throws GecersizDegerException miktar 1-100 aralığı dışındaysa
     */
    public void setMiktar(int miktar) {
        if (miktar < 1 || miktar > 100) {
            throw new GecersizDegerException("Miktar 1-100 arasında olmalı: " + miktar);
        }
        this.miktar = miktar;
    }

    public double getBirimFiyat() {
        return birimFiyat;
    }

    /**
     * Kalemin birim fiyatını atar.
     *
     * @param birimFiyat birim fiyat
     * @throws GecersizDegerException birim fiyat 0 veya daha küçükse
     */
    public void setBirimFiyat(double birimFiyat) {
        if (birimFiyat <= 0) {
            throw new GecersizDegerException("Birim fiyat 0'dan büyük olmalı: " + birimFiyat);
        }
        this.birimFiyat = birimFiyat;
    }

    public float getKdvOrani() {
        return kdvOrani;
    }

    public void setKdvOrani(float kdvOrani) {
        this.kdvOrani = kdvOrani;
    }

    /**
     * Kalemin ortak bilgilerini metin olarak döndürür.
     *
     * @return kalemin metin gösterimi
     */
    @Override
    public String toString() {
        return "FaturaKalemi{" + "aciklama='" + aciklama + '\'' + ", miktar=" + miktar
                + ", birimFiyat=" + birimFiyat + ", kdvOrani=" + kdvOrani + '}';
    }
}