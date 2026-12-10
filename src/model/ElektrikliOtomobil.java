package model;

import exception.GecersizDegerException;

/**
 * Elektrikli otomobilleri temsil eder.
 * <p>
 * {@link Otomobil} sınıfından türer; kasa tipi ve kapı sayısı gibi özellikleri
 * oradan devralır. Bunlara ek olarak batarya kapasitesi ve batarya sağlığı
 * bilgisini tutar ve {@link BataryaKontrollu} arayüzünü uygular.
 * <p>
 * Elektrikli araçların işçilik katsayısı normal otomobilden %25 fazladır,
 * bakım periyodu ise daha uzundur (30.000 km).
 *
 * @see Otomobil
 * @see BataryaKontrollu
 */
public class ElektrikliOtomobil extends Otomobil implements BataryaKontrollu {

    /** Batarya kapasitesi (kWh). 0'dan büyük, en fazla 200 olabilir. */
    private float bataryaKwh;

    /** Batarya sağlığı yüzdesi. 0 ile 100 arasında olabilir. */
    private int bataryaSagligi;

    /**
     * Yeni bir elektrikli otomobil oluşturur.
     * <p>
     * İlk yedi parametre {@code super(...)} ile {@link Otomobil} yapıcısına
     * gönderilir, batarya bilgileri ise setter'lar üzerinden doğrulanarak atanır.
     *
     * @param plaka          aracın plakası (boşluklu veya küçük harfli girilebilir, normalize edilir)
     * @param marka          aracın markası
     * @param modelYili      aracın model yılı
     * @param kilometre      aracın güncel kilometresi
     * @param musteriNo      aracın sahibi olan müşterinin numarası
     * @param kasaTipi       kasa tipi (Sedan, Hatchback vb.)
     * @param kapiSayisi     kapı sayısı
     * @param bataryaKwh     batarya kapasitesi (kWh)
     * @param bataryaSagligi batarya sağlığı yüzdesi
     * @throws GecersizDegerException herhangi bir değer geçersizse
     */
    public ElektrikliOtomobil(String plaka, String marka, short modelYili, long kilometre,
                              String musteriNo, String kasaTipi, byte kapiSayisi,
                              float bataryaKwh, int bataryaSagligi) {
        super(plaka, marka, modelYili, kilometre, musteriNo, kasaTipi, kapiSayisi);
        setBataryaKwh(bataryaKwh);
        setBataryaSagligi(bataryaSagligi);
    }

    // ---------- Setter'lar ----------

    /**
     * Batarya kapasitesini ayarlar.
     *
     * @param bataryaKwh yeni batarya kapasitesi (kWh)
     * @throws GecersizDegerException değer 0 veya daha küçükse ya da 200'den büyükse
     */
    public void setBataryaKwh(float bataryaKwh) {
        if (bataryaKwh <= 0 || bataryaKwh > 200) {
            throw new GecersizDegerException("Batarya kapasitesi 0'dan büyük ve en fazla 200 kWh olmalıdır: " + bataryaKwh);
        }
        this.bataryaKwh = bataryaKwh;
    }

    /**
     * Batarya sağlığı yüzdesini ayarlar.
     *
     * @param bataryaSagligi yeni batarya sağlığı yüzdesi
     * @throws GecersizDegerException değer 0'dan küçük veya 100'den büyükse
     */
    public void setBataryaSagligi(int bataryaSagligi) {
        if (bataryaSagligi < 0 || bataryaSagligi > 100) {
            throw new GecersizDegerException("Batarya sağlığı 0 ile 100 arasında olmalıdır: " + bataryaSagligi);
        }
        this.bataryaSagligi = bataryaSagligi;
    }

    // ---------- Getter'lar ----------

    /**
     * @return batarya kapasitesi (kWh)
     */
    public float getBataryaKwh() {
        return bataryaKwh;
    }

    /**
     * @return batarya sağlığı yüzdesi
     */
    public int getBataryaSagligi() {
        return bataryaSagligi;
    }

    // ---------- Arac'tan gelen soyut metotlar ----------

    /**
     * Elektrikli araçlar için işçilik katsayısını döndürür.
     * <p>
     * Otomobilin katsayısını {@code super} ile alır ve 1.25 ile çarpar;
     * yani elektrikli araçlarda işçilik normal otomobilden %25 daha pahalıdır.
     *
     * @return işçilik katsayısı (1.0 × 1.25 = 1.25)
     */
    @Override
    public double iscilikKatsayisi() {
        return super.iscilikKatsayisi() * 1.25;
    }

    /**
     * Elektrikli araçlar daha az mekanik parça içerdiği için bakım periyodu daha uzundur.
     *
     * @return bakım periyodu (30.000 km)
     */
    @Override
    public int bakimPeriyoduKm() {
        return 30000;
    }

    /**
     * Dosya kayıtlarında aracın türünü belirten kısa kodu döndürür.
     *
     * @return {@code "EV"}
     */
    @Override
    public String aracTipi() {
        return "EV";
    }

    // ---------- BataryaKontrollu arayüzü ----------

    /**
     * Batarya sağlığına göre durumu metin olarak döndürür.
     * <p>
     * Koşullar büyükten küçüğe kontrol edilir; böylece her değer kendi aralığında yakalanır:
     * <ul>
     *   <li>90 ve üstü: Çok iyi</li>
     *   <li>70–89: İyi</li>
     *   <li>50–69: Orta</li>
     *   <li>50'nin altı: Zayıf</li>
     * </ul>
     *
     * @return batarya durumu açıklaması
     */
    @Override
    public String bataryaDurumu() {
        if (bataryaSagligi >= 90) {
            return "Çok iyi";
        } else if (bataryaSagligi >= 70) {
            return "İyi";
        } else if (bataryaSagligi >= 50) {
            return "Orta";
        } else {
            return "Zayıf";
        }
    }

    /**
     * Bataryanın bakım veya şarj gerektirip gerektirmediğini kontrol eder.
     * Batarya sağlığı "İyi" seviyesinin altına (70'in altına) düştüyse gerekli kabul edilir.
     *
     * @return batarya sağlığı 70'in altındaysa {@code true}, değilse {@code false}
     */
    @Override
    public boolean sarjGerekliMi() {
        return bataryaSagligi < 70;
    }

    /**
     * Batarya testi ücretini hesaplar. Ücret, kapasitenin kWh başına 10 TL ile çarpımıdır.
     * <p>
     * Örnek: 75 kWh → 750.0 TL
     *
     * @return batarya test ücreti (TL)
     */
    @Override
    public double bataryaTestUcreti() {
        return bataryaKwh * 10;
    }

    // ---------- Kayıt ve gösterim ----------

    /**
     * Aracı dosyaya yazılacak satır biçimine çevirir.
     * <p>
     * Otomobil'in satırının sonuna batarya kapasitesi ve sağlığı eklenir.
     * Örnek: {@code EV;34XYZ789;Tesla;2023;12000;M002;Sedan;4;75.0;92}
     *
     * @return noktalı virgülle ayrılmış dosya satırı
     */
    @Override
    public String dosyaSatiri() {
        return super.dosyaSatiri() + ";" + bataryaKwh + ";" + bataryaSagligi;
    }

    /**
     * Aracın okunabilir metin hâlini döndürür.
     * Otomobil bilgilerinin sonuna batarya kapasitesi, sağlığı ve durumu eklenir.
     *
     * @return aracın metin gösterimi
     */
    @Override
    public String toString() {
        return super.toString() + ", batarya: " + bataryaKwh + " kWh, sağlık: %"
                + bataryaSagligi + " (" + bataryaDurumu() + ")";
    }
}