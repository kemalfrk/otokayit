package model;

import exception.GecersizDegerException;

/**
 * Ustanın yaptığı işçiliği temsil eden fatura kalemidir.
 * <p>
 * {@link FaturaKalemi} sınıfından türetilmiştir. Tutar, çalışılan saat ile
 * saatlik ücret çarpılarak hesaplanır; birim fiyat burada saatlik ücret
 * anlamına gelir. Örnek: 2.5 saat x 800 TL = 2000 TL (KDV hariç).
 * <p>
 * İşi yapan ustanın numarası da saklanır; böylece usta iş yükü raporunda
 * hangi işçiliğin hangi ustaya ait olduğu bulunabilir.
 */
public class IscilikKalemi extends FaturaKalemi {

    /** Çalışılan süre (saat); 0'dan büyük olmalıdır. */
    private double saat;

    /** İşi yapan ustanın numarası (örn. "U001"). */
    private String ustaNo;

    // ---------- Yapıcı ----------

    /**
     * Yeni bir işçilik kalemi oluşturur. Ortak alanlar {@code super(...)} ile
     * üst sınıfın yapıcısına gönderilir, saat ve usta numarası bu sınıfta atanır.
     *
     * @param aciklama   yapılan işin açıklaması
     * @param miktar     işlem adedi
     * @param birimFiyat saatlik işçilik ücreti
     * @param kdvOrani   KDV oranı (örn. 0.20)
     * @param saat       çalışılan süre (saat)
     * @param ustaNo     işi yapan ustanın numarası
     * @throws GecersizDegerException alanlardan biri kurala aykırıysa
     */
    public IscilikKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani,
                         double saat, String ustaNo) {
        super(aciklama, miktar, birimFiyat, kdvOrani);
        setSaat(saat);
        setUstaNo(ustaNo);
    }

    // ---------- FaturaKalemi metotları ----------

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
     * @return işçilik kalemlerinin tür kodu: {@code 'I'}
     */
    @Override
    public char kalemTipi() {
        return 'I';
    }

    // ---------- Getter metotları ----------

    /** @return çalışılan süre (saat) */
    public double getSaat() {
        return saat;
    }

    /** @return işi yapan ustanın numarası */
    public String getUstaNo() {
        return ustaNo;
    }

    // ---------- Setter metotları ----------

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

    /**
     * İşi yapan ustanın numarasını atar; kenar boşlukları temizlenir.
     *
     * @param ustaNo ustanın numarası
     * @throws GecersizDegerException usta numarası null veya boşsa
     */
    public void setUstaNo(String ustaNo) {
        if (ustaNo == null || ustaNo.trim().isEmpty()) {
            throw new GecersizDegerException("Usta numarası boş olamaz");
        }
        this.ustaNo = ustaNo.trim();
    }

    // ---------- Object metotları ----------

    /**
     * İşçilik bilgilerini, üst sınıfın {@code toString()} çıktısını
     * {@code super} ile çağırarak birlikte döndürür.
     *
     * @return kalemin okunaklı metin gösterimi
     */
    @Override
    public String toString() {
        return "IscilikKalemi{" + "saat=" + saat + ", ustaNo='" + ustaNo + '\'' + '}'
                + " " + super.toString();
    }
}