package model;

import exception.GecersizDegerException;
import util.Formatlayici;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Araç servisine kayıtlı bir müşteriyi temsil eder.
 * <p>
 * Her müşterinin sistem tarafından üretilen tekil bir numarası vardır
 * (M001, M002, ...). Müşterinin araçları ve iş emirleri bu numara
 * üzerinden müşteriye bağlanır.
 * <p>
 * Tüm alanlar setter'lar üzerinden atanır; böylece doğrulama kuralları
 * hem yapıcılarda hem de sonradan yapılan güncellemelerde uygulanır.
 * Kurala aykırı bir değerde {@link GecersizDegerException} fırlatılır.
 */
public class Musteri implements Kayitli {

    /** Dosya satırındaki alan sayısı (musteriNo;ad;soyad;telefon;email;kayitTarihi). */
    private static final int DOSYA_ALAN_SAYISI = 6;

    /** Şimdiye kadar üretilen en büyük müşteri numarası; tüm müşteriler paylaşır. */
    private static int sayac = 0;

    /** Müşterinin tekil numarası (örn. "M001"). Oluşturulduktan sonra değişmez. */
    private final String musteriNo;

    /** Müşterinin adı. */
    private String ad;

    /** Müşterinin soyadı. */
    private String soyad;

    /** 11 haneli, 0 ile başlayan telefon numarası. */
    private String telefon;

    /** E-posta adresi; boş olabilir. */
    private String email;

    /** Müşterinin sisteme kaydedildiği tarih. */
    private LocalDate kayitTarihi;

    // ---------- Yapıcılar ----------

    /**
     * E-postası olmayan yeni bir müşteri oluşturur.
     * Dört parametreli yapıcıyı {@code this(...)} ile çağırır.
     *
     * @param ad      müşterinin adı
     * @param soyad   müşterinin soyadı
     * @param telefon 11 haneli telefon numarası
     */
    public Musteri(String ad, String soyad, String telefon) {
        this(ad, soyad, telefon, "");
    }

    /**
     * Yeni bir müşteri oluşturur. Müşteri numarası otomatik üretilir,
     * kayıt tarihi bugün olarak atanır.
     * <p>
     * Numara, tüm alanlar doğrulandıktan sonra en son üretilir. Böylece
     * geçersiz bir değer yüzünden oluşturulamayan müşteri numara harcamaz
     * ve numaralarda boşluk oluşmaz.
     *
     * @param ad      müşterinin adı
     * @param soyad   müşterinin soyadı
     * @param telefon 11 haneli telefon numarası
     * @param email   e-posta adresi (boş olabilir)
     * @throws GecersizDegerException alanlardan biri kurala aykırıysa
     */
    public Musteri(String ad, String soyad, String telefon, String email) {
        setAd(ad);
        setSoyad(soyad);
        setTelefon(telefon);
        setEmail(email);
        setKayitTarihi(LocalDate.now());
        this.musteriNo = yeniNoUret();
    }

    /**
     * Dosyadan okunan bir müşteriyi mevcut numarası ve kayıt tarihiyle oluşturur.
     * Numaradaki sayı sayaçtan büyükse sayaç güncellenir; böylece sonradan
     * eklenen müşteriler var olan numaralarla çakışmaz.
     *
     * @param musteriNo   dosyadaki müşteri numarası (örn. "M007")
     * @param ad          müşterinin adı
     * @param soyad       müşterinin soyadı
     * @param telefon     11 haneli telefon numarası
     * @param email       e-posta adresi (boş olabilir)
     * @param kayitTarihi müşterinin kayıt tarihi
     * @throws GecersizDegerException numara veya alanlardan biri geçersizse
     */
    public Musteri(String musteriNo, String ad, String soyad, String telefon,
                   String email, LocalDate kayitTarihi) {
        if (musteriNo == null || musteriNo.length() < 2 || !musteriNo.startsWith("M")) {
            throw new GecersizDegerException("Geçersiz müşteri numarası: " + musteriNo);
        }
        int numara;
        try {
            numara = Integer.parseInt(musteriNo.substring(1));
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("Geçersiz müşteri numarası: " + musteriNo);
        }
        this.musteriNo = musteriNo;
        if (numara > sayac) {
            sayac = numara;
        }
        setAd(ad);
        setSoyad(soyad);
        setTelefon(telefon);
        setEmail(email);
        setKayitTarihi(kayitTarihi);
    }

    /**
     * Sıradaki müşteri numarasını üretir (M001, M002, ...).
     *
     * @return yeni müşteri numarası
     */
    public static String yeniNoUret() {
        sayac++;
        return String.format("M%03d", sayac);
    }

