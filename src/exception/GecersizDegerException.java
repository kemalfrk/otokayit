package exception;

/**
 * Bir alana kurallara aykırı bir değer atanmaya çalışıldığında fırlatılır.
 * <p>
 * Örnekler: negatif kilometre, boş müşteri adı, 11 haneli olmayan telefon,
 * 0–100 aralığı dışında batarya sağlığı, iş emrinde geçersiz durum geçişi.
 * Model sınıflarının setter metotlarında doğrulama için kullanılır.
 * <p>
 * {@code RuntimeException} sınıfından türediği için <b>unchecked</b> bir
 * exception'dır: fırlatan metodun bunu {@code throws} ile bildirmesi ve
 * çağıran tarafın yakalaması zorunlu değildir. Setter'lar çok yerden
 * çağrıldığı için her çağrıyı try-catch'e sarmak zorunda kalmamak adına
 * unchecked seçilmiştir.
 */
public class GecersizDegerException extends RuntimeException {

    /**
     * Verilen açıklamayla yeni bir "geçersiz değer" exception'ı oluşturur.
     * <p>
     * Örnek: {@code new GecersizDegerException("Kilometre negatif olamaz: -500")}
     *
     * @param mesaj hatanın kullanıcıya gösterilecek açıklaması
     */
    public GecersizDegerException(String mesaj) {
        super(mesaj);
    }
}