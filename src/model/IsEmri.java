package model;

import exception.GecersizDegerException;
import util.Formatlayici;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Servise gelen bir araç için açılan iş emrini temsil eder.
 * <p>
 * Bir iş emri hangi araca ({@code plaka}) açıldığını, işi hangi ustanın
 * yaptığını, müşterinin şikayetini, açılış tarihini, işin hangi aşamada
 * olduğunu ({@code durum}) ve faturaya yazılacak kalemleri tutar.
 * <p>
 * Uyguladığı arayüzler:
 * <ul>
 *   <li>{@link Kayitli}: dosyaya kaydedilip geri okunabilir</li>
 *   <li>{@link Faturalanabilir}: kalemlerinden ara toplam, KDV ve genel toplam hesaplanır</li>
 *   <li>{@link Comparable}: açılış tarihine göre (eskiden yeniye) sıralanabilir</li>
 * </ul>
 * İş emri numaraları ("IE001", "IE002"...) static bir sayaç ile otomatik
 * üretilir. Dosyadan yüklenen iş emirlerinde sayaç, okunan en büyük numaraya
 * çekilir; böylece yeni açılan iş emirlerinin numaraları çakışmaz.
 */
public class IsEmri implements Kayitli, Faturalanabilir, Comparable<IsEmri> {

    // ---------- Sabitler ----------

    /**
     * Durum adları. {@code durum} alanı bu dizinin indeksini tutar.
     * Örnek: durum = 1 → DURUMLAR[1] = "İşlemde".
     */
    public static final String[] DURUMLAR = {
            "Açık", "İşlemde", "Parça Bekliyor", "Tamamlandı", "Teslim Edildi"
    };

    /** Durum kodları; geçiş kurallarında sihirli sayılar yerine kullanılır. */
    public static final int ACIK = 0;
    public static final int ISLEMDE = 1;
    public static final int PARCA_BEKLIYOR = 2;
    public static final int TAMAMLANDI = 3;
    public static final int TESLIM_EDILDI = 4;

    /** Dosya satırındaki alan sayısı. */
    private static final int DOSYA_ALAN_SAYISI = 6;

    // ---------- Alanlar ----------

    /** Üretilen son iş emri numarası. Tüm iş emirleri tarafından paylaşılır. */
    private static int sayac;

    /** İş emrinin benzersiz numarası (örn. "IE007"). Değişmez. */
    private final String isEmriNo;

    /** İş emrinin açıldığı aracın normalize edilmiş plakası (örn. "06ABC123"). Değişmez. */
    private final String plaka;

    /** İşi yapan ustanın numarası (örn. "U001"). İş sürerken değişebilir. */
    private String ustaNo;

    /** Müşterinin anlattığı sorun. */
    private String sikayet;

    /** İş emrinin açıldığı gün. Değişmez. */
    private final LocalDate acilisTarihi;

    /** İşin bulunduğu aşama (0-4), {@link #DURUMLAR} dizisinin indeksi. */
    private int durum;

    /**
     * Faturaya yazılacak işçilik ve parça kalemleri.
     * <p>
     * final olması listenin başka bir listeyle değiştirilmesini engeller;
     * listenin içine eleman eklemek ise serbesttir.
     */
    private final ArrayList<FaturaKalemi> kalemler;

    /** Durum değişikliklerinin sırayla tutulduğu geçmiş. */
    private final ArrayList<DurumKaydi> gecmis;

    // ---------- İç sınıf ----------

    /**
     * Bir durum değişikliğini (eski durum, yeni durum, zaman) kaydeden iç sınıf.
     * <p>
     * static'tir: bir DurumKaydi'nin kendisini oluşturan IsEmri nesnesine
     * erişmesi gerekmez, yalnızca kendi alanlarını tutar. Bu yüzden dış
     * sınıfın nesnesine gizli bir referans taşımaz.
     */
    public static class DurumKaydi {

        private final int eskiDurum;
        private final int yeniDurum;
        private final LocalDateTime zaman;

        /**
         * @param eskiDurum geçişten önceki durum kodu
         * @param yeniDurum geçişten sonraki durum kodu
         */
        public DurumKaydi(int eskiDurum, int yeniDurum) {
            this.eskiDurum = eskiDurum;
            this.yeniDurum = yeniDurum;
            this.zaman = LocalDateTime.now();
        }

        /** @return geçişten önceki durum kodu */
        public int getEskiDurum() {
            return eskiDurum;
        }

        /** @return geçişten sonraki durum kodu */
        public int getYeniDurum() {
            return yeniDurum;
        }

