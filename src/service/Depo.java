package service;

import exception.GecersizDegerException;
import exception.KayitBulunamadiException;
import model.Kayitli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Müşteri, araç, usta, parça ve iş emri gibi kayıtları tutan generic depo.
 * <p>
 * {@code T extends Kayitli} sınırı sayesinde depoya yalnızca {@link Kayitli}
 * arayüzünü uygulayan sınıflar konabilir. Böylece depo her kaydın
 * {@code getAnahtar()} ve {@code dosyaSatiri()} metotlarını çağırabilir.
 * {@code Depo<String>} gibi bir kullanım derleme hatası verir.
 * <p>
 * Kayıtlar anahtarlarına göre {@link LinkedHashMap} içinde tutulur:
 * <ul>
 *   <li>Anahtarla arama tek adımda yapılır (listeyi baştan sona gezmeye gerek yoktur).</li>
 *   <li>Listeleme, kayıtların eklenme sırasıyla yapılır.</li>
 * </ul>
 * Kullanım örneği:
 * <pre>
 * Depo&lt;Musteri&gt; musteriler = new Depo&lt;&gt;();
 * Depo&lt;Arac&gt; araclar = new Depo&lt;&gt;();   // Otomobil, EV ve Ticari birlikte durabilir
 * </pre>
 *
 * @param <T> depoda tutulacak kayıt tipi; {@link Kayitli} arayüzünü uygulamalıdır
 */
public class Depo<T extends Kayitli> {

    /** Anahtar → kayıt eşlemesi. Eklenme sırası korunur. */
    private final LinkedHashMap<String, T> kayitlar = new LinkedHashMap<>();

    /**
     * Depoya yeni bir kayıt ekler.
     *
     * @param kayit eklenecek kayıt
     * @throws GecersizDegerException kayıt null ise veya aynı anahtarla bir kayıt zaten varsa
     */
    public void ekle(T kayit) {
        if (kayit == null) {
            throw new GecersizDegerException("Boş kayıt eklenemez");
        }
        String anahtar = kayit.getAnahtar();
        if (kayitlar.containsKey(anahtar)) {
            throw new GecersizDegerException("Bu anahtarla kayıt zaten var: " + anahtar);
        }
        kayitlar.put(anahtar, kayit);
    }

    /**
     * Anahtarı verilen kaydı bulur.
     * <p>
     * Kaydın olması beklendiğinde kullanılır; yoksa bu bir hata kabul edilir.
     * Yalnızca kontrol yapmak için {@link #varMi(String)} kullanılmalıdır.
     *
     * @param anahtar aranacak kaydın anahtarı (örn. "M001", "06ABC123")
     * @return bulunan kayıt
     * @throws KayitBulunamadiException bu anahtarla bir kayıt yoksa
     */
    public T bul(String anahtar) throws KayitBulunamadiException {
        T kayit = kayitlar.get(anahtar);
        if (kayit == null) {
            throw new KayitBulunamadiException("Kayıt bulunamadı: " + anahtar);
        }
        return kayit;
    }

    /**
     * Verilen anahtarla bir kayıt olup olmadığını söyler.
     * Exception fırlatmaz; try-catch gerekmeden kontrol yapmak için kullanılır.
     *
     * @param anahtar kontrol edilecek anahtar
     * @return kayıt varsa true, yoksa false
     */
    public boolean varMi(String anahtar) {
        return kayitlar.containsKey(anahtar);
    }

    /**
     * Anahtarı verilen kaydı depodan siler.
     * <p>
     * {@code remove} silinen nesneyi, kayıt yoksa null döndürür; bu sayede
     * tek bir aramayla hem silme hem de kontrol yapılır.
     *
     * @param anahtar silinecek kaydın anahtarı
     * @return silinen kayıt (örn. menüde "Silindi: ..." mesajı göstermek için)
     * @throws KayitBulunamadiException bu anahtarla bir kayıt yoksa
     */
    public T sil(String anahtar) throws KayitBulunamadiException {
        T silinen = kayitlar.remove(anahtar);
        if (silinen == null) {
            throw new KayitBulunamadiException("Silinecek kayıt bulunamadı: " + anahtar);
        }
        return silinen;
    }

