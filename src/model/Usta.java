package model;

import exception.GecersizDegerException;

/**
 * Serviste çalışan bir ustayı temsil eder.
 * <p>
 * Her ustanın sistem tarafından üretilen tekil bir numarası vardır
 * (U001, U002, ...). İş emirleri ustaya bu numara üzerinden atanır.
 * İşçilik ücreti, ustanın saatlik ücreti üzerinden hesaplanır.
 * <p>
 * Tüm alanlar setter'lar üzerinden atanır; kurala aykırı bir değerde
 * {@link GecersizDegerException} fırlatılır.
 */
public class Usta implements Kayitli {

    /** Saatlik ücretin üst sınırı (TL). */
    public static final double MAKS_SAATLIK_UCRET = 5000.0;

    /** Deneyim yılının üst sınırı. */
    private static final byte MAKS_DENEYIM_YILI = 50;

    /** Dosya satırındaki alan sayısı (ustaNo;adSoyad;uzmanlik;saatlikUcret;deneyimYili;aktif). */
    private static final int DOSYA_ALAN_SAYISI = 6;

    /** Şimdiye kadar üretilen en büyük usta numarası; tüm ustalar paylaşır. */
    private static int sayac = 0;

    /** Ustanın tekil numarası (örn. "U001"). Oluşturulduktan sonra değişmez. */
    private final String ustaNo;

    /** Ustanın adı ve soyadı. */
    private String adSoyad;

    /** Ustanın uzmanlık alanı (örn. "Motor", "Elektrik", "Kaporta"). */
    private String uzmanlik;

    /** Ustanın saatlik işçilik ücreti (TL). */
    private double saatlikUcret;

    /** Ustanın deneyim yılı (0-50). */
    private byte deneyimYili;

    /** Usta şu an aktif olarak çalışıyorsa true; işten ayrıldıysa false. */
    private boolean aktif;

    // ---------- Yapıcılar ----------

    /**
     * Deneyim yılı belirtilmeden yeni bir usta oluşturur; deneyim yılı 0 kabul edilir.
     * Dört parametreli yapıcıyı {@code this(...)} ile çağırır.
     * <p>
     * {@code (byte) 0}: 0 sabiti varsayılan olarak int'tir; byte parametreye
     * verilebilmesi için açık (explicit) tip dönüşümü yapılır.
     *
     * @param adSoyad      ustanın adı ve soyadı
     * @param uzmanlik     uzmanlık alanı
     * @param saatlikUcret saatlik işçilik ücreti (TL)
     */
    public Usta(String adSoyad, String uzmanlik, double saatlikUcret) {
        this(adSoyad, uzmanlik, saatlikUcret, (byte) 0);
    }

    /**
     * Yeni bir usta oluşturur. Usta numarası otomatik üretilir,
     * usta aktif olarak başlar.
     * <p>
     * Numara, tüm alanlar doğrulandıktan sonra en son üretilir; geçersiz
     * bir değer yüzünden oluşturulamayan usta numara harcamaz.
     *
     * @param adSoyad      ustanın adı ve soyadı
     * @param uzmanlik     uzmanlık alanı
     * @param saatlikUcret saatlik işçilik ücreti (TL)
     * @param deneyimYili  deneyim yılı (0-50)
     * @throws GecersizDegerException alanlardan biri kurala aykırıysa
     */
    public Usta(String adSoyad, String uzmanlik, double saatlikUcret, byte deneyimYili) {
        setAdSoyad(adSoyad);
        setUzmanlik(uzmanlik);
        setSaatlikUcret(saatlikUcret);
        setDeneyimYili(deneyimYili);
        setAktif(true);
        this.ustaNo = yeniNoUret();
    }

    /**
     * Dosyadan okunan bir ustayı mevcut numarasıyla oluşturur.
     * Numaradaki sayı sayaçtan büyükse sayaç güncellenir; böylece sonradan
     * eklenen ustalar var olan numaralarla çakışmaz.
     *
     * @param ustaNo       dosyadaki usta numarası (örn. "U003")
     * @param adSoyad      ustanın adı ve soyadı
     * @param uzmanlik     uzmanlık alanı
     * @param saatlikUcret saatlik işçilik ücreti (TL)
     * @param deneyimYili  deneyim yılı (0-50)
     * @param aktif        usta aktifse true
     * @throws GecersizDegerException numara veya alanlardan biri geçersizse
     */
    public Usta(String ustaNo, String adSoyad, String uzmanlik, double saatlikUcret,
                byte deneyimYili, boolean aktif) {
        if (ustaNo == null || ustaNo.length() < 2 || !ustaNo.startsWith("U")) {
            throw new GecersizDegerException("Geçersiz usta numarası: " + ustaNo);
        }
        int numara;
        try {
            numara = Integer.parseInt(ustaNo.substring(1));
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("Geçersiz usta numarası: " + ustaNo);
        }
        this.ustaNo = ustaNo;
        if (numara > sayac) {
            sayac = numara;
        }
        setAdSoyad(adSoyad);
        setUzmanlik(uzmanlik);
        setSaatlikUcret(saatlikUcret);
        setDeneyimYili(deneyimYili);
        setAktif(aktif);
    }

    /**
     * Sıradaki usta numarasını üretir (U001, U002, ...).
     *
     * @return yeni usta numarası
     */
    public static String yeniNoUret() {
        sayac++;
        return String.format("U%03d", sayac);
    }

