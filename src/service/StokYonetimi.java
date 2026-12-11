package service;

import exception.GecersizDegerException;
import exception.StokYetersizException;
import model.Parca;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Servisteki yedek parça stoğunu yöneten sınıftır.
 * <p>
 * Parçalar, parça koduna göre sıralı tutulması için bir {@link TreeMap}
 * içinde saklanır (P001, P002, ...). Parça ekleme, arama, listeleme,
 * kritik stok kontrolü, fiyat güncelleme ve stoktan düşme işlemleri bu
 * sınıfta yapılır.
 * <p>
 * Stoktan düşme ({@link #parcaDus(String, int)}) {@code synchronized}
 * tanımlanmıştır: iki thread aynı parçayı aynı anda istediğinde biri işini
 * bitirmeden diğeri metoda giremez, böylece aynı parça iki kez satılamaz.
 */
public class StokYonetimi {

    /** Parça kodu → parça; TreeMap olduğu için kodlar sıralı tutulur. */
    private final Map<String, Parca> parcalar = new TreeMap<>();

    /**
     * Eşzamanlılık benzetimi açıkken {@code true} olur (yalnızca menü 10).
     * Açıkken stok kontrolü ile düşme arasında kısa bir bekleme yapılır.
     */
    private boolean benzetimModu;

    // ---------- Ekleme ve arama ----------

    /**
     * Stoğa yeni bir parça ekler.
     *
     * @param p eklenecek parça
     * @throws GecersizDegerException aynı kodla bir parça zaten varsa
     */
    public void parcaEkle(Parca p) {
        if (parcalar.containsKey(p.getParcaKodu())) {
            throw new GecersizDegerException("Bu kodla bir parça zaten var: " + p.getParcaKodu());
        }
        parcalar.put(p.getParcaKodu(), p);
    }

    /**
     * Koda göre parçayı bulur. Kod büyük harfe çevrilip boşlukları
     * temizlendiği için " p001 " ile "P001" aynı parçayı bulur.
     *
     * @param kod aranan parça kodu
     * @return bulunan parça; yoksa {@code null}
     */
    public Parca parcaBul(String kod) {
        return parcalar.get(kod.trim().toUpperCase(Locale.ROOT));
    }

    // ---------- Listeleme ----------

    /**
     * @return tüm parçaların kod sırasına göre bir kopyası
     */
    public List<Parca> tumParcalar() {
        return new ArrayList<>(parcalar.values());
    }

    /**
     * Stoğu kritik seviyeye inmiş parçaları bulur.
     *
     * @return stok adedi minimum stok seviyesinde ya da altında olan parçalar
     */
    public List<Parca> kritikStoklar() {
        List<Parca> sonuc = new ArrayList<>();
        for (Parca p : parcalar.values()) {
            if (p.kritikSeviyedeMi()) {
                sonuc.add(p);
            }
        }
        return sonuc;
    }

    /**
     * Bir parçanın stok durumunu metin olarak döndürür.
     * Stok 0 iken parça kritik de sayıldığı için önce 0 kontrol edilir.
     *
     * @param p durumu sorulan parça
     * @return "TÜKENDİ", "KRİTİK" ya da "YETERLİ"
     */
    public String stokSeviyesi(Parca p) {
        if (p.getStokAdedi() == 0) {
            return "TÜKENDİ";
        } else if (p.kritikSeviyedeMi()) {
            return "KRİTİK";
        } else {
            return "YETERLİ";
        }
    }

    // ---------- Güncelleme ----------

    /**
     * Bir parçanın fiyatını günceller. Fiyatı değişmiş yeni bir parça
     * nesnesi oluşturulur ve Map'te eskisinin yerine {@code replace} ile konur.
     *
     * @param kod       fiyatı değişecek parçanın kodu
     * @param yeniFiyat yeni birim fiyat
     * @throws GecersizDegerException parça bulunamazsa ya da fiyat geçersizse
     */
    public void fiyatGuncelle(String kod, double yeniFiyat) {
        Parca eski = parcaBul(kod);
        if (eski == null) {
            throw new GecersizDegerException("Parça bulunamadı: " + kod);
        }
        Parca yeni = new Parca(eski.getParcaKodu(), eski.getAd(), yeniFiyat,
                eski.getStokAdedi(), eski.getMinStok());
        parcalar.replace(eski.getParcaKodu(), yeni);
    }

    /**
     * Eşzamanlılık benzetimini açar ya da kapatır. Menü 10 işe başlarken
     * açar, {@code finally} bloğunda kapatır.
     *
     * @param mod benzetim açılacaksa {@code true}
     */
    public void setBenzetimModu(boolean mod) {
        this.benzetimModu = mod;
    }

    // ---------- Stoktan düşme ----------

    /**
     * Stoktan belirtilen adette parça düşer.
     * <p>
     * Metot {@code synchronized} olduğu için aynı anda yalnızca bir thread
     * çalıştırabilir. Olmasaydı iki thread stoğu aynı anda okuyup ikisi de
     * "yeterli" sonucuna varabilir, son parça iki kez düşülürdü
     * (race condition). Benzetim modunda kontrol ile düşme arasındaki 100 ms
     * bekleme, bu durumu gözle görülür hâle getirmek içindir.
     *
     * @param kod  parça kodu
     * @param adet düşülecek adet
     * @throws StokYetersizException stok istenen adetten azsa
     * @throws GecersizDegerException parça bulunamazsa
     */
    public synchronized void parcaDus(String kod, int adet) throws StokYetersizException {
        Parca p = parcaBul(kod);
        if (p == null) {
            throw new GecersizDegerException("Parça bulunamadı: " + kod);
        }
        int mevcut = p.getStokAdedi();
        if (mevcut < adet) {
            throw new StokYetersizException(p.getParcaKodu(), adet, mevcut);
        }
        if (benzetimModu) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        p.setStokAdedi(mevcut - adet);
    }
}