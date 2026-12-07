package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Tarih ve saat işlemleri için yardımcı (utility) sınıftır.
 * <p>
 * Tarihlerin ekranda gösterilecek biçime çevrilmesi, teslim tarihinin geçip
 * geçmediğinin kontrolü, tahmini teslim tarihinin hesaplanması ve iki tarih
 * arasındaki gün farkının bulunması bu sınıfta toplanmıştır. Böylece aynı
 * biçim tüm programda tutarlı kullanılır.
 * <p>
 * Java'nın iki tarih sınıfı kullanılır: yalnızca gün bilgisi için
 * {@link LocalDate}, saat bilgisi de gereken yerlerde (örn. iş emri giriş
 * zamanı) {@link LocalDateTime}.
 * <p>
 * Tüm metotlar {@code static} olduğundan nesne oluşturulmasına gerek yoktur;
 * bunu engellemek için yapıcı {@code private} tanımlanmıştır.
 * Kullanım örneği: {@code TarihYardimcisi.formatla(LocalDate.now())}
 */
public class TarihYardimcisi {

    /** Yalnızca tarih gösterimi için biçim (örn. 07.12.2026). */
    private static final DateTimeFormatter TARIH_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Tarih ve saat gösterimi için biçim (örn. 07.12.2026 22:55). */
    private static final DateTimeFormatter TARIH_SAAT_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // ---------- Yapıcı ----------

    /**
     * Bu sınıftan nesne oluşturulmasını engeller; metotlar
     * {@code TarihYardimcisi.metotAdi(...)} biçiminde çağrılır.
     */
    private TarihYardimcisi() {
    }

    // ---------- Biçimlendirme ----------

    /**
     * Bir tarihi gg.aa.yyyy biçiminde metne çevirir.
     *
     * @param tarih biçimlendirilecek tarih
     * @return örn. "07.12.2026"
     */
    public static String formatla(LocalDate tarih) {
        return tarih.format(TARIH_BICIMI);
    }

    /**
     * Bir tarih-saati gg.aa.yyyy SS:dd biçiminde metne çevirir.
     * <p>
     * {@link #formatla(LocalDate)} metodunun aşırı yüklenmiş (overload)
     * hâlidir; iki metot parametre türüyle ayırt edilir.
     *
     * @param zaman biçimlendirilecek tarih ve saat
     * @return örn. "07.12.2026 22:55"
     */
    public static String formatla(LocalDateTime zaman) {
        return zaman.format(TARIH_SAAT_BICIMI);
    }

    // ---------- Karşılaştırma ----------

    /**
     * Teslim tarihinin geçip geçmediğini kontrol eder.
     * <p>
     * Teslim tarihi bugünden önceyse iş gecikmiştir. Raporlarda
     * "Gecikmeli" / "Zamanında" bilgisini göstermek için kullanılır.
     *
     * @param teslimTarihi iş emrinin tahmini teslim tarihi
     * @return teslim tarihi geçmişse {@code true}, aksi hâlde {@code false}
     */
    public static boolean gecikmeliMi(LocalDate teslimTarihi) {
        return teslimTarihi.isBefore(LocalDate.now());
    }

    // ---------- Hesaplama ----------

    /**
     * Başlangıç tarihine verilen gün sayısını ekleyerek tahmini teslim
     * tarihini hesaplar.
     *
     * @param baslangic işin başladığı tarih
     * @param gun       işin süreceği tahmini gün sayısı
     * @return tahmini teslim tarihi
     */
    public static LocalDate tahminiTeslim(LocalDate baslangic, int gun) {
        return baslangic.plusDays(gun);
    }

    /**
     * İki tarih arasındaki gün farkını hesaplar.
     * <p>
     * İkinci tarih birinciden önceyse sonuç negatif olur.
     * Örnek: 01.12.2026 ile 07.12.2026 arası 6 gündür.
     *
     * @param ilk başlangıç tarihi
     * @param son bitiş tarihi
     * @return aradaki gün sayısı
     */
    public static long gunFarki(LocalDate ilk, LocalDate son) {
        return ChronoUnit.DAYS.between(ilk, son);
    }
}