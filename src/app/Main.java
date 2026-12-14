package app;

import service.OtomatikKayitThread;
import util.DosyaIslemleri;

/**
 * Araç Servisi Kayıt Otomasyonu - uygulamanın giriş noktası.
 * Verileri yükler, otomatik kayıt thread'ini başlatır ve ana menüyü açar.
 */
public class Main {

    /**
     * Programı başlatır. Adımlar sırasıyla:
     * <ol>
     *   <li>Dosyalardaki kayıtlar belleğe yüklenir ({@link DosyaIslemleri}).</li>
     *   <li>Verileri arka planda belirli aralıklarla kaydeden
     *       {@link OtomatikKayitThread} başlatılır.</li>
     *   <li>{@link MenuYoneticisi#baslat()} ile ana menü açılır; kullanıcı
     *       0 seçene kadar program menüde kalır.</li>
     *   <li>Çıkışta kayıt thread'i {@code durdur()} ile durdurulur ve
     *       {@code join()} ile bitmesi beklenir.</li>
     * </ol>
     *
     * @param args komut satırı argümanları (kullanılmıyor)
     */
    public static void main(String[] args) {
        System.out.println("Araç Servisi Kayıt Otomasyonu başlatılıyor...");
        DosyaIslemleri.tumunuYukle();

        OtomatikKayitThread kayitThread = new OtomatikKayitThread();
        kayitThread.start();

        new MenuYoneticisi().baslat();

        kayitThread.durdur();
        try {
            kayitThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}