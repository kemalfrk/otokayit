package service;

import exception.GecersizDegerException;
import exception.KayitBulunamadiException;
import exception.StokYetersizException;
import model.Arac;
import model.IsEmri;
import model.IscilikKalemi;
import model.Musteri;
import model.Parca;
import model.ParcaKalemi;
import model.Usta;
import util.Formatlayici;
import util.Hesaplayici;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Uygulamanın tüm verilerini tutan ve iş mantığını yürüten merkezi sınıftır.
 * <p>
 * <b>Singleton</b> olarak tasarlanmıştır: yapıcı {@code private} olduğu için
 * dışarıdan nesne oluşturulamaz, tek örneğe {@link #getInstance()} ile
 * ulaşılır. Böylece menü, dosya işlemleri ve otomatik kayıt thread'i aynı
 * verilerle çalışır.
 * <p>
 * Koleksiyonlar:
 * <ul>
 *   <li>Müşteri, usta ve iş emirleri: {@link Depo} (generic)</li>
 *   <li>Araçlar: {@link HashSet}; {@code Arac} sınıfı plakaya göre
 *       {@code equals/hashCode} tanımladığı için aynı plaka iki kez eklenemez</li>
 *   <li>Araç geçmişi: {@code Map<String, List<IsEmri>>} (iç içe koleksiyon)</li>
 *   <li>Parçalar: {@link StokYonetimi} (TreeMap)</li>
 * </ul>
 * Veriyi değiştiren metotlar {@code synchronized} tanımlanmıştır; otomatik
 * kayıt thread'i kaydederken menüden yapılan bir değişiklikle çakışmaz.
 */
public class ServisMerkezi {

    /** Sınıfın tek örneği; ilk {@link #getInstance()} çağrısında oluşturulur. */
    private static ServisMerkezi instance;

    /** Kayıtlı müşteriler (müşteri no → müşteri). */
    private final Depo<Musteri> musteriler = new Depo<>();

    /** Kayıtlı ustalar (usta no → usta). */
    private final Depo<Usta> ustalar = new Depo<>();

    /** Kayıtlı araçlar; plakaya göre tekil tutulur. */
    private final Set<Arac> araclar = new HashSet<>();

    /** Tüm iş emirleri (iş emri no → iş emri). */
    private final Depo<IsEmri> isEmirleri = new Depo<>();

    /** Plaka → o araca açılmış iş emirleri. */
    private final Map<String, List<IsEmri>> aracGecmisi = new HashMap<>();

    /** Parça stoğu. */
    private final StokYonetimi stok = new StokYonetimi();

    // ---------- Singleton ----------

    /** Dışarıdan nesne oluşturulmasını engeller. */
    private ServisMerkezi() {
    }

    /**
     * Sınıfın tek örneğini döndürür; henüz oluşturulmadıysa oluşturur.
     *
     * @return tek {@code ServisMerkezi} örneği
     */
    public static synchronized ServisMerkezi getInstance() {
        if (instance == null) {
            instance = new ServisMerkezi();
        }
        return instance;
    }

    // ---------- Müşteri ----------

    /**
     * Yeni müşteri ekler.
     *
     * @param m eklenecek müşteri
     * @throws GecersizDegerException aynı numarayla müşteri varsa
     */
    public synchronized void musteriEkle(Musteri m) {
        musteriler.ekle(m);
    }

    /**
     * @param musteriNo aranan müşteri numarası (örn. "M001")
     * @return bulunan müşteri
     * @throws KayitBulunamadiException müşteri yoksa
     */
    public Musteri musteriBul(String musteriNo) throws KayitBulunamadiException {
        return musteriler.bul(musteriNo.trim().toUpperCase(Locale.ROOT));
    }

    /** @return tüm müşteriler */
    public List<Musteri> tumMusteriler() {
        return musteriler.tumu();
    }

    // ---------- Usta ----------

    /**
     * Yeni usta ekler.
     *
     * @param u eklenecek usta
     * @throws GecersizDegerException aynı numarayla usta varsa
     */
    public synchronized void ustaEkle(Usta u) {
        ustalar.ekle(u);
    }

    /**
     * @param ustaNo aranan usta numarası (örn. "U001")
     * @return bulunan usta
     * @throws KayitBulunamadiException usta yoksa
     */
    public Usta ustaBul(String ustaNo) throws KayitBulunamadiException {
        return ustalar.bul(ustaNo.trim().toUpperCase(Locale.ROOT));
    }

    /** @return tüm ustalar */
    public List<Usta> tumUstalar() {
        return ustalar.tumu();
    }

    // ---------- Araç ----------

    /**
     * Yeni araç kaydeder. Aracın sahibi kayıtlı bir müşteri olmalıdır.
     * <p>
     * {@code HashSet.add()} aynı plakalı araç zaten varsa {@code false} döndürür;
     * bu, {@code Arac} sınıfındaki plakaya göre {@code equals/hashCode} sayesinde olur.
     *
     * @param a kaydedilecek araç
     * @return araç eklendiyse {@code true}, plaka zaten kayıtlıysa {@code false}
     * @throws KayitBulunamadiException aracın sahibi olan müşteri yoksa
     */
    public synchronized boolean aracKaydet(Arac a) throws KayitBulunamadiException {
        musteriBul(a.getMusteriNo());
        return araclar.add(a);
    }

    /**
     * Plakaya göre aracı bulur. Liste for-each ile dolaşılır, araç bulununca
     * {@code break} ile döngüden çıkılır.
     *
     * @param plaka aranan plaka (boşluklu ya da küçük harfli yazılabilir)
     * @return bulunan araç
     * @throws KayitBulunamadiException araç yoksa
     */
    public Arac aracBul(String plaka) throws KayitBulunamadiException {
        String aranan = Formatlayici.plakaNormalizeEt(plaka);
        Arac bulunan = null;
        for (Arac a : araclar) {
            if (a.getPlaka().equalsIgnoreCase(aranan)) {
                bulunan = a;
                break;
            }
        }
        if (bulunan == null) {
            throw new KayitBulunamadiException("Araç bulunamadı: " + plaka);
        }
        return bulunan;
    }

    /**
     * Bir müşterinin tüm araçlarını bulur ({@link #aracBul(String)} metodunun
     * aşırı yüklenmiş hâli).
     *
     * @param m araçları aranan müşteri
     * @return müşterinin araçları; yoksa boş liste
     */
    public List<Arac> aracBul(Musteri m) {
        List<Arac> sonuc = new ArrayList<>();
        for (Arac a : araclar) {
            if (a.getMusteriNo().equals(m.getMusteriNo())) {
                sonuc.add(a);
            }
        }
        return sonuc;
    }

    /** @return tüm araçlar */
    public List<Arac> tumAraclar() {
        return new ArrayList<>(araclar);
    }

    // ---------- İş emri ----------

    /**
     * Bir araç için iş emri açar ve ustaya atar. İş emri, aracın geçmişine de eklenir.
     *
     * @param plaka   aracın plakası
     * @param ustaNo  işi yapacak ustanın numarası
     * @param sikayet müşterinin şikâyeti
     * @return açılan iş emri
     * @throws KayitBulunamadiException araç ya da usta yoksa
     */
    public synchronized IsEmri isEmriAc(String plaka, String ustaNo, String sikayet)
            throws KayitBulunamadiException {
        Arac a = aracBul(plaka);
        Usta u = ustaBul(ustaNo);
        IsEmri e = new IsEmri(a.getPlaka(), u.getUstaNo(), sikayet);
        isEmriEkle(e);
        return e;
    }

    /**
     * Hazır bir iş emrini depoya ve araç geçmişine ekler (dosyadan yüklemede de kullanılır).
     *
     * @param e eklenecek iş emri
     */
    public synchronized void isEmriEkle(IsEmri e) {
        isEmirleri.ekle(e);
        if (!aracGecmisi.containsKey(e.getPlaka())) {
            aracGecmisi.put(e.getPlaka(), new ArrayList<>());
        }
        aracGecmisi.get(e.getPlaka()).add(e);
    }

    /**
     * @param isEmriNo aranan iş emri numarası (örn. "IE001")
     * @return bulunan iş emri
     * @throws KayitBulunamadiException iş emri yoksa
     */
    public IsEmri isEmriBul(String isEmriNo) throws KayitBulunamadiException {
        return isEmirleri.bul(isEmriNo.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * İş emrinin durumunu günceller; geçişin geçerliliğini {@code IsEmri} denetler.
     *
     * @param isEmriNo  iş emri numarası
     * @param yeniDurum yeni durum kodu ({@code IsEmri.DURUMLAR} indeksi)
     * @throws KayitBulunamadiException iş emri yoksa
     * @throws GecersizDegerException   geçiş kurala aykırıysa
     */
    public synchronized void durumGuncelle(String isEmriNo, int yeniDurum) throws KayitBulunamadiException {
        isEmriBul(isEmriNo).durumAyarla(yeniDurum);
    }

    /**
     * İş emrini siler ve aracın geçmişinden çıkarır.
     *
     * @param isEmriNo iptal edilecek iş emrinin numarası
     * @return iptal edilen iş emri
     * @throws KayitBulunamadiException iş emri yoksa
     */
    public synchronized IsEmri isEmriIptal(String isEmriNo) throws KayitBulunamadiException {
        IsEmri silinen = isEmirleri.sil(isEmriNo.trim().toUpperCase(Locale.ROOT));
        List<IsEmri> gecmis = aracGecmisi.get(silinen.getPlaka());
        if (gecmis != null) {
            gecmis.remove(silinen);
        }
        return silinen;
    }

    /**
     * İş emrine işçilik kalemi ekler.
     * <p>
     * Birim fiyat, ustanın saatlik ücreti ile aracın işçilik katsayısı
     * çarpılarak bulunur; böylece {@code IscilikKalemi.tutar()} yalnızca
     * saat × birim fiyat hesabını yapar ve araçtan bağımsız kalır.
     *
     * @param isEmriNo iş emri numarası
     * @param aciklama yapılan iş
     * @param saat     çalışılan süre
     * @throws KayitBulunamadiException iş emri, usta ya da araç yoksa
     */
    public synchronized void iscilikEkle(String isEmriNo, String aciklama, double saat)
            throws KayitBulunamadiException {
        IsEmri e = isEmriBul(isEmriNo);
        Usta u = ustaBul(e.getUstaNo());
        Arac a = aracBul(e.getPlaka());
        double birimFiyat = u.getSaatlikUcret() * a.iscilikKatsayisi();
        e.kalemEkle(new IscilikKalemi(aciklama, 1, birimFiyat, (float) Hesaplayici.KDV_ORANI,
                saat, u.getUstaNo()));
    }

    /**
     * İş emrine parça kalemi ekler; parça stoktan düşülür.
     * <p>
     * İş emri tamamlanmışsa stok değişmeden önce reddedilir, böylece
     * düşülen parça boşa gitmez.
     *
     * @param isEmriNo  iş emri numarası
     * @param parcaKodu kullanılan parçanın kodu
     * @param adet      kullanılan adet
     * @throws KayitBulunamadiException iş emri ya da parça yoksa
     * @throws StokYetersizException    stok yetmezse
     */
    public synchronized void parcaKullan(String isEmriNo, String parcaKodu, int adet)
            throws KayitBulunamadiException, StokYetersizException {
        IsEmri e = isEmriBul(isEmriNo);
        if (e.getDurum() >= IsEmri.TAMAMLANDI) {
            throw new GecersizDegerException("Tamamlanmış iş emrine parça eklenemez: " + e.getIsEmriNo());
        }
        Parca p = stok.parcaBul(parcaKodu);
        if (p == null) {
            throw new KayitBulunamadiException("Parça bulunamadı: " + parcaKodu);
        }
        stok.parcaDus(p.getParcaKodu(), adet);
        e.kalemEkle(new ParcaKalemi(p.getAd(), adet, p.getFiyat(), (float) Hesaplayici.KDV_ORANI,
                p.getParcaKodu()));
    }

    /**
     * @return tüm iş emirleri, açılış tarihine göre sıralı
     *         ({@code IsEmri.compareTo} ile {@code Collections.sort})
     */
    public List<IsEmri> tumIsEmirleri() {
        List<IsEmri> liste = isEmirleri.tumu();
        Collections.sort(liste);
        return liste;
    }

    /**
     * @param plaka aracın plakası
     * @return araca açılmış iş emirleri; yoksa boş liste
     */
    public List<IsEmri> aracGecmisi(String plaka) {
        List<IsEmri> gecmis = aracGecmisi.get(Formatlayici.plakaNormalizeEt(plaka));
        if (gecmis == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(gecmis);
    }

    // ---------- Stok ve rapor ----------

    /** @return parça stoğu */
    public StokYonetimi getStok() {
        return stok;
    }

    /**
     * Güncel verilerle bir rapor servisi oluşturur.
     * <p>
     * {@code RaporServisi} araçları ve parçaları {@link Depo} olarak beklediği
     * için, {@code HashSet}'teki araçlar ve stoktaki parçalar o anki hâlleriyle
     * yeni depolara aktarılır.
     *
     * @return rapor servisi
     */
    public synchronized RaporServisi rapor() {
        Depo<Arac> aracDepo = new Depo<>();
        for (Arac a : araclar) {
            aracDepo.ekle(a);
        }
        Depo<Parca> parcaDepo = new Depo<>();
        for (Parca p : stok.tumParcalar()) {
            parcaDepo.ekle(p);
        }
        return new RaporServisi(isEmirleri, aracDepo, ustalar, parcaDepo);
    }
}