        /** @return geçişin yapıldığı an */
        public LocalDateTime getZaman() {
            return zaman;
        }

        /**
         * @return örn. "2026-12-11 21:30 | Açık -> İşlemde"
         */
        @Override
        public String toString() {
            String tarihSaat = zaman.toLocalDate() + " "
                    + String.format("%02d:%02d", zaman.getHour(), zaman.getMinute());
            return tarihSaat + " | " + DURUMLAR[eskiDurum] + " -> " + DURUMLAR[yeniDurum];
        }
    }

    // ---------- Yapıcılar ----------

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
        this.durum = ACIK;
        this.kalemler = new ArrayList<>();
        this.gecmis = new ArrayList<>();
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
        if (!durumKoduGecerliMi(durum)) {
            throw new GecersizDegerException("Durum 0-" + (DURUMLAR.length - 1)
                    + " arasında olmalı: " + durum);
        }

        this.isEmriNo = isEmriNo;
        this.plaka = Formatlayici.plakaNormalizeEt(plaka);
        this.acilisTarihi = acilisTarihi;
        this.durum = durum;
        this.kalemler = new ArrayList<>();
        this.gecmis = new ArrayList<>();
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

    /**
     * Dosyadan okunan bir satırdan iş emri oluşturur.
     * <p>
     * Biçim: {@code isEmriNo;plaka;ustaNo;sikayet;acilisTarihi;durum}
     * <br>Örnek: {@code IE007;35DEF456;U001;Debriyaj kayıyor;2026-12-01;1}
     * <p>
     * Not: Fatura kalemleri bu satırda tutulmaz.
     *
     * @param satir dosyadan okunan satır
     * @return satırdaki bilgilerle oluşturulmuş iş emri
     * @throws GecersizDegerException satır boşsa, alan sayısı yanlışsa,
     *                                tarih veya durum çevrilemiyorsa ya da bir değer geçersizse
     */
    public static IsEmri satirdanOlustur(String satir) {
        if (satir == null || satir.trim().isEmpty()) {
            throw new GecersizDegerException("İş emri satırı boş olamaz.");
        }
        String[] p = satir.split(";", -1);
        if (p.length != DOSYA_ALAN_SAYISI) {
            throw new GecersizDegerException("İş emri satırı " + DOSYA_ALAN_SAYISI
                    + " alan içermeli: " + satir);
        }
        try {
            return new IsEmri(p[0], p[1], p[2], p[3],
                    LocalDate.parse(p[4]), Integer.parseInt(p[5]));
        } catch (DateTimeParseException e) {
            throw new GecersizDegerException("İş emri satırında tarih hatalı: " + satir);
        } catch (NumberFormatException e) {
            throw new GecersizDegerException("İş emri satırında durum hatalı: " + satir);
        }
    }

    // ---------- Durum yönetimi ----------

    /**
     * Verilen kodun {@link #DURUMLAR} dizisinde bir indeks olup olmadığını kontrol eder.
     *
     * @param kod durum kodu
     * @return 0 ile DURUMLAR.length - 1 arasındaysa true
     */
    private static boolean durumKoduGecerliMi(int kod) {
        return kod >= 0 && kod < DURUMLAR.length;
    }

    /**
     * Mevcut durumdan verilen duruma geçişe izin verilip verilmediğini söyler.
     * <p>
     * İzin verilen geçişler:
     * <pre>
     * Açık (0)           → İşlemde (1)
     * İşlemde (1)        → Parça Bekliyor (2), Tamamlandı (3)
     * Parça Bekliyor (2) → İşlemde (1)
     * Tamamlandı (3)     → Teslim Edildi (4)
     * Teslim Edildi (4)  → hiçbiri (son durum)
     * </pre>
     *
     * @param yeniDurum gidilmek istenen durum kodu
     * @return geçiş kurallara uygunsa true
     */
    public boolean gecisGecerliMi(int yeniDurum) {
        switch (durum) {
            case ACIK:
                return yeniDurum == ISLEMDE;
            case ISLEMDE:
                return yeniDurum == PARCA_BEKLIYOR || yeniDurum == TAMAMLANDI;
            case PARCA_BEKLIYOR:
                return yeniDurum == ISLEMDE;
            case TAMAMLANDI:
                return yeniDurum == TESLIM_EDILDI;
            default:
                return false;
        }
    }

