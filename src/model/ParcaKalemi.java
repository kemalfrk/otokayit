package model;

import exception.GecersizDegerException;

/**
 * Serviste kullanılan bir parçayı temsil eden fatura kalemidir.
 * <p>
 * {@link FaturaKalemi} sınıfından türetilmiştir; tutar, parça adedi ile
 * birim fiyat üzerinden hesaplanır.
 */
public class ParcaKalemi extends FaturaKalemi {

    private String parcaKodu;

    /**
     * Yeni bir parça kalemi oluşturur. Ortak alanlar {@code super(...)} ile
     * üst sınıfın yapıcısına gönderilir, parça kodu bu sınıfta atanır.
     *
     * @param aciklama   parçanın açıklaması
     * @param miktar     kullanılan adet
     * @param birimFiyat parçanın birim fiyatı
     * @param kdvOrani   uygulanacak KDV oranı (ör. 0.20)
     * @param parcaKodu  stoktaki parçanın kodu
     */
    public ParcaKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani, String parcaKodu) {
        super(aciklama, miktar, birimFiyat, kdvOrani);
        setParcaKodu(parcaKodu);
    }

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
     * Parça kalemlerinin tür kodunu döndürür.
     *
     * @return parça için {@code 'P'}
     */
    @Override
    public char kalemTipi() {
        return 'P';
    }

    public String getParcaKodu() {
        return parcaKodu;
    }

    /**
     * Parça kodunu atar.
     *
     * @param parcaKodu stoktaki parçanın kodu
     * @throws GecersizDegerException parça kodu null ya da boşsa
     */
    public void setParcaKodu(String parcaKodu) {
        if (parcaKodu == null || parcaKodu.trim().equals("")) {
            throw new GecersizDegerException("Parça kodu boş olamaz");
        }
        this.parcaKodu = parcaKodu;
    }

    /**
     * Parça bilgilerini, üst sınıfın {@code toString()} çıktısıyla
     * birlikte döndürür.
     *
     * @return kalemin metin gösterimi
     */
    @Override
    public String toString() {
        return "ParcaKalemi{" + "parcaKodu='" + parcaKodu + '\'' + '}' + " " + super.toString();
    }
}