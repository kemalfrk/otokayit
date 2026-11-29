package model;

import exception.GecersizDegerException;

/**
 * Ustanın yaptığı işçiliği temsil eden fatura kalemidir.
 * <p>
 * {@link FaturaKalemi} sınıfından türetilmiştir; tutar, çalışılan saat ile
 * saatlik ücret üzerinden hesaplanır.
 */
public class IscilikKalemi extends FaturaKalemi {
    private double saat;
    private String ustaNo;

    /**
     * Yeni bir işçilik kalemi oluşturur. Ortak alanlar {@code super(...)} ile
     * üst sınıfın yapıcısına gönderilir, saat ve usta numarası bu sınıfta atanır.
     *
     * @param aciklama   yapılan işin açıklaması
     * @param miktar     işlem adedi
     * @param birimFiyat saatlik işçilik ücreti
     * @param kdvOrani   uygulanacak KDV oranı (ör. 0.20)
     * @param saat       çalışılan süre (saat)
     * @param ustaNo     işi yapan ustanın numarası
     */
    public IscilikKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani, double saat, String ustaNo) {
        super(aciklama, miktar, birimFiyat, kdvOrani);
        setSaat(saat);
        setUstaNo(ustaNo);
    }

    /**
     * İşçilik tutarını hesaplar: saat x saatlik ücret.
     *
     * @return KDV hariç işçilik tutarı
     */
    @Override
    public double tutar() {
        return saat * getBirimFiyat();
    }

    /**
     * İşçilik kalemlerinin tür kodunu döndürür.
     *
     * @return işçilik için {@code 'I'}
     */
    @Override
    public char kalemTipi() {
        return 'I';
    }

    public double getSaat() {
        return saat;
    }

    /**
     * Çalışılan süreyi atar.
     *
     * @param saat çalışılan süre (saat)
     * @throws GecersizDegerException saat 0 veya daha küçükse
     */
    public void setSaat(double saat) {
        if (saat <= 0) {
            throw new GecersizDegerException("Saat 0'dan büyük olmalı: " + saat);
        }
        this.saat = saat;
    }

    public String getUstaNo() {
        return ustaNo;
    }

    public void setUstaNo(String ustaNo) {
        this.ustaNo = ustaNo;
    }

    /**
     * İşçilik bilgilerini, üst sınıfın {@code toString()} çıktısıyla
     * birlikte döndürür.
     *
     * @return kalemin metin gösterimi
     */
    @Override
    public String toString() {
        return "IscilikKalemi{" + "saat=" + saat + ", ustaNo='" + ustaNo + '\'' + '}' + " " + super.toString();
    }
}