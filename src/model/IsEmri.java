package model;

import exception.GecersizDegerException;
import util.Formatlayici;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Servise gelen bir araç için açılan iş emrini temsil eder.
 * <p>
 * Bir iş emri hangi araca ({@code plaka}) açıldığını, işi hangi ustanın
 * yaptığını, müşterinin şikayetini, açılış tarihini, işin hangi aşamada
 * olduğunu ({@code durum}) ve faturaya yazılacak kalemleri tutar.
 * <p>
 * İş emri numaraları ("IE001", "IE002"...) static bir sayaç ile otomatik
 * üretilir. Dosyadan yüklenen iş emirlerinde sayaç, okunan en büyük numaraya
 * çekilir; böylece yeni açılan iş emirlerinin numaraları çakışmaz.
 */
public class IsEmri implements Kayitli {

    /** Üretilen son iş emri numarası. Tüm iş emirleri tarafından paylaşılır. */
    private static int sayac;

    /** İş emrinin benzersiz numarası (örn. "IE007"). Değişmez. */
    private final String isEmriNo;

    /** İş emrinin açıldığı aracın normalize edilmiş plakası (örn. "06ABC123"). Değişmez. */
    private final String plaka;
W
    /** İşi yapan ustanın numarası (örn. "U001"). İş sürerken değişebilir. */
    private String ustaNo;

    /** Müşterinin anlattığı sorun. */
    private String sikayet;

    /** İş emrinin açıldığı gün. Değişmez. */
    private final LocalDate acilisTarihi;

    /** İşin bulunduğu aşama (0-4). */
    private int durum;

    /**
     * Faturaya yazılacak işçilik ve parça kalemleri.
     * <p>
     * final olması listenin başka bir listeyle değiştirilmesini engeller;
     * listenin içine eleman eklemek ise serbesttir.
     */
    private final ArrayList<FaturaKalemi> kalemler;

    /**
     * Yeni bir iş emri açar.
     * <p>
     * Tarih bugünün tarihi, durum 0 (Açık) olarak atanır. Numara, bütün
     * kontroller geçtikten sonra en son üretilir; böylece geçersiz bir
     * girişte sayaç boşa artmaz.
     *
     * @param plaka   aracın plakası (boşluklu veya küçük harfli girilebilir, normalize edilir)
     * @param ustaNo  işi yapacak ustanın numarası
     * @param sikayet müşterinin anlattığı sorun
     * @throws GecersizDegerException plaka geçersizse, usta numarası veya şikayet boşsa
     */
    public IsEmri(String plaka, String ustaNo, String sikayet) {
        if (!Formatlayici.plakaGecerliMi(plaka)) {
            throw new GecersizDegerException("Geçersiz plaka: " + plaka);
        }
        this.plaka = Formatlayici.plakaNormalizeEt(plaka);
        this.acilisTarihi = LocalDate.now();
        this.durum = 0;
        this.kalemler = new ArrayList<>();
        setUstaNo(ustaNo);
        setSikayet(sikayet);
        this.isEmriNo = yeniNoUret();
    }

    /**
     * Dosyadan okunan bilgilerle iş emrini yeniden oluşturur.
     * <p>
     * Numara, tarih ve durum dosyada yazdığı gibi atanır. Sayaç, okunan
     * numaradan küçükse ona eşitlenir. Örnek: dosyadan "IE007" okunduktan
     * sonra açılan yeni iş emri "IE008" olur.
     *
     * @param isEmriNo     iş emri numarası ("IE" ile başlamalı)
     * @param plaka        aracın plakası
     * @param ustaNo       işi yapan ustanın numarası
     * @param sikayet      müşterinin anlattığı sorun
     * @param acilisTarihi iş emrinin açıldığı tarih
     * @param durum        işin aşaması (0-4)
     * @throws GecersizDegerException değerlerden herhangi biri geçersizse
     */
    public IsEmri(String isEmriNo, String plaka, String ustaNo, String sikayet,
                  LocalDate acilisTarihi, int durum) {
        if (isEmriNo == null || !isEmriNo.startsWith("IE")) {
            throw new GecersizDegerException("Geçersiz iş emri numarası: " + isEmriNo);
        }
        int no;
        try {
            no = Integer.parseInt(isEmriNo.substring(2));
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("Geçersiz iş emri numarası: " + isEmriNo);
        }

        if (!Formatlayici.plakaGecerliMi(plaka)) {
            throw new GecersizDegerException("Geçersiz plaka: " + plaka);
        }
        if (acilisTarihi == null) {
            throw new GecersizDegerException("Açılış tarihi boş olamaz");
        }
        if (durum < 0 || durum > 4) {
            throw new GecersizDegerException("Durum 0-4 arasında olmalı: " + durum);
        }

        this.isEmriNo = isEmriNo;
        this.plaka = Formatlayici.plakaNormalizeEt(plaka);
        this.acilisTarihi = acilisTarihi;
        this.durum = durum;
        this.kalemler = new ArrayList<>();
        setUstaNo(ustaNo);
        setSikayet(sikayet);

        if (no > sayac) {
            sayac = no;
        }
    }

    /**
     * Sayacı bir artırıp yeni iş emri numarasını üretir.
     *
     * @return "IE" + üç haneli sayı (örn. "IE001")
     */
    private static String yeniNoUret() {
        sayac++;
        return String.format("IE%03d", sayac);
    }

    // ---------- Setter'lar ----------

    /**
     * İşi yapan ustanın numarasını atar; kenar boşlukları temizlenir.
     *
     * @param ustaNo usta numarası (örn. "U001")
     * @throws GecersizDegerException numara null veya boşsa
     */
    public void setUstaNo(String ustaNo) {
        if (ustaNo == null || ustaNo.trim().isEmpty()) {
            throw new GecersizDegerException("Usta numarası boş olamaz");
        }
        this.ustaNo = ustaNo.trim();
    }

    /**
     * Müşterinin şikayetini atar; kenar boşlukları temizlenir.
     *
     * @param sikayet şikayet metni
     * @throws GecersizDegerException şikayet null veya boşsa
     */
    public void setSikayet(String sikayet) {
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new GecersizDegerException("Şikayet alanı boş olamaz");
        }
        this.sikayet = sikayet.trim();
    }

    // ---------- Getter'lar ----------
    // kalemler için getter yoktur: liste dışarı verilirse kontrolsüz
    // eleman eklenebilir. Ekleme işi kalemEkle metotlarıyla yapılır.

    /** @return iş emri numarası */
    public String getIsEmriNo() {
        return isEmriNo;
    }

    /** @return aracın plakası */
    public String getPlaka() {
        return plaka;
    }

    /** @return işi yapan ustanın numarası */
    public String getUstaNo() {
        return ustaNo;
    }

    /** @return müşterinin şikayeti */
    public String getSikayet() {
        return sikayet;
    }

    /** @return iş emrinin açıldığı tarih */
    public LocalDate getAcilisTarihi() {
        return acilisTarihi;
    }

    /** @return işin aşaması (0-4) */
    public int getDurum() {
        return durum;
    }

    // ---------- Kayitli arayüzü ----------

    /**
     * @return iş emrinin tekil anahtarı olan numarası
     */
    @Override
    public String getAnahtar() {
        return isEmriNo;
    }

    /**
     * Dosyaya yazılacak satır. 5. adımda doldurulacak.
     *
     * @return şimdilik boş metin
     */
    @Override
    public String dosyaSatiri() {
        return "";
    }

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "IE001 - 06ABC123")
     */
    @Override
    public String kisaOzet() {
        return isEmriNo + " - " + plaka;
    }
}