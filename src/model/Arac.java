package model;

import exception.GecersizDegerException;
import util.Formatlayici;

import java.time.LocalDate;

/**
 * Servise gelen tüm araçların ortak özelliklerini tanımlayan soyut üst sınıf.
 * <p>
 * Kalıtım hiyerarşisi:
 * <pre>
 * Arac (abstract)
 * ├── Otomobil
 * │   └── ElektrikliOtomobil
 * └── HafifTicari
 * </pre>
 * Arac soyut olduğu için doğrudan nesnesi oluşturulamaz; yalnızca alt
 * sınıfların nesneleri oluşturulur. İşçilik katsayısı, bakım periyodu ve
 * araç tipi her alt sınıfta farklı olduğu için soyut metot olarak bırakılmıştır.
 * <p>
 * İki araç, plakaları aynıysa eşit kabul edilir ({@link #equals(Object)} ve
 * {@link #hashCode()} plakaya göre override edilmiştir). Bu sayede araçlar
 * HashSet içinde tutulduğunda aynı plaka ikinci kez eklenemez.
 */
public abstract class Arac implements Kayitli {

    /** Aracın plakası (örn. "06ABC123"). Oluşturulduktan sonra değişmez. */
    private final String plaka;

    /** Aracın markası (örn. "Toyota"). */
    private String marka;

    /** Aracın model yılı (1950 - bu yıl). */
    private short modelYili;

    /** Aracın güncel kilometresi. */
    private long kilometre;

    /** Aracın sahibi olan müşterinin numarası (örn. "M001"). */
    private String musteriNo;

    /**
     * Alt sınıfların super(...) ile çağırdığı ortak yapıcı.
     * Plaka doğrulanıp normalize edilerek kaydedilir; diğer alanlar
     * setter'lar üzerinden atanır.
     * <p>
     * protected'tır: Arac soyut olduğu için doğrudan nesnesi oluşturulamaz,
     * bu yapıcıyı yalnızca alt sınıflar çağırabilir.
     *
     * @param plaka     aracın plakası (örn. "06 ABC 123")
     * @param marka     aracın markası
     * @param modelYili model yılı (1950 - bu yıl)
     * @param kilometre güncel kilometre (0 veya daha büyük)
     * @param musteriNo aracın sahibi olan müşterinin numarası
     * @throws GecersizDegerException plaka veya diğer alanlardan biri geçersizse
     */
    protected Arac(String plaka, String marka, short modelYili, long kilometre, String musteriNo) {
        if (!Formatlayici.plakaGecerliMi(plaka)) {
            throw new GecersizDegerException("Geçersiz plaka: " + plaka);
        }
        this.plaka = Formatlayici.plakaNormalizeEt(plaka);
        setMarka(marka);
        setModelYili(modelYili);
        setKilometre(kilometre);
        setMusteriNo(musteriNo);
    }

    // ---------- Getter metotları ----------

    /** @return aracın plakası */
    public String getPlaka() {
        return plaka;
    }

    /** @return aracın markası */
    public String getMarka() {
        return marka;
    }

    /** @return aracın model yılı */
    public short getModelYili() {
        return modelYili;
    }

    /** @return aracın güncel kilometresi */
    public long getKilometre() {
        return kilometre;
    }

    /** @return aracın sahibi olan müşterinin numarası */
    public String getMusteriNo() {
        return musteriNo;
    }

    // ---------- Setter metotları (plaka final olduğu için setter'ı yok) ----------

    /**
     * Aracın sahibi olan müşterinin numarasını atar.
     *
     * @param musteriNo müşteri numarası (örn. "M001")
     * @throws GecersizDegerException numara null veya boşsa
     */
    public void setMusteriNo(String musteriNo) {
        if (musteriNo == null || musteriNo.trim().isEmpty()) {
            throw new GecersizDegerException("Müşteri numarası boş olamaz");
        }
        this.musteriNo = musteriNo.trim();
    }

    /**
     * Aracın markasını atar; kenar boşlukları temizlenir.
     *
     * @param marka aracın markası (örn. "Toyota")
     * @throws GecersizDegerException marka null veya boşsa
     */
    public void setMarka(String marka) {
        if (marka == null || marka.trim().isEmpty()) {
            throw new GecersizDegerException("Marka boş olamaz");
        }
        this.marka = marka.trim();
    }

