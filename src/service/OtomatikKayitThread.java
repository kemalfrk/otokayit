package service;

import util.DosyaIslemleri;

/**
 * Verileri arka planda belirli aralıklarla dosyaya kaydeden thread'dir.
 * <p>
 * {@link Thread} sınıfından türetilmiştir. {@code Main} açılışta başlatır;
 * program kapanırken {@link #durdur()} ile durdurulur ve {@code join()} ile
 * bitmesi beklenir. Böylece kullanıcı kaydetmeyi unutsa bile son değişiklikler
 * kaybolmaz.
 */
public class OtomatikKayitThread extends Thread {

    /** İki kayıt arasındaki bekleme süresi (milisaniye; 60 sn). */
    private static final long KAYIT_ARALIGI_MS = 60000;

    /**
     * Döngünün devam edip etmeyeceği. Başka bir thread'den (Main) değiştirildiği
     * için {@code volatile} tanımlanmıştır; değişiklik bu thread'e hemen yansır.
     */
    private volatile boolean calisiyor = true;

    // ---------- Yapıcı ----------

    /**
     * Thread'e ad verir ve onu daemon yapar; program kapanırken açık kalarak
     * JVM'in kapanmasını engellemez.
     */
    public OtomatikKayitThread() {
        super("OtomatikKayit");
        setDaemon(true);
    }

    // ---------- Thread metotları ----------

    /**
     * Thread başlatıldığında çalışır. {@link #durdur()} çağrılana kadar her
     * {@link #KAYIT_ARALIGI_MS} milisaniyede bir verileri kaydeder.
     * <p>
     * Uyurken {@code interrupt()} gelirse {@link InterruptedException}
     * yakalanır ve döngüden çıkılarak thread düzgünce sonlanır.
     */
    @Override
    public void run() {
        while (calisiyor) {
            try {
                Thread.sleep(KAYIT_ARALIGI_MS);
            } catch (InterruptedException e) {
                break;
            }
            DosyaIslemleri.tumunuKaydet();
        }
    }

    /**
     * Thread'i durdurur: döngü bayrağını kapatır ve uyuyorsa
     * {@code interrupt()} ile uyandırır.
     */
    public void durdur() {
        calisiyor = false;
        interrupt();
    }
}