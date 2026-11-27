package exception;

/**
 * Stoktaki bir parçanın adedi, istenen adetten az olduğunda fırlatılır.
 * <p>
 * Örneğin stokta 1 adet fren balatası varken bir iş emri için 3 adet
 * istenirse bu exception oluşur ve işlem yapılmaz.
 * <p>
 * {@code Exception} sınıfından türediği için <b>checked</b> bir exception'dır:
 * fırlatan metot bunu {@code throws} ile bildirmek, çağıran taraf da
 * {@code try-catch} ile yakalamak zorundadır.
 * <p>
 * Alanlar {@code final} olduğu için setter metodu yoktur; exception bir
 * olayın kaydıdır ve oluşturulduktan sonra değiştirilmemelidir.
 */
public class StokYetersizException extends Exception {

    /** Stoğu yetmeyen parçanın kodu (örn. "P001"). */
    private final String parcaKodu;

    /** Kullanılmak istenen parça adedi. */
    private final int istenen;

    /** Stokta o an bulunan parça adedi. */
    private final int mevcut;

    /**
     * Stok yetersizliği bilgisini içeren yeni bir exception oluşturur.
     * Hata mesajı parametrelerden otomatik olarak üretilir, böylece mesaj
     * ile alanlardaki sayılar her zaman tutarlı olur.
     * <p>
     * Örnek mesaj: {@code Stok yetersiz: P001 (istenen: 3, mevcut: 1)}
     *
     * @param parcaKodu stoğu yetmeyen parçanın kodu
     * @param istenen   kullanılmak istenen adet
     * @param mevcut    stokta bulunan adet
     */
    public StokYetersizException(String parcaKodu, int istenen, int mevcut) {
        // super(...) yapıcının ilk satırı olmak zorunda olduğu için mesaj
        // burada, parametreler birleştirilerek kuruluyor
        super("Stok yetersiz: " + parcaKodu + " (istenen: " + istenen + ", mevcut: " + mevcut + ")");
        this.parcaKodu = parcaKodu;
        this.istenen = istenen;
        this.mevcut = mevcut;
    }

    // ---------- Getter metotları (alanlar final olduğu için setter yok) ----------

    /**
     * @return stoğu yetmeyen parçanın kodu
     */
    public String getParcaKodu() {
        return parcaKodu;
    }

    /**
     * @return kullanılmak istenen parça adedi
     */
    public int getIstenen() {
        return istenen;
    }

    /**
     * @return stokta bulunan parça adedi
     */
    public int getMevcut() {
        return mevcut;
    }
}