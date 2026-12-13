package service;

import exception.StokYetersizException;

/**
 * Bir gişenin stoktan 1 adet parça talep etmesini temsil eden görevdir.
 * <p>
 * {@link Runnable} arayüzünü uyguladığı için bir {@link Thread} içinde
 * çalıştırılabilir. Menü 10'daki benzetimde aynı parça için iki görev
 * oluşturulur ve iki ayrı thread'de aynı anda başlatılır. Stoktan düşme
 * işlemi {@code synchronized} olduğu için son parçayı yalnızca biri alabilir,
 * diğeri {@link StokYetersizException} alır.
 */
public class ParcaTalepGorevi implements Runnable {

    /** Parçanın düşüleceği stok. */
    private final StokYonetimi stok;

    /** Talep edilen parçanın kodu (örn. "P001"). */
    private final String parcaKodu;

    /** Talebi yapan taraf; çıktıda ayırt etmek için (örn. "Gişe 1"). */
    private final String talepEden;

    // ---------- Yapıcı ----------

    /**
     * Yeni bir parça talebi oluşturur. Alanlar {@code final} olduğu için
     * setter'ları yoktur; değerler yalnızca yapıcıda atanır.
     *
     * @param stok      parçanın düşüleceği stok
     * @param parcaKodu talep edilen parçanın kodu
     * @param talepEden talebi yapan taraf
     */
    public ParcaTalepGorevi(StokYonetimi stok, String parcaKodu, String talepEden) {
        this.stok = stok;
        this.parcaKodu = parcaKodu;
        this.talepEden = talepEden;
    }

    // ---------- Runnable arayüzü ----------

    /**
     * Thread başlatıldığında çalışır; stoktan 1 adet parça düşmeyi dener
     * ve sonucu ekrana yazar.
     * <p>
     * {@code run()} metodu {@code throws} bildiremediği için checked olan
     * {@link StokYetersizException} burada yakalanır.
     */
    @Override
    public void run() {
        try {
            stok.parcaDus(parcaKodu, 1);
            System.out.println(talepEden + ": " + parcaKodu + " parçasını aldı.");
        } catch (StokYetersizException e) {
            System.out.println(talepEden + ": " + e.getMessage());
        }
    }
}