    /**
     * İş emrini yeni bir duruma geçirir ve geçişi geçmişe kaydeder.
     * <p>
     * Örnek: Açık (0) bir iş emri doğrudan Tamamlandı'ya (3) geçirilemez;
     * önce İşlemde'ye (1) alınmalıdır.
     *
     * @param yeniDurum gidilecek durum kodu (0-4)
     * @throws GecersizDegerException kod geçersizse veya geçiş kurallara uymuyorsa
     */
    public void durumAyarla(int yeniDurum) {
        if (!durumKoduGecerliMi(yeniDurum)) {
            throw new GecersizDegerException("Geçersiz durum kodu: " + yeniDurum);
        }
        if (!gecisGecerliMi(yeniDurum)) {
            throw new GecersizDegerException("Geçersiz durum geçişi: "
                    + DURUMLAR[durum] + " -> " + DURUMLAR[yeniDurum]);
        }
        gecmis.add(new DurumKaydi(durum, yeniDurum));
        durum = yeniDurum;
    }

    /**
     * @return mevcut durumun adı (örn. "İşlemde")
     */
    public String durumAdi() {
        return DURUMLAR[durum];
    }

    /**
     * Durum geçmişini salt okunur olarak döndürür.
     * Dışarıdan bu listeye eleman eklenemez veya silinemez.
     *
     * @return durum değişikliklerinin değiştirilemez listesi
     */
    public List<DurumKaydi> getGecmis() {
        return Collections.unmodifiableList(gecmis);
    }

    // ---------- Fatura kalemleri ----------

    /**
     * Tek bir fatura kalemi ekler.
     *
     * @param kalem eklenecek kalem (IscilikKalemi veya ParcaKalemi)
     * @throws GecersizDegerException kalem null ise veya iş tamamlanmışsa
     */
    public void kalemEkle(FaturaKalemi kalem) {
        if (kalem == null) {
            throw new GecersizDegerException("Kalem boş olamaz");
        }
        if (durum >= TAMAMLANDI) {
            throw new GecersizDegerException("Tamamlanmış iş emrine kalem eklenemez: " + isEmriNo);
        }
        kalemler.add(kalem);
    }

    /**
     * Birden fazla kalemi tek seferde ekler (kalemEkle'nin aşırı yüklenmiş hâli).
     * <p>
     * {@code List<? extends FaturaKalemi>} sayesinde {@code List<IscilikKalemi>}
     * veya {@code List<ParcaKalemi>} da verilebilir.
     *
     * @param yeniKalemler eklenecek kalemler
     * @throws GecersizDegerException liste null ise, içinde null kalem varsa veya iş tamamlanmışsa
     */
    public void kalemEkle(List<? extends FaturaKalemi> yeniKalemler) {
        if (yeniKalemler == null) {
            throw new GecersizDegerException("Kalem listesi boş olamaz");
        }
        for (FaturaKalemi k : yeniKalemler) {
            kalemEkle(k);
        }
    }

    /**
     * Kalemleri salt okunur olarak döndürür (fatura yazdırmak için).
     * Dışarıdan bu listeye eleman eklenemez; ekleme kalemEkle ile yapılır.
     *
     * @return kalemlerin değiştirilemez listesi
     */
    public List<FaturaKalemi> getKalemler() {
        return Collections.unmodifiableList(kalemler);
    }

    /** @return iş emrindeki kalem sayısı */
    public int kalemSayisi() {
        return kalemler.size();
    }

    // ---------- Faturalanabilir arayüzü ----------
    /**
     * Bir tutarı kuruş hassasiyetine (2 basamak) yuvarlar.
     * float KDV oranından gelen küçük hassasiyet hatalarını temizler.
     * Örnek: 1200.0000029802322 → 1200.0
     *
     * @param tutar yuvarlanacak tutar
     * @return 2 basamağa yuvarlanmış tutar
     */
    private static double yuvarla(double tutar) {
        return Math.round(tutar * 100) / 100.0;
    }

    /**
     * Kalemlerin KDV hariç tutarlarını toplar.
     * <p>
     * Her kalemde {@code tutar()} çağrılır; kalemin IscilikKalemi mi
     * ParcaKalemi mi olduğuna göre doğru hesap çalışır (polimorfizm).
     *
     * @return KDV hariç toplam
     */
    @Override
    public double araToplam() {
        double toplam = 0;
        for (FaturaKalemi k : kalemler) {
            toplam += k.tutar();
        }
        return yuvarla(toplam);
    }

    /**
     * @return kalemlerin KDV tutarlarının toplamı
     */
    @Override
    public double kdvToplam() {
        double toplam = 0;
        for (FaturaKalemi k : kalemler) {
            toplam += k.kdvTutari();
        }
        return yuvarla(toplam);
    }