    /**
     * Dosyadaki tek bir satırdan usta nesnesi oluşturur.
     * {@link #dosyaSatiri()} metodunun tersidir.
     * <p>
     * Örnek satır: {@code U001;Mehmet Demir;Motor;450.0;12;true}
     *
     * @param satir ';' ile ayrılmış usta satırı
     * @return satırdan oluşturulan usta
     * @throws GecersizDegerException satır biçimi veya içindeki değerler geçersizse
     */
    public static Usta satirdanOlustur(String satir) {
        if (satir == null) {
            throw new GecersizDegerException("Usta satırı boş olamaz");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != DOSYA_ALAN_SAYISI) {
            throw new GecersizDegerException("Hatalı usta satırı (" + parcalar.length
                    + " alan var, " + DOSYA_ALAN_SAYISI + " olmalı): " + satir);
        }
        double ucret;
        byte deneyim;
        try {
            ucret = Double.parseDouble(parcalar[3]);
            deneyim = Byte.parseByte(parcalar[4]);
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("Hatalı sayısal değer içeren usta satırı: " + satir);
        }
        // Boolean.parseBoolean hata fırlatmaz; "true" dışındaki her değeri false sayar
        boolean aktifMi = Boolean.parseBoolean(parcalar[5]);
        return new Usta(parcalar[0], parcalar[1], parcalar[2], ucret, deneyim, aktifMi);
    }

    // ---------- Getter metotları ----------

    /** @return usta numarası (örn. "U001") */
    public String getUstaNo() {
        return ustaNo;
    }

    /** @return ustanın adı ve soyadı */
    public String getAdSoyad() {
        return adSoyad;
    }

    /** @return ustanın uzmanlık alanı */
    public String getUzmanlik() {
        return uzmanlik;
    }

    /** @return saatlik işçilik ücreti (TL) */
    public double getSaatlikUcret() {
        return saatlikUcret;
    }

    /** @return deneyim yılı */
    public byte getDeneyimYili() {
        return deneyimYili;
    }

    /**
     * boolean alanların getter'ı Java'da "is" ile başlar.
     *
     * @return usta aktifse true
     */
    public boolean isAktif() {
        return aktif;
    }

    // ---------- Setter metotları (ustaNo final olduğu için setter'ı yok) ----------

    /**
     * Ustanın adını ve soyadını atar; kenar boşlukları temizlenir.
     *
     * @param adSoyad ustanın adı ve soyadı
     * @throws GecersizDegerException değer null veya boşsa
     */
    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new GecersizDegerException("Usta adı soyadı boş olamaz");
        }
        this.adSoyad = adSoyad.trim();
    }

    /**
     * Ustanın uzmanlık alanını atar; kenar boşlukları temizlenir.
     *
     * @param uzmanlik uzmanlık alanı
     * @throws GecersizDegerException değer null veya boşsa
     */
    public void setUzmanlik(String uzmanlik) {
        if (uzmanlik == null || uzmanlik.trim().isEmpty()) {
            throw new GecersizDegerException("Uzmanlık alanı boş olamaz");
        }
        this.uzmanlik = uzmanlik.trim();
    }

    /**
     * Ustanın saatlik ücretini atar.
     *
     * @param saatlikUcret saatlik ücret (0'dan büyük, en fazla 5000 TL)
     * @throws GecersizDegerException ücret aralık dışındaysa
     */
    public void setSaatlikUcret(double saatlikUcret) {
        if (saatlikUcret <= 0 || saatlikUcret > MAKS_SAATLIK_UCRET) {
            throw new GecersizDegerException("Saatlik ücret 0'dan büyük ve en fazla "
                    + MAKS_SAATLIK_UCRET + " TL olmalı: " + saatlikUcret);
        }
        this.saatlikUcret = saatlikUcret;
    }

    /**
     * Ustanın deneyim yılını atar.
     *
     * @param deneyimYili deneyim yılı (0-50)
     * @throws GecersizDegerException değer aralık dışındaysa
     */
    public void setDeneyimYili(byte deneyimYili) {
        if (deneyimYili < 0 || deneyimYili > MAKS_DENEYIM_YILI) {
            throw new GecersizDegerException("Deneyim yılı 0-" + MAKS_DENEYIM_YILI
                    + " arasında olmalı: " + deneyimYili);
        }
        this.deneyimYili = deneyimYili;
    }

    /**
     * Ustanın aktiflik durumunu atar. Herhangi bir kısıt yoktur.
     *
     * @param aktif usta aktifse true, işten ayrıldıysa false
     */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    // ---------- Kayitli arayüzü ----------

    /**
     * @return ustanın tekil anahtarı olan usta numarası
     */
    @Override
    public String getAnahtar() {
        return ustaNo;
    }

    /**
     * Ustayı dosyaya yazılacak tek satıra çevirir.
     * Örnek: {@code U001;Mehmet Demir;Motor;450.0;12;true}
     *
     * @return alanları ';' ile ayrılmış satır
     */
    @Override
    public String dosyaSatiri() {
        return ustaNo + ";" + adSoyad + ";" + uzmanlik + ";" + saatlikUcret + ";"
                + deneyimYili + ";" + aktif;
    }

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "U001 - Mehmet Demir (Motor)")
     */
    @Override
    public String kisaOzet() {
        return ustaNo + " - " + adSoyad + " (" + uzmanlik + ")";
    }

    /**
     * @return ustanın tüm bilgilerini içeren okunaklı metin
     */
    @Override
    public String toString() {
        return "Usta[" + ustaNo + ", " + adSoyad + ", " + uzmanlik
                + ", saatlik: " + saatlikUcret + " TL"
                + ", deneyim: " + deneyimYili + " yıl"
                + ", " + (aktif ? "aktif" : "pasif") + "]";
    }
}