    /**
     * Dosyadaki tek bir satırdan müşteri nesnesi oluşturur.
     * {@link #dosyaSatiri()} metodunun tersidir.
     * <p>
     * Örnek satır: {@code M001;Ahmet;Yılmaz;05321234567;ahmet@mail.com;2026-11-28}
     *
     * @param satir ';' ile ayrılmış müşteri satırı
     * @return satırdan oluşturulan müşteri
     * @throws GecersizDegerException satır biçimi veya içindeki değerler geçersizse
     */
    public static Musteri satirdanOlustur(String satir) {
        if (satir == null) {
            throw new GecersizDegerException("Müşteri satırı boş olamaz");
        }
        // -1: sondaki boş alanlar da (örn. boş e-posta) korunsun diye
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != DOSYA_ALAN_SAYISI) {
            throw new GecersizDegerException("Hatalı müşteri satırı (" + parcalar.length
                    + " alan var, " + DOSYA_ALAN_SAYISI + " olmalı): " + satir);
        }
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(parcalar[5]);
        } catch (DateTimeParseException e) {
            throw new GecersizDegerException("Hatalı kayıt tarihi: " + parcalar[5]);
        }
        return new Musteri(parcalar[0], parcalar[1], parcalar[2], parcalar[3], parcalar[4], tarih);
    }

    // ---------- Getter metotları ----------

    /** @return müşteri numarası (örn. "M001") */
    public String getMusteriNo() {
        return musteriNo;
    }

    /** @return müşterinin adı */
    public String getAd() {
        return ad;
    }

    /** @return müşterinin soyadı */
    public String getSoyad() {
        return soyad;
    }

    /** @return müşterinin telefon numarası */
    public String getTelefon() {
        return telefon;
    }

    /** @return müşterinin e-posta adresi; yoksa boş metin */
    public String getEmail() {
        return email;
    }

    /** @return müşterinin kayıt tarihi */
    public LocalDate getKayitTarihi() {
        return kayitTarihi;
    }

    // ---------- Setter metotları (musteriNo final olduğu için setter'ı yok) ----------

    /**
     * Müşterinin adını atar; kenar boşlukları temizlenir.
     *
     * @param ad müşterinin adı
     * @throws GecersizDegerException ad null veya boşsa
     */
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Ad boş olamaz");
        }
        this.ad = ad.trim();
    }

    /**
     * Müşterinin soyadını atar; kenar boşlukları temizlenir.
     *
     * @param soyad müşterinin soyadı
     * @throws GecersizDegerException soyad null veya boşsa
     */
    public void setSoyad(String soyad) {
        if (soyad == null || soyad.trim().isEmpty()) {
            throw new GecersizDegerException("Soyad boş olamaz");
        }
        this.soyad = soyad.trim();
    }

    /**
     * Müşterinin telefon numarasını atar.
     *
     * @param telefon 11 haneli, 0 ile başlayan telefon numarası
     * @throws GecersizDegerException telefon biçimi geçersizse
     */
    public void setTelefon(String telefon) {
        if (!Formatlayici.telefonGecerliMi(telefon)) {
            throw new GecersizDegerException("Geçersiz telefon: " + telefon
                    + " (11 hane olmalı ve 0 ile başlamalı)");
        }
        this.telefon = telefon;
    }

    /**
     * Müşterinin e-posta adresini atar. Boş bırakılabilir; doluysa '@' içermelidir.
     *
     * @param email e-posta adresi (null ise boş metin olarak kaydedilir)
     * @throws GecersizDegerException e-posta dolu ama '@' içermiyorsa
     */
    public void setEmail(String email) {
        if (email == null) {
            email = "";
        }
        email = email.trim();
        if (!email.isEmpty() && !email.contains("@")) {
            throw new GecersizDegerException("Geçersiz e-posta: " + email);
        }
        this.email = email;
    }

    /**
     * Müşterinin kayıt tarihini atar.
     *
     * @param kayitTarihi kayıt tarihi
     * @throws GecersizDegerException tarih null ise
     */
    public void setKayitTarihi(LocalDate kayitTarihi) {
        if (kayitTarihi == null) {
            throw new GecersizDegerException("Kayıt tarihi boş olamaz");
        }
        this.kayitTarihi = kayitTarihi;
    }

    // ---------- Kayitli arayüzü ----------

    /**
     * @return müşterinin tekil anahtarı olan müşteri numarası
     */
    @Override
    public String getAnahtar() {
        return musteriNo;
    }

    /**
     * Müşteriyi dosyaya yazılacak tek satıra çevirir.
     * Örnek: {@code M001;Ahmet;Yılmaz;05321234567;ahmet@mail.com;2026-11-28}
     *
     * @return alanları ';' ile ayrılmış satır
     */
    @Override
    public String dosyaSatiri() {
        return musteriNo + ";" + ad + ";" + soyad + ";" + telefon + ";"
                + email + ";" + kayitTarihi.toString();
    }

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "M001 - Ahmet Yılmaz")
     */
    @Override
    public String kisaOzet() {
        return musteriNo + " - " + ad + " " + soyad;
    }

    /**
     * @return müşterinin tüm bilgilerini içeren okunaklı metin
     */
    @Override
    public String toString() {
        return "Musteri[" + musteriNo + ", " + ad + " " + soyad
                + ", tel: " + telefon
                + ", e-posta: " + (email.isEmpty() ? "-" : email)
                + ", kayıt: " + kayitTarihi + "]";
    }
}