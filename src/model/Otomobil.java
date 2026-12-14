package model;

import exception.GecersizDegerException;

/**
 * Binek otomobili temsil eder; {@link Arac} sınıfından kalıtım alır.
 * <p>
 * Arac'ın soyut metotlarını otomobile göre doldurur (işçilik katsayısı 1.0,
 * bakım periyodu 15000 km) ve kasa tipi ile kapı sayısı alanlarını ekler.
 * {@link ElektrikliOtomobil} bu sınıftan türer; böylece
 * Arac → Otomobil → ElektrikliOtomobil üç seviyeli kalıtım zinciri oluşur.
 */
public class Otomobil extends Arac {

    /** En az kapı sayısı. */
    private static final byte MIN_KAPI_SAYISI = 2;

    /** En fazla kapı sayısı. */
    private static final byte MAKS_KAPI_SAYISI = 5;

    /** Kasa tipi (örn. "Sedan", "Hatchback", "SUV"). */
    private String kasaTipi;

    /** Kapı sayısı (2-5). */
    private byte kapiSayisi;

    /**
     * Yeni bir otomobil oluşturur. Ortak araç alanları {@code super(...)} ile
     * Arac'ın yapıcısına gönderilir; otomobile özgü alanlar burada atanır.
     *
     * @param plaka      aracın plakası
     * @param marka      aracın markası
     * @param modelYili  model yılı
     * @param kilometre  güncel kilometre
     * @param musteriNo  aracın sahibi olan müşterinin numarası
     * @param kasaTipi   kasa tipi (örn. "Sedan")
     * @param kapiSayisi kapı sayısı (2-5)
     * @throws GecersizDegerException alanlardan biri geçersizse
     */
    public Otomobil(String plaka, String marka, short modelYili, long kilometre,
                    String musteriNo, String kasaTipi, byte kapiSayisi) {
        super(plaka, marka, modelYili, kilometre, musteriNo);
        setKasaTipi(kasaTipi);
        setKapiSayisi(kapiSayisi);
    }

    // ---------- Arac'ın soyut metotları ----------

    /**
     * Otomobil için temel işçilik katsayısıdır; ElektrikliOtomobil bu değeri
     * super ile alıp genişletir.
     *
     * @return 1.0
     */
    @Override
    public double iscilikKatsayisi() {
        return 1.0;
    }

    /**
     * @return otomobilin bakım periyodu: 15000 km
     */
    @Override
    public int bakimPeriyoduKm() {
        return 15000;
    }

    /**
     * @return dosyadaki tip kodu: "OTO"
     */
    @Override
    public String aracTipi() {
        return "OTO";
    }

    // ---------- Getter metotları ----------

    /** @return kasa tipi */
    public String getKasaTipi() {
        return kasaTipi;
    }

    /** @return kapı sayısı */
    public byte getKapiSayisi() {
        return kapiSayisi;
    }

    // ---------- Setter metotları ----------

    /**
     * Kasa tipini atar; kenar boşlukları temizlenir.
     *
     * @param kasaTipi kasa tipi (örn. "Sedan")
     * @throws GecersizDegerException kasa tipi null veya boşsa
     */
    public void setKasaTipi(String kasaTipi) {
        if (kasaTipi == null || kasaTipi.trim().isEmpty()) {
            throw new GecersizDegerException("Kasa tipi boş olamaz");
        }
        this.kasaTipi = kasaTipi.trim();
    }

    /**
     * Kapı sayısını atar.
     *
     * @param kapiSayisi kapı sayısı (2-5)
     * @throws GecersizDegerException kapı sayısı aralık dışındaysa
     */
    public void setKapiSayisi(byte kapiSayisi) {
        if (kapiSayisi < MIN_KAPI_SAYISI || kapiSayisi > MAKS_KAPI_SAYISI) {
            throw new GecersizDegerException("Kapı sayısı " + MIN_KAPI_SAYISI + "-"
                    + MAKS_KAPI_SAYISI + " arasında olmalı: " + kapiSayisi);
        }
        this.kapiSayisi = kapiSayisi;
    }

    // ---------- Üst sınıf davranışını genişleten metotlar ----------

    /**
     * Arac'ın ortak alanlarını {@code super.dosyaSatiri()} ile alır ve
     * otomobile özgü alanları sonuna ekler.
     * Örnek: {@code OTO;06ABC123;Toyota;2020;45000;M001;Sedan;4}
     * <p>
     * Dosyaya yalnızca ham değerler yazılır; okurken sayıya çevrilebilmeleri gerekir.
     *
     * @return alanları ';' ile ayrılmış satır
     */
    @Override
    public String dosyaSatiri() {
        return super.dosyaSatiri() + ";" + kasaTipi + ";" + kapiSayisi;
    }

    /**
     * Arac'ın ortak bilgilerini {@code super.toString()} ile alır ve
     * kasa tipi, kapı sayısı ile plakanın il kodunu ekler.
     * <p>
     * İl kodu, Arac'ın yalnızca alt sınıflara açtığı {@code protected}
     * {@code ilKodu()} metoduyla alınır.
     *
     * @return otomobilin tüm bilgilerini içeren okunaklı metin
     */
    @Override
    public String toString() {
        return super.toString() + " " + kasaTipi + ", " + kapiSayisi + " kapı, il kodu: " + ilKodu();
    }
}