    /**
     * @return KDV dahil genel toplam
     */
    @Override
    public double genelToplam() {
        double toplam = 0;
        for (FaturaKalemi k : kalemler) {
            toplam += k.toplamTutar();
        }
        return yuvarla(toplam);
    }

    /**
     * İş emrinin faturasını yazdırılabilir metin olarak hazırlar.
     * Kalemler sırayla listelenir, ardından ara toplam, KDV ve genel toplam yazılır.
     *
     * @return fatura metni
     */
    @Override
    public String faturaMetni() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== FATURA ==========\n");
        sb.append("İş emri : ").append(isEmriNo).append("\n");
        sb.append("Plaka   : ").append(plaka).append("\n");
        sb.append("Tarih   : ").append(acilisTarihi).append("\n");
        sb.append("Durum   : ").append(durumAdi()).append("\n");
        sb.append("----------------------------\n");

        if (kalemler.isEmpty()) {
            sb.append("Faturada kalem yok.\n");
        } else {
            for (int i = 0; i < kalemler.size(); i++) {
                FaturaKalemi k = kalemler.get(i);
                String tur = (k.kalemTipi() == 'I') ? "İşçilik" : "Parça";
                sb.append(i + 1).append(". ")
                        .append(String.format("%-8s", tur))
                        .append(k.getAciklama())
                        .append(" -> ").append(Formatlayici.paraFormatla(k.tutar())).append("\n");
            }
        }

        sb.append("----------------------------\n");
        sb.append("Ara toplam : ").append(Formatlayici.paraFormatla(araToplam())).append("\n");
        sb.append("KDV        : ").append(Formatlayici.paraFormatla(kdvToplam())).append("\n");
        sb.append("GENEL TOPLAM: ").append(Formatlayici.paraFormatla(genelToplam(), true)).append("\n");
        sb.append("============================");
        return sb.toString();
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
     * <p>
     * Şikayet ';' içeremez, çünkü dosya satırında alanlar ';' ile ayrılır.
     *
     * @param sikayet şikayet metni
     * @throws GecersizDegerException şikayet null, boş veya ';' içeriyorsa
     */
    public void setSikayet(String sikayet) {
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new GecersizDegerException("Şikayet alanı boş olamaz");
        }
        if (sikayet.contains(";")) {
            throw new GecersizDegerException("Şikayet ';' karakteri içeremez");
        }
        this.sikayet = sikayet.trim();
    }

    // ---------- Getter'lar ----------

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

    // ---------- Comparable ----------

    /**
     * İş emirlerinin doğal sırası: önce açılış tarihine göre (eskiden yeniye),
     * tarihler aynıysa numaraya göre.
     * <p>
     * Örnek: 2026-12-01 tarihli IE007, 2026-12-05 tarihli IE003'ten önce gelir.
     * Bu sayede {@code Collections.sort(liste)} iş emirlerini kronolojik sıralar.
     *
     * @param diger karşılaştırılacak iş emri
     * @return bu önce geliyorsa negatif, sonra geliyorsa pozitif, eşitse 0
     */
    @Override
    public int compareTo(IsEmri diger) {
        int sonuc = acilisTarihi.compareTo(diger.acilisTarihi);
        if (sonuc != 0) {
            return sonuc;
        }
        return isEmriNo.compareTo(diger.isEmriNo);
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
     * İş emrini dosyaya yazılacak satıra çevirir.
     * Örnek: {@code IE007;35DEF456;U001;Debriyaj kayıyor;2026-12-01;1}
     *
     * @return alanları ';' ile ayrılmış satır
     */
    @Override
    public String dosyaSatiri() {
        return isEmriNo + ";" + plaka + ";" + ustaNo + ";" + sikayet + ";"
                + acilisTarihi + ";" + durum;
    }

    /**
     * @return listelerde gösterilecek kısa açıklama (örn. "IE001 - 06ABC123 (İşlemde)")
     */
    @Override
    public String kisaOzet() {
        return isEmriNo + " - " + plaka + " (" + durumAdi() + ")";
    }

    /**
     * @return iş emrinin okunaklı metin hâli
     */
    @Override
    public String toString() {
        return "IsEmri[" + isEmriNo + ", " + plaka + ", usta: " + ustaNo
                + ", şikayet: " + sikayet + ", açılış: " + acilisTarihi
                + ", durum: " + durumAdi() + ", kalem: " + kalemler.size() + "]";
    }
}