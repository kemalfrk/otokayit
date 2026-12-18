package app;

import exception.GecersizDegerException;
import exception.KayitBulunamadiException;
import exception.StokYetersizException;
import model.Arac;
import model.ElektrikliOtomobil;
import model.Faturalanabilir;
import model.HafifTicari;
import model.IsEmri;
import model.Musteri;
import model.Otomobil;
import model.Parca;
import model.Usta;
import service.ParcaTalepGorevi;
import service.RaporServisi;
import service.ServisMerkezi;
import service.StokYonetimi;
import util.DosyaIslemleri;
import util.Formatlayici;
import util.GirdiOkuyucu;
import util.TarihYardimcisi;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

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

    /** İş emri açıldıktan sonra aracın teslim edilmesi beklenen gün sayısı. */
    private static final int TAHMINI_TESLIM_GUN = 3;

    /** Tüm verileri tutan servis merkezi (Singleton). */
    private final ServisMerkezi merkez = ServisMerkezi.getInstance();

    /** Parça stoğu; servis merkezinden alınır. */
    private final StokYonetimi stok = merkez.getStok();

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
                    DosyaIslemleri.tumunuKaydet();
                    System.out.println("Veriler kaydedildi. Görüşmek üzere.");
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

    // ---------- 1: Müşteri ----------

    /**
     * 1: Yeni müşteri kaydı oluşturur.
     * <p>
     * Bilgiler {@link GirdiOkuyucu} ile okunur; e-posta yoksa "-" girilir.
     * Telefon gibi bir alan kurala aykırıysa {@code Musteri} yapıcısı
     * {@link GecersizDegerException} fırlatır, hata kullanıcıya gösterilir.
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
            merkez.musteriEkle(m);
            System.out.println(m.kisaOzet() + " eklendi.");
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // ---------- 2: Araç ----------

    /**
     * 2: Yeni araç kaydeder; plaka daha önce kayıtlıysa reddeder.
     * <p>
     * Araç tipi seçilir ve nesne üst sınıf türündeki {@code Arac} değişkenine
     * atanır (dinamik bağlama). Model yılı, kapı sayısı ve batarya kapasitesi
     * {@code Arac} sınıfının beklediği türlere açık dönüşümle çevrilir;
     * kilometre ise {@code int}'ten {@code long}'a otomatik genişler.
     */
    private void aracKaydet() {
        List<Musteri> musteriler = merkez.tumMusteriler();
        if (musteriler.isEmpty()) {
            System.out.println("Önce müşteri ekleyin (menü 1).");
            return;
        }
        System.out.println("Müşteriler:");
        for (Musteri m : musteriler) {
            System.out.println("  " + m.kisaOzet());
        }
        try {
            System.out.println("Araç tipi: 1. Otomobil  2. Elektrikli otomobil  3. Hafif ticari");
            int tip = GirdiOkuyucu.sayiOku("Tip", 1, 3);
            String plaka = GirdiOkuyucu.metinOku("Plaka (örn. 06 ABC 123)");
            String marka = GirdiOkuyucu.metinOku("Marka");
            int yil = GirdiOkuyucu.sayiOku("Model yılı", 1950, LocalDate.now().getYear());
            long km = GirdiOkuyucu.sayiOku("Kilometre", 0, 2000000);
            String musteriNo = GirdiOkuyucu.metinOku("Müşteri no (örn. M001)").toUpperCase(Locale.ROOT);

            Arac a;
            if (tip == 3) {
                int yuk = GirdiOkuyucu.sayiOku("Yük kapasitesi (kg)", 1, 10000);
                String kasali = GirdiOkuyucu.metinOku("Kasalı mı? (e/h)");
                a = new HafifTicari(plaka, marka, (short) yil, km, musteriNo, yuk,
                        kasali.equalsIgnoreCase("e"));
            } else {
                String kasa = GirdiOkuyucu.metinOku("Kasa tipi (örn. Sedan)");
                int kapi = GirdiOkuyucu.sayiOku("Kapı sayısı", 2, 5);
                if (tip == 2) {
                    double kwh = GirdiOkuyucu.ondalikOku("Batarya kapasitesi (kWh)");
                    int saglik = GirdiOkuyucu.sayiOku("Batarya sağlığı (%)", 0, 100);
                    a = new ElektrikliOtomobil(plaka, marka, (short) yil, km, musteriNo, kasa,
                            (byte) kapi, (float) kwh, saglik);
                } else {
                    a = new Otomobil(plaka, marka, (short) yil, km, musteriNo, kasa, (byte) kapi);
                }
            }

            if (merkez.aracKaydet(a)) {
                System.out.println(a.kisaOzet() + " kaydedildi.");
            } else {
                System.out.println("Bu plaka zaten kayıtlı: " + a.getPlaka());
            }
        } catch (KayitBulunamadiException e) {
            System.out.println("Hata: " + e.getMessage());
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    // ---------- 3-6: İş emri ----------

    /**
     * 3: Bir araç için iş emri açar ve ustaya atar.
     * <p>
     * Hatalar önce özelden genele doğru yakalanır: kayıt bulunamaması,
     * geçersiz değer ve son olarak beklenmeyen diğer hatalar.
     */
    private void isEmriAc() {
        System.out.println("Ustalar:");
        for (Usta u : merkez.tumUstalar()) {
            System.out.println("  " + u.kisaOzet());
        }
        try {
            String plaka = GirdiOkuyucu.metinOku("Plaka");
            String ustaNo = GirdiOkuyucu.metinOku("Usta no (örn. U001)");
            String sikayet = GirdiOkuyucu.metinOku("Şikayet");
            IsEmri e = merkez.isEmriAc(plaka, ustaNo, sikayet);
            System.out.println(e.kisaOzet() + " açıldı.");
        } catch (KayitBulunamadiException e) {
            System.out.println("Kayıt bulunamadı: " + e.getMessage());
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Beklenmeyen hata: " + e.getMessage());
        }
    }

    /**
     * 4: Bir iş emrinin durumunu günceller ya da iş emrini iptal eder.
     * Durum seçenekleri {@code IsEmri.DURUMLAR} dizisi döngüyle dolaşılarak listelenir.
     */
    private void durumGuncelle() {
        try {
            String no = GirdiOkuyucu.metinOku("İş emri no (örn. IE001)");
            IsEmri e = merkez.isEmriBul(no);
            System.out.println("Şu anki durum: " + e.durumAdi());
            for (int i = 0; i < IsEmri.DURUMLAR.length; i++) {
                System.out.println("  " + i + ". " + IsEmri.DURUMLAR[i]);
            }
            System.out.println("  " + IsEmri.DURUMLAR.length + ". İş emrini iptal et");
            int secim = GirdiOkuyucu.sayiOku("Yeni durum", 0, IsEmri.DURUMLAR.length);
            if (secim == IsEmri.DURUMLAR.length) {
                merkez.isEmriIptal(e.getIsEmriNo());
                System.out.println(e.getIsEmriNo() + " iptal edildi.");
            } else {
                merkez.durumGuncelle(e.getIsEmriNo(), secim);
                System.out.println("Yeni durum: " + e.durumAdi());
            }
        } catch (KayitBulunamadiException e) {
            System.out.println("Kayıt bulunamadı: " + e.getMessage());
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    /**
     * 5: İş emrine işçilik ya da parça kalemi ekler; parça stoktan düşer.
     * <p>
     * Hatalar önce özelden genele doğru yakalanır.
     */
    private void kalemEkle() {
        try {
            String no = GirdiOkuyucu.metinOku("İş emri no (örn. IE001)");
            System.out.println("Kalem türü: 1. İşçilik  2. Parça");
            int tur = GirdiOkuyucu.sayiOku("Tür", 1, 2);
            if (tur == 1) {
                String aciklama = GirdiOkuyucu.metinOku("Yapılan iş");
                double saat = GirdiOkuyucu.ondalikOku("Süre (saat)");
                merkez.iscilikEkle(no, aciklama, saat);
                System.out.println("İşçilik eklendi.");
            } else {
                for (Parca p : stok.tumParcalar()) {
                    System.out.println("  " + p.kisaOzet() + " | " + Formatlayici.paraFormatla(p.getFiyat()));
                }
                String kod = GirdiOkuyucu.metinOku("Parça kodu");
                int adet = GirdiOkuyucu.sayiOku("Adet", 1, 100);
                merkez.parcaKullan(no, kod, adet);
                System.out.println("Parça eklendi, stoktan düşüldü.");
            }
        } catch (KayitBulunamadiException e) {
            System.out.println("Kayıt bulunamadı: " + e.getMessage());
        } catch (StokYetersizException e) {
            System.out.println(e.getMessage());
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Beklenmeyen hata: " + e.getMessage());
        }
    }

    /**
     * 6: Bir iş emrinin faturasını gösterir. İş emri {@link Faturalanabilir}
     * arayüzü türündeki bir değişkenle kullanılır (arayüz referansı).
     */
    private void faturaGoster() {
        try {
            String no = GirdiOkuyucu.metinOku("İş emri no (örn. IE001)");
            Faturalanabilir f = merkez.isEmriBul(no);
            System.out.println(f.faturaMetni());
        } catch (KayitBulunamadiException e) {
            System.out.println("Kayıt bulunamadı: " + e.getMessage());
        }
    }

    // ---------- 7: Araç geçmişi ----------

    /**
     * 7: Plakaya göre aracın bilgilerini ve geçmiş iş emirlerini listeler.
     * <p>
     * Araç elektrikliyse {@code instanceof} ile anlaşılır ve
     * {@code ElektrikliOtomobil}'e dönüştürülerek (downcasting) batarya
     * durumu da gösterilir.
     * <p>
     * Kapanmamış iş emirleri için kaç gündür açık oldukları
     * ({@link TarihYardimcisi#gunFarki}), tahmini teslim tarihi
     * ({@link TarihYardimcisi#tahminiTeslim}, açılıştan
     * {@value #TAHMINI_TESLIM_GUN} gün sonra) ve teslim tarihi geçmişse
     * gecikme uyarısı ({@link TarihYardimcisi#gecikmeliMi}) gösterilir.
     */
    private void aracGecmisi() {
        try {
            String plaka = GirdiOkuyucu.metinOku("Plaka");
            Arac a = merkez.aracBul(plaka);
            System.out.println(a);
            if (a instanceof ElektrikliOtomobil) {
                ElektrikliOtomobil ev = (ElektrikliOtomobil) a;
                System.out.println("Batarya: " + ev.bataryaDurumu()
                        + (ev.sarjGerekliMi() ? " (bakım önerilir)" : ""));
            }
            List<IsEmri> gecmis = merkez.aracGecmisi(a.getPlaka());
            if (gecmis.isEmpty()) {
                System.out.println("Bu araca açılmış iş emri yok.");
                return;
            }
            LocalDate bugun = LocalDate.now();
            for (IsEmri e : gecmis) {
                String kapali = e.getDurum() >= IsEmri.TAMAMLANDI ? "kapandı" : "açık";
                System.out.println("  " + e.getIsEmriNo() + " | " + TarihYardimcisi.formatla(e.getAcilisTarihi())
                        + " | " + e.getSikayet() + " | " + e.durumAdi() + " (" + kapali + ")"
                        + " | " + Formatlayici.paraFormatla(e.genelToplam()));
                // Açık iş emirleri için süre ve tahmini teslim bilgisi
                if (e.getDurum() < IsEmri.TAMAMLANDI) {
                    long acikGun = TarihYardimcisi.gunFarki(e.getAcilisTarihi(), bugun);
                    LocalDate teslim = TarihYardimcisi.tahminiTeslim(e.getAcilisTarihi(), TAHMINI_TESLIM_GUN);
                    String gecikme = TarihYardimcisi.gecikmeliMi(teslim) ? " -> GECİKMEDE" : "";
                    System.out.println("     " + acikGun + " gündür açık, tahmini teslim: "
                            + TarihYardimcisi.formatla(teslim) + gecikme);
                }
            }
        } catch (KayitBulunamadiException e) {
            System.out.println("Kayıt bulunamadı: " + e.getMessage());
        }
    }

    // ---------- 8: Raporlar ----------

    /**
     * 8: Rapor alt menüsünü açar (sıralama, ciro, usta iş yükü, araç tipleri,
     * en yüksek tutarlı iş emri).
     */
    private void raporlar() {
        RaporServisi rapor = merkez.rapor();
        System.out.println();
        System.out.println("--- Raporlar ---");
        System.out.println("1. İş emirlerini sırala");
        System.out.println("2. Günlük ciro");
        System.out.println("3. Usta iş yükü");
        System.out.println("4. Araç tipi dağılımı");
        System.out.println("5. En yüksek tutarlı iş emri");
        System.out.println("0. Ana menüye dön");
        int secim = GirdiOkuyucu.sayiOku("Seçim", 0, 5);
        try {
            switch (secim) {
                case 1:
                    System.out.println("Sıralama: 1. Açılış tarihi  2. Tutar  3. Plaka");
                    int olcut = GirdiOkuyucu.sayiOku("Ölçüt", 1, 3);
                    for (IsEmri e : rapor.isEmirleriSirali(olcut)) {
                        System.out.println("  " + e.kisaOzet() + " | " + Formatlayici.paraFormatla(e.genelToplam()));
                    }
                    break;
                case 2:
                    LocalDate gun = GirdiOkuyucu.tarihOku("Gün");
                    System.out.println(TarihYardimcisi.formatla(gun) + " cirosu: "
                            + Formatlayici.paraFormatla(rapor.gunlukCiro(gun)));
                    break;
                case 3:
                    ustaIsYukuYazdir(rapor.ustaIsYuku());
                    break;
                case 4:
                    int[] dagilim = rapor.aracTipiDagilimi();
                    System.out.println("Otomobil: " + dagilim[0] + " | Elektrikli: " + dagilim[1]
                            + " | Hafif ticari: " + dagilim[2]);
                    break;
                case 5:
                    IsEmri en = rapor.enYuksekTutarliIsEmri();
                    System.out.println(en.kisaOzet() + " | " + Formatlayici.paraFormatla(en.genelToplam()));
                    break;
                default:
                    break;
            }
        } catch (GecersizDegerException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Usta iş yükü tablosunu (satır: usta, sütun: durum) iç içe döngüyle yazdırır.
     *
     * @param tablo {@code RaporServisi.ustaIsYuku()} sonucu
     */
    private void ustaIsYukuYazdir(int[][] tablo) {
        List<Usta> ustalar = merkez.tumUstalar();
        System.out.print(String.format("%-14s", "Usta"));
        for (String durum : IsEmri.DURUMLAR) {
            System.out.print(String.format("%-16s", durum));
        }
        System.out.println();
        for (int i = 0; i < tablo.length; i++) {
            System.out.print(String.format("%-14s", ustalar.get(i).getAdSoyad()));
            for (int j = 0; j < tablo[i].length; j++) {
                System.out.print(String.format("%-16d", tablo[i][j]));
            }
            System.out.println();
        }
    }

    // ---------- 9: Stok işlemleri ----------

    /**
     * 9: Stok alt menüsünü gösterir ve seçilen işlemi yapar
     * (listeleme, parça ekleme, fiyat güncelleme, kritik stoklar).
     */
    private void stokIslemleri() {
        System.out.println();
        System.out.println("--- Stok işlemleri ---");
        System.out.println("1. Stoğu listele");
        System.out.println("2. Parça ekle");
        System.out.println("3. Fiyat güncelle");
        System.out.println("4. Kritik stoklar");
        System.out.println("0. Ana menüye dön");
        int secim = GirdiOkuyucu.sayiOku("Seçim", 0, 4);
        switch (secim) {
            case 1:
                stokListele();
                break;
            case 2:
                parcaEkle();
                break;
            case 3:
                fiyatGuncelle();
                break;
            case 4:
                kritikStoklariGoster();
                break;
            default:
                break;
        }
    }

    /**
     * Tüm parçaları kod sırasıyla, fiyatı ve stok durumuyla listeler.
     */
    private void stokListele() {
        List<Parca> parcalar = stok.tumParcalar();
        if (parcalar.isEmpty()) {
            System.out.println("Stokta parça yok.");
            return;
        }
        for (Parca p : parcalar) {
            System.out.println(p.kisaOzet() + " | " + Formatlayici.paraFormatla(p.getFiyat())
                    + " | " + stok.stokSeviyesi(p));
        }
    }

    /**
     * Kullanıcıdan parça bilgilerini alıp stoğa ekler.
     * <p>
     * Minimum stok {@code int} olarak okunur ve {@code Parca} yapıcısının
     * beklediği {@code short} türüne açık (explicit) dönüşümle çevrilir.
     */
    private void parcaEkle() {
        try {
            String kod = GirdiOkuyucu.metinOku("Parça kodu (örn. P006)");
            String ad = GirdiOkuyucu.metinOku("Parça adı");
            double fiyat = GirdiOkuyucu.ondalikOku("Birim fiyat");
            int adet = GirdiOkuyucu.sayiOku("Stok adedi", 0, 10000);
            int minStok = GirdiOkuyucu.sayiOku("Minimum stok", 0, 1000);
            Parca p = new Parca(kod, ad, fiyat, adet, (short) minStok);
            stok.parcaEkle(p);
            System.out.println(p.kisaOzet() + " eklendi.");
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    /**
     * Koda göre bir parçanın fiyatını günceller.
     */
    private void fiyatGuncelle() {
        try {
            String kod = GirdiOkuyucu.metinOku("Parça kodu");
            double yeniFiyat = GirdiOkuyucu.ondalikOku("Yeni fiyat");
            stok.fiyatGuncelle(kod, yeniFiyat);
            System.out.println("Fiyat güncellendi.");
        } catch (GecersizDegerException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    /**
     * Stoğu kritik seviyedeki parçaları listeler.
     */
    private void kritikStoklariGoster() {
        List<Parca> kritikler = stok.kritikStoklar();
        if (kritikler.isEmpty()) {
            System.out.println("Kritik seviyede parça yok.");
            return;
        }
        for (Parca p : kritikler) {
            System.out.println(p.kisaOzet() + " | min: " + p.getMinStok() + " | " + stok.stokSeviyesi(p));
        }
    }

    // ---------- 10: Eşzamanlı parça talebi ----------

    /**
     * 10: İki thread ile aynı parçayı eşzamanlı talep ederek synchronized
     * davranışını gösterir.
     * <p>
     * Aynı parça için iki {@link ParcaTalepGorevi} oluşturulur, iki thread'de
     * başlatılır ve ikisi de {@code join()} ile beklenir. Benzetim modu işe
     * başlamadan açılır ve {@code finally} bloğunda her durumda kapatılır.
     * Stoğu 1 olan bir parçayla (örn. P005 Akü) denendiğinde biri parçayı alır,
     * diğeri "stok yetersiz" uyarısı alır.
     */
    private void parcaTalepBenzetimi() {
        String kod = GirdiOkuyucu.metinOku("Parça kodu (örn. P005)");
        Parca p = stok.parcaBul(kod);
        if (p == null) {
            System.out.println("Parça bulunamadı: " + kod);
            return;
        }
        System.out.println("Başlangıç stoğu: " + p.getStokAdedi());

        stok.setBenzetimModu(true);
        try {
            Thread gise1 = new Thread(new ParcaTalepGorevi(stok, p.getParcaKodu(), "Gişe 1"));
            Thread gise2 = new Thread(new ParcaTalepGorevi(stok, p.getParcaKodu(), "Gişe 2"));
            gise1.start();
            gise2.start();
            gise1.join();
            gise2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Benzetim kesildi.");
        } finally {
            stok.setBenzetimModu(false);
        }

        System.out.println("Kalan stok: " + stok.parcaBul(kod).getStokAdedi());
    }
}