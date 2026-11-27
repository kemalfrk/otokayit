package model;

/**
 * Dosyaya kaydedilebilen ve tekil bir anahtarla bulunabilen her kaydın
 * uyduğu sözleşme.
 * <p>
 * Musteri, Usta, Parca, Arac ve IsEmri sınıfları tarafından uygulanır.
 * Generic {@code Depo<T extends Kayitli>} sınıfı da yalnızca bu arayüzü
 * uygulayan türleri saklayabilir.
 */
public interface Kayitli {

    /**
     * @return kaydı tekil olarak tanımlayan anahtar
     *         (müşteri no, usta no, plaka, parça kodu veya iş emri no)
     */
    String getAnahtar();

    /**
     * @return kaydın dosyaya yazılacak, alanları ';' ile ayrılmış tek satırlık hali
     */
    String dosyaSatiri();

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "M001 - Ahmet Yılmaz")
     */
    String kisaOzet();
}