package app;

import exception.GecersizDegerException;
import model.Musteri;
import util.GirdiOkuyucu;

/**
 * Konsol ana menüsünü yöneten sınıftır.
 * <p>
 * Menü bir {@code do-while} döngüsünde gösterilir; kullanıcının seçimi
 * {@link GirdiOkuyucu#sayiOku(String, int, int)} ile 0-10 aralığında alınır
 * ve {@code switch} ile ilgili metoda yönlendirilir. 0 seçildiğinde veriler
 * kaydedilir ve döngü sona erer.
 * <p>
 * Sınıf {@code public} değildir (paket içi erişim): yalnızca aynı paketteki
 * {@code Main} sınıfı tarafından kullanılır, diğer paketlerden erişilemez.
 */
class MenuYoneticisi {

    // ---------- Menü döngüsü ----------

    /**
     * Menüyü başlatır ve kullanıcı 0 seçene kadar çalıştırır.
     * <p>
     * Seçim aralık dışındaysa {@code GirdiOkuyucu} uyarıp tekrar sorduğu için
     * {@code default} dalı normalde çalışmaz; yine de beklenmeyen bir değere
     * karşı güvenlik amacıyla bırakılmıştır.
     */
    void baslat() {
        int secim;
        do {
            menuYazdir();
            secim = GirdiOkuyucu.sayiOku("Seçim", 0, 10);
            switch (secim) {
                case 1:
                    musteriEkle();
                    break;
                case 2:
                    aracKaydet();
                    break;
                case 3:
                    isEmriAc();
                    break;
                case 4:
                    durumGuncelle();
                    break;
                case 5:
                    kalemEkle();
                    break;
                case 6:
                    faturaGoster();
                    break;
                case 7:
                    aracGecmisi();
                    break;
                case 8:
                    raporlar();
                    break;
                case 9:
                    stokIslemleri();
                    break;
                case 10:
                    parcaTalepBenzetimi();
                    break;
                case 0:
                    // TODO: DosyaIslemleri.tumunuKaydet() hazır olunca eklenecek
                    System.out.println("Görüşmek üzere.");
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
            }
        } while (secim != 0);
    }

    /**
     * Ana menü seçeneklerini ekrana yazdırır.
     */
    private void menuYazdir() {
        System.out.println();
        System.out.println("===== OTOKAYIT SERVİS =====");
        System.out.println("1. Müşteri ekle");
        System.out.println("2. Araç kaydet");
        System.out.println("3. İş emri aç ve ustaya ata");
        System.out.println("4. İş emri durumunu güncelle");
        System.out.println("5. İş emrine işlem/parça ekle");
        System.out.println("6. Fatura göster");
        System.out.println("7. Araç geçmişi");
        System.out.println("8. Raporlar");
        System.out.println("9. Stok işlemleri");
        System.out.println("10. Eşzamanlı parça talebi");
        System.out.println("0. Kaydet ve çık");
    }

    // ---------- Menü seçenekleri ----------
    // İçleri ServisMerkezi ve model sınıfları hazır olunca doldurulacak.

    /**
     * 1: Yeni müşteri kaydı oluşturur.
     */
    private void musteriEkle() {
        try {
            String ad = GirdiOkuyucu.metinOku("Ad");
            String soyad = GirdiOkuyucu.metinOku("Soyad");
            String telefon = GirdiOkuyucu.metinOku("Telefon (05xxxxxxxxx)");
            String email = GirdiOkuyucu.metinOku("E-posta (yoksa -)");
            if (email.equals("-")) {
                email = "";
            }
            Musteri m = new Musteri(ad, soyad, telefon, email);
            // TODO: ServisMerkezi.getInstance().musteriEkle(m);
            System.out.println(m.kisaOzet() + " eklendi.");
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    /**
     * 2: Yeni araç kaydeder; plaka daha önce kayıtlıysa reddeder.
     */
    private void aracKaydet() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 3: Bir araç için iş emri açar ve ustaya atar.
     */
    private void isEmriAc() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 4: Bir iş emrinin durumunu günceller.
     */
    private void durumGuncelle() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 5: İş emrine işçilik ya da parça kalemi ekler; parça stoktan düşer.
     */
    private void kalemEkle() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 6: Bir iş emrinin faturasını gösterir.
     */
    private void faturaGoster() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 7: Plakaya göre aracın geçmiş iş emirlerini listeler.
     */
    private void aracGecmisi() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 8: Rapor alt menüsünü açar (sıralama, ciro, usta iş yükü, parça kullanımı).
     */
    private void raporlar() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 9: Stok listeleme, parça ekleme ve fiyat güncelleme işlemleri.
     */
    private void stokIslemleri() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

    /**
     * 10: İki thread ile aynı parçayı eşzamanlı talep ederek synchronized davranışını gösterir.
     */
    private void parcaTalepBenzetimi() {
        System.out.println("Bu özellik henüz hazır değil.");
    }

}