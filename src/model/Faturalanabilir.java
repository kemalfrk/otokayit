package model;

/**
 * Fatura üretebilen sınıfların uyduğu sözleşme.
 * <p>
 * IsEmri sınıfı tarafından uygulanır. Fatura, iş emrindeki kalemlerin
 * (işçilik ve parça) tutarlarından hesaplanır.
 * <p>
 * Kullanım örneği (arayüz türünden referans):
 * {@code Faturalanabilir f = isEmri; System.out.println(f.faturaMetni());}
 */
public interface Faturalanabilir {




    /**
     * @return KDV hariç toplam tutar (tüm kalemlerin tutarlarının toplamı)
     */
    double araToplam();

    /**
     * @return tüm kalemlerin KDV tutarlarının toplamı
     */
    double kdvToplam();

    /**
     * @return ödenecek toplam tutar (ara toplam + KDV)
     */
    double genelToplam();

    /**
     * @return ekrana yazdırılacak, kalemleri ve toplamları içeren çok satırlı fatura metni
     */
    String faturaMetni();
}