package model;

import exception.GecersizDegerException;

/**
 * Hafif ticari araçları (panelvan, kamyonet vb.) temsil eder.
 * <p>
 * Doğrudan {@link Arac} sınıfından türer. Araç bilgilerine ek olarak
 * yük kapasitesini ve aracın kasalı olup olmadığını tutar.
 * <p>
 * Ticari araçlar yoğun kullanıldığı için işçilik katsayısı otomobilden yüksek
 * (1.15), bakım periyodu ise daha kısadır (10.000 km).
 *
 * @see Arac
 */
public class HafifTicari extends Arac {

    /** Yük kapasitesi (kg). 1 ile 3500 arasında olabilir (B sınıfı ehliyet sınırı). */
    private int yukKapasitesiKg;

    /** Aracın yük kasası olup olmadığı. */
    private boolean kasaliMi;

    /**
     * Yeni bir hafif ticari araç oluşturur.
     * <p>
     * İlk beş parametre {@code super(...)} ile {@link Arac} yapıcısına gönderilir,
     * yük kapasitesi ve kasa bilgisi ise setter'lar üzerinden atanır.
     *
     * @param plaka           aracın plakası (boşluklu veya küçük harfli girilebilir, normalize edilir)
     * @param marka           aracın markası
     * @param modelYili       aracın model yılı
     * @param kilometre       aracın güncel kilometresi
     * @param musteriNo       aracın sahibi olan müşterinin numarası
     * @param yukKapasitesiKg yük kapasitesi (kg)
     * @param kasaliMi        araç kasalıysa {@code true}
     * @throws GecersizDegerException herhangi bir değer geçersizse
     */
    public HafifTicari(String plaka, String marka, short modelYili, long kilometre, String musteriNo,
                       int yukKapasitesiKg, boolean kasaliMi) {
        super(plaka, marka, modelYili, kilometre, musteriNo);
        setYukKapasitesiKg(yukKapasitesiKg);
        setKasaliMi(kasaliMi);
    }

    // ---------- Arac'tan gelen soyut metotlar ----------

    /**
     * Ticari araçlar için işçilik katsayısını döndürür.
     * İşçilik ücreti otomobile göre %15 daha yüksektir.
     *
     * @return işçilik katsayısı (1.15)
     */
    @Override
    public double iscilikKatsayisi() {
        return 1.15;
    }

    /**
     * Ticari araçlar yoğun kullanıldığı için bakım periyodu daha kısadır.
     *
     * @return bakım periyodu (10.000 km)
     */
    @Override
    public int bakimPeriyoduKm() {
        return 10000;
    }

    /**
     * Dosya kayıtlarında aracın türünü belirten kısa kodu döndürür.
     *
     * @return {@code "TICARI"}
     */
    @Override
    public String aracTipi() {
        return "TICARI";
    }

    // ---------- Getter ve setter'lar ----------

    /**
     * Aracın kasalı olup olmadığını ayarlar.
     * {@code boolean} yalnızca true/false olabildiği için doğrulama gerekmez.
     *
     * @param kasaliMi araç kasalıysa {@code true}
     */
    public void setKasaliMi(boolean kasaliMi) {
        this.kasaliMi = kasaliMi;
    }

    /**
     * @return araç kasalıysa {@code true}, değilse {@code false}
     */
    public boolean isKasali() {
        return kasaliMi;
    }

    /**
     * Yük kapasitesini ayarlar.
     *
     * @param yukKapasitesiKg yeni yük kapasitesi (kg)
     * @throws GecersizDegerException değer 1'den küçük veya 3500'den büyükse
     */
    public void setYukKapasitesiKg(int yukKapasitesiKg) {
        if (yukKapasitesiKg < 1 || yukKapasitesiKg > 3500) {
            throw new GecersizDegerException("Yük kapasitesi 1 ile 3500 kg arasında olmalıdır: " + yukKapasitesiKg);
        }
        this.yukKapasitesiKg = yukKapasitesiKg;
    }

    /**
     * @return yük kapasitesi (kg)
     */
    public int getYukKapasitesiKg() {
        return yukKapasitesiKg;
    }

    // ---------- Kayıt ve gösterim ----------

    /**
     * Aracı dosyaya yazılacak satır biçimine çevirir.
     * <p>
     * Arac'ın satırının sonuna yük kapasitesi ve kasa bilgisi eklenir.
     * Örnek: {@code TICARI;35DEF456;Ford;2019;98000;M003;1200;true}
     *
     * @return noktalı virgülle ayrılmış dosya satırı
     */
    @Override
    public String dosyaSatiri() {
        return super.dosyaSatiri() + ";" + yukKapasitesiKg + ";" + kasaliMi;
    }

    /**
     * Aracın okunabilir metin hâlini döndürür.
     * Arac bilgilerinin sonuna yük kapasitesi, kasa durumu ve plakanın il
     * kodu eklenir. Kasa durumu ternary operatörüyle ({@code ? :}) metne
     * çevrilir; il kodu Arac'ın {@code protected} {@code ilKodu()} metodundan alınır.
     *
     * @return aracın metin gösterimi
     */
    @Override
    public String toString() {
        return super.toString() + " " + yukKapasitesiKg + " kg yük kapasitesi, "
                + (kasaliMi ? "kasalı" : "kasasız") + ", il kodu: " + ilKodu();
    }
}