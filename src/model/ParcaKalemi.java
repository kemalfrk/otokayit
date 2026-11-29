package model;

import exception.GecersizDegerException;

/**
 * Serviste kullanılan bir parçayı temsil eden fatura kalemidir.
 * <p>
 * {@link FaturaKalemi} sınıfından türetilmiştir. Tutar, kullanılan adet ile
 * parçanın birim fiyatı çarpılarak hesaplanır. Örnek: 4 adet x 350 TL bujiler
 * = 1400 TL (KDV hariç).
 * <p>
 * Parça kodu, stoktaki parçayla eşleşir; böylece faturaya eklenen parça
 * stok yönetiminde ve parça kullanım raporunda takip edilebilir.
 */
public class ParcaKalemi extends FaturaKalemi {

    /** Stoktaki parçanın kodu (örn. "P-BUJI-01"). */
    private String parcaKodu;

    // ---------- Yapıcı ----------

    /**
     * Yeni bir parça kalemi oluşturur. Ortak alanlar {@code super(...)} ile
     * üst sınıfın yapıcısına gönderilir, parça kodu bu sınıfta atanır.
     *
     * @param aciklama   parçanın açıklaması
     * @param miktar     kullanılan adet
     * @param birimFiyat parçanın birim fiyatı
     * @param kdvOrani   KDV oranı (örn. 0.20)
     * @param parcaKodu  stoktaki parçanın kodu
     * @throws GecersizDegerException alanlardan biri kurala aykırıysa
     */
    public ParcaKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani,
                       String parcaKodu) {
        super(aciklama, miktar, birimFiyat, kdvOrani);
        setParcaKodu(parcaKodu);
    }

    // ---------- FaturaKalemi metotları ----------

    /**
     * Parça tutarını hesaplar: adet x birim fiyat.
     *
     * @return KDV hariç parça tutarı
     */
    @Override
    public double tutar() {
        return getMiktar() * getBirimFiyat();
    }

    /**
     * @return parça kalemlerinin tür kodu: {@code 'P'}
     */
    @Override
    public char kalemTipi() {
        return 'P';
    }

    // ---------- Getter metotları ----------

    /** @return stoktaki parçanın kodu */
    public String getParcaKodu() {
        return parcaKodu;
    }

    // ---------- Setter metotları ----------

    /**
     * Parça kodunu atar; kenar boşlukları temizlenir.
     *
     * @param parcaKodu stoktaki parçanın kodu
     * @throws GecersizDegerException parça kodu null veya boşsa
     */
    public void setParcaKodu(String parcaKodu) {
        if (parcaKodu == null || parcaKodu.trim().equals("")) {
            throw new GecersizDegerException("Parça kodu boş olamaz");
        }
        this.parcaKodu = parcaKodu.trim();
    }

    // ---------- Object metotları ----------

    /**
     * Parça bilgilerini, üst sınıfın {@code toString()} çıktısını
     * {@code super} ile çağırarak birlikte döndürür.
     *
     * @return kalemin okunaklı metin gösterimi
     */
    @Override
    public String toString() {
        return "ParcaKalemi{" + "parcaKodu='" + parcaKodu + '\'' + '}' + " " + super.toString();
    }
}