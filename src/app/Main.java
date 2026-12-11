package app;

/**
 * Araç Servisi Kayıt Otomasyonu - uygulamanın giriş noktası.
 * Verileri yükler, otomatik kayıt thread'ini başlatır ve ana menüyü açar.
 */
public class Main {

    /**
     * Programı başlatır. Adımlar sırasıyla:
     * <ol>
     *   <li>Dosyalardaki kayıtlar belleğe yüklenir ({@code DosyaIslemleri}).</li>
     *   <li>Verileri arka planda belirli aralıklarla kaydeden
     *       {@code OtomatikKayitThread} başlatılır.</li>
     *   <li>{@link MenuYoneticisi#baslat()} ile ana menü açılır; kullanıcı
     *       0 seçene kadar program menüde kalır.</li>
     *   <li>Çıkışta kayıt thread'i {@code interrupt()} ve {@code join()}
     *       ile düzgünce durdurulur.</li>
     * </ol>
     * 1, 2 ve 4. adımlar ilgili sınıflar tamamlandığında eklenecektir.
     *
     * @param args komut satırı argümanları (kullanılmıyor)
     */
    public static void main(String[] args) {
        System.out.println("Araç Servisi Kayıt Otomasyonu başlatılıyor...");
        // TODO: DosyaIslemleri.tumunuYukle();
        // TODO: OtomatikKayitThread'i başlat
        new MenuYoneticisi().baslat();
        // TODO: OtomatikKayitThread'i durdur (interrupt + join)
    }
}