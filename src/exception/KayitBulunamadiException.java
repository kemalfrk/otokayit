package exception;

/**
 * Aranan bir kayıt (müşteri, araç, usta, parça veya iş emri) verilen
 * anahtarla bulunamadığında fırlatılır.
 * <p>
 * Örneğin sistemde olmayan bir plakayla araç arandığında ya da
 * olmayan bir iş emri numarası girildiğinde bu exception oluşur.
 * <p>
 * {@code Exception} sınıfından türediği için <b>checked</b> bir exception'dır:
 * arama yapan metot bunu {@code throws} ile bildirmek, çağıran taraf da
 * {@code try-catch} ile yakalamak zorundadır.
 */
public class KayitBulunamadiException extends Exception {

    /**
     * Verilen açıklamayla yeni bir "kayıt bulunamadı" exception'ı oluşturur.
     * <p>
     * Örnek: {@code new KayitBulunamadiException("06ABC123 plakalı araç bulunamadı")}
     *
     * @param mesaj hatanın kullanıcıya gösterilecek açıklaması
     */
    public KayitBulunamadiException(String mesaj) {
        super(mesaj);
    }
}