    /**
     * Aracın model yılını atar.
     *
     * @param modelYili model yılı (1950 - bu yıl)
     * @throws GecersizDegerException yıl aralık dışındaysa
     */
    public void setModelYili(short modelYili) {
        if (modelYili < 1950 || modelYili > LocalDate.now().getYear()) {
            throw new GecersizDegerException("Model yılı 1950-" + LocalDate.now().getYear()
                    + " arasında olmalı: " + modelYili);
        }
        this.modelYili = modelYili;
    }

    /**
     * Aracın güncel kilometresini atar.
     *
     * @param kilometre güncel kilometre (0 veya daha büyük)
     * @throws GecersizDegerException kilometre negatifse
     */
    public void setKilometre(long kilometre) {
        if (kilometre < 0) {
            throw new GecersizDegerException("Kilometre negatif olamaz: " + kilometre);
        }
        this.kilometre = kilometre;
    }

    // ---------- Soyut metotlar (her alt sınıf kendine göre yazar) ----------

    /**
     * İşçilik ücretinin araç tipine göre çarpılacağı katsayı.
     * Örnek: Otomobil 1.0, ElektrikliOtomobil 1.25, HafifTicari 1.15.
     *
     * @return işçilik katsayısı
     */
    public abstract double iscilikKatsayisi();

    /**
     * Aracın kaç kilometrede bir bakıma girmesi gerektiği.
     * Örnek: Otomobil 15000, ElektrikliOtomobil 30000, HafifTicari 10000.
     *
     * @return bakım periyodu (km)
     */
    public abstract int bakimPeriyoduKm();

    /**
     * Aracın dosyada saklanan tip kodu; dosyadan okurken doğru alt sınıfın
     * seçilmesi için kullanılır.
     *
     * @return "OTO", "EV" veya "TICARI"
     */
    public abstract String aracTipi();

    // ---------- Somut metotlar ----------

    /**
     * Son bakımdan bu yana bakım periyodu kadar yol yapılıp yapılmadığını kontrol eder.
     * Bakım periyodu soyut bir metottan alındığı için her araç tipinde
     * kendi periyoduna göre hesaplanır (dinamik bağlama).
     * <p>
     * Örnek: Otomobil (periyot 15000), kilometre 62000, son bakım 45000 →
     * 62000 - 45000 = 17000 ≥ 15000 → true.
     *
     * @param sonBakimKm son bakımın yapıldığı kilometre
     * @return bakım zamanı geldiyse true
     */
    public boolean bakimZamaniGeldiMi(long sonBakimKm) {
        return kilometre - sonBakimKm >= bakimPeriyoduKm();
    }

    /**
     * Plakanın ilk iki hanesindeki il kodunu döndürür (örn. "06ABC123" → "06").
     * <p>
     * protected'tır: il kodu plakanın iç yapısına ait bir ayrıntıdır; alt sınıflar
     * kullanabilir ama dışarıya açılmasına gerek yoktur.
     *
     * @return iki haneli il kodu
     */
    protected String ilKodu() {
        return plaka.substring(0, 2);
    }

    // ---------- Object metotları ----------

    /**
     * İki aracın aynı olup olmadığını plakaya göre belirler.
     * {@code instanceof} ile tür denetimi yapıldıktan sonra güvenli
     * downcasting uygulanır.
     *
     * @param o karşılaştırılacak nesne
     * @return o da bir Arac ise ve plakası aynıysa true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Arac)) {
            return false;
        }
        Arac diger = (Arac) o;
        return plaka.equals(diger.plaka);
    }

    /**
     * equals ile uyumlu olması için yalnızca plakadan hesaplanır;
     * aynı plakalı araçlar HashSet/HashMap'te aynı kutuya düşer.
     *
     * @return plakanın hash kodu
     */
    @Override
    public int hashCode() {
        return plaka.hashCode();
    }

    // ---------- Kayitli arayüzü ----------

    /**
     * @return aracın tekil anahtarı olan plaka
     */
    @Override
    public String getAnahtar() {
        return plaka;
    }

    /**
     * Aracın ortak alanlarını dosyaya yazılacak satıra çevirir.
     * Alt sınıflar super.dosyaSatiri() çağırıp kendi alanlarını sonuna ekler.
     * Örnek: {@code OTO;06ABC123;Toyota;2020;45000;M001}
     *
     * @return alanları ';' ile ayrılmış satır
     */
    @Override
    public String dosyaSatiri() {
        return aracTipi() + ";" + plaka + ";" + marka + ";" + modelYili + ";"
                + kilometre + ";" + musteriNo;
    }

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "06ABC123 - Toyota (2020)")
     */
    @Override
    public String kisaOzet() {
        return plaka + " - " + marka + " (" + modelYili + ")";
    }

    /**
     * Alt sınıflar super.toString() çağırıp kendi bilgilerini ekler.
     *
     * @return aracın ortak bilgilerini içeren okunaklı metin
     */
    @Override
    public String toString() {
        return aracTipi() + "[" + plaka + ", " + marka + ", " + modelYili
                + ", " + kilometre + " km, sahip: " + musteriNo + "]";
    }

    // ---------- Dosyadan okuma (fabrika metodu) ----------

    /**
     * Dosyadan okunan bir satırı, ilk alandaki tip koduna göre doğru alt sınıfın
     * nesnesine çevirir (fabrika metodu).
     * <p>
     * Dönüş tipi {@code Arac} olduğu için çağıran taraf hangi alt sınıfın
     * oluşturulduğunu bilmek zorunda değildir; nesne üzerinde çağrılan
     * {@link #iscilikKatsayisi()} gibi metotlar dinamik bağlama ile doğru
     * alt sınıfın sürümünü çalıştırır.
     * <p>
     * Beklenen biçimler:
     * <pre>
     * OTO;plaka;marka;modelYili;km;musteriNo;kasaTipi;kapiSayisi                     (8 alan)
     * EV;plaka;marka;modelYili;km;musteriNo;kasaTipi;kapiSayisi;bataryaKwh;saglik    (10 alan)
     * TICARI;plaka;marka;modelYili;km;musteriNo;yukKapasitesiKg;kasaliMi             (8 alan)
     * </pre>
     * {@code split(";", -1)} kullanılır; böylece sondaki boş alanlar da diziye
     * dahil edilir ve alan sayısı kontrolü doğru çalışır.
     *
     * @param satir dosyadan okunan satır (örn. "OTO;06ABC123;Toyota;2020;45000;M001;Sedan;4")
     * @return satırdaki bilgilerle oluşturulmuş Otomobil, ElektrikliOtomobil veya HafifTicari nesnesi
     * @throws GecersizDegerException satır boşsa, alan sayısı yanlışsa, tip kodu bilinmiyorsa,
     *                                sayısal bir alan çevrilemiyorsa veya bir değer geçersizse
     */

    public static Arac satirdanOlustur(String satir) {
        if (satir == null || satir.trim().isEmpty()) {
            throw new GecersizDegerException("Araç satırı boş olamaz.");
        }
        String[] p = satir.split(";", -1);

        try {
            switch (p[0]) {
                case "OTO":
                    if (p.length != 8) {
                        throw new GecersizDegerException("Otomobil satırı 8 alan içermeli: " + satir);
                    }
                    return new Otomobil(p[1], p[2],
                            Short.parseShort(p[3]), Long.parseLong(p[4]), p[5],
                            p[6], Byte.parseByte(p[7]));

                case "EV":
                    if (p.length != 10) {
                        throw new GecersizDegerException("Elektrikli otomobil satırı 10 alan içermeli: " + satir);
                    }
                    return new ElektrikliOtomobil(p[1], p[2],
                            Short.parseShort(p[3]), Long.parseLong(p[4]), p[5],
                            p[6], Byte.parseByte(p[7]),
                            Float.parseFloat(p[8]), Integer.parseInt(p[9]));

                case "TICARI":
                    if (p.length != 8) {
                        throw new GecersizDegerException("Ticari araç satırı 8 alan içermeli: " + satir);
                    }
                    return new HafifTicari(p[1], p[2],
                            Short.parseShort(p[3]), Long.parseLong(p[4]), p[5],
                            Integer.parseInt(p[6]), Boolean.parseBoolean(p[7]));

                default:
                    throw new GecersizDegerException("Bilinmeyen araç tipi: " + p[0]);
            }
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("Araç satırında sayısal alan hatalı: " + satir);
        }
    }
}