    /**
     * Tüm kayıtları eklenme sırasıyla döndürür.
     * <p>
     * Döndürülen liste bir kopyadır; üzerinde yapılan değişiklikler depoyu etkilemez.
     *
     * @return kayıtların kopyası
     */
    public List<T> tumu() {
        return new ArrayList<>(kayitlar.values());
    }

    /**
     * Kayıtları, çağıranın verdiği kurala göre sıralanmış olarak döndürür.
     * <p>
     * Depo sıralamanın nasıl yapılacağını bilmez; kuralı {@link Comparator}
     * olarak çağıran verir. Sıralama kopya üzerinde yapılır, deponun kendi
     * sırası (eklenme sırası) değişmez.
     * <p>
     * {@code Comparator<? super T>} sayesinde {@code Depo<Musteri>} için hem
     * {@code Comparator<Musteri>} hem de {@code Comparator<Kayitli>} verilebilir.
     * <pre>
     * List&lt;Musteri&gt; liste = musteriler.sirali(new Comparator&lt;Musteri&gt;() {
     *     public int compare(Musteri a, Musteri b) {
     *         return a.getSoyad().compareTo(b.getSoyad());
     *     }
     * });
     * </pre>
     *
     * @param karsilastirici sıralama kuralı
     * @return sıralanmış kopya liste
     * @throws GecersizDegerException karşılaştırıcı null ise
     */
    public List<T> sirali(Comparator<? super T> karsilastirici) {
        if (karsilastirici == null) {
            throw new GecersizDegerException("Sıralama kuralı boş olamaz");
        }
        List<T> liste = tumu();
        Collections.sort(liste, karsilastirici);
        return liste;
    }

    /**
     * Depodaki kayıtlardan yalnızca verilen alt türde olanları döndürür.
     * <p>
     * Generic bir metottur: {@code R}, deponun tip parametresi {@code T}'nin
     * bir alt türü olmak zorundadır ({@code R extends T}). Örneğin
     * {@code Depo<Arac>} için yalnızca elektrikli otomobiller istenebilir:
     * <pre>
     * List&lt;ElektrikliOtomobil&gt; evler = araclar.turuneGore(ElektrikliOtomobil.class);
     * </pre>
     * {@code tur.isInstance} tür denetimini, {@code tur.cast} güvenli
     * dönüşümü yapar; bu yüzden dönen liste ek bir cast gerektirmez.
     * {@code Depo<Musteri>} üzerinde {@code turuneGore(Arac.class)} gibi
     * ilgisiz bir tür istemek derleme hatası verir.
     *
     * @param <R> istenen alt tür
     * @param tur istenen alt türün sınıfı (örn. {@code ElektrikliOtomobil.class})
     * @return o türdeki kayıtlar, eklenme sırasıyla (yoksa boş liste)
     * @throws GecersizDegerException tür null ise
     */
    public <R extends T> List<R> turuneGore(Class<R> tur) {
        if (tur == null) {
            throw new GecersizDegerException("Tür boş olamaz");
        }
        List<R> sonuc = new ArrayList<>();
        for (T kayit : kayitlar.values()) {
            if (tur.isInstance(kayit)) {
                sonuc.add(tur.cast(kayit));
            }
        }
        return sonuc;
    }

    /**
     * @return depodaki kayıt sayısı
     */
    public int boyut() {
        return kayitlar.size();
    }

    /**
     * Tüm kayıtların dosyaya yazılacak satırlarını eklenme sırasıyla döndürür.
     * <p>
     * Her kayıtta {@code dosyaSatiri()} çağrılır; kaydın gerçek sınıfının
     * sürümü çalışır (polimorfizm). Örneğin {@code Depo<Arac>} içinde
     * Otomobil "OTO;...", ElektrikliOtomobil "EV;..." satırı üretir.
     *
     * @return dosya satırlarının listesi
     */
    public List<String> dosyaSatirlari() {
        List<String> satirlar = new ArrayList<>();
        for (T kayit : kayitlar.values()) {
            satirlar.add(kayit.dosyaSatiri());
        }
        return satirlar;
    }
}