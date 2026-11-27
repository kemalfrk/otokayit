package model;

/**
 * Bataryası kontrol edilebilen araçların uyduğu sözleşme.
 * <p>
 * ElektrikliOtomobil sınıfı tarafından uygulanır. ElektrikliOtomobil hem
 * Otomobil sınıfından kalıtım alır hem de bu arayüzü uygular
 * (extends + implements birlikte kullanım örneği).
 */
public interface BataryaKontrollu {

    /**
     * @return batarya sağlığına göre durum metni ("Çok iyi", "İyi", "Orta" veya "Zayıf")
     */
    String bataryaDurumu();

    /**
     * @return batarya sağlığı belirlenen eşiğin altındaysa true
     */
    boolean sarjGerekliMi();

    /**
     * @return batarya testinin ücreti (TL), batarya kapasitesine göre hesaplanır
     */
    double bataryaTestUcreti();
}