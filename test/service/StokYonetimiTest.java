package service;

import exception.GecersizDegerException;
import exception.StokYetersizException;
import model.Parca;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link StokYonetimi} sınıfının birim testleri.
 * <p>
 * Kapsanan davranışlar:
 * <ul>
 *   <li>Parça ekleme, büyük/küçük harf ve boşluktan bağımsız arama</li>
 *   <li>Stoktan düşme ve yetersiz stokta {@link StokYetersizException}</li>
 *   <li>Stok seviyesi metni ve kritik stok listesi</li>
 *   <li>Fiyat güncellemede stok adedinin korunması</li>
 *   <li>İki thread'in aynı son parçayı istemesi (synchronized)</li>
 * </ul>
 */
class StokYonetimiTest {

    /** Her testten önce yeniden oluşturulan stok. */
    private StokYonetimi stok;

    /**
     * Her test aynı üç parçayla başlar: stoğu yeterli, kritik ve tek adet kalmış.
     */
    @BeforeEach
    void hazirla() {
        stok = new StokYonetimi();
        stok.parcaEkle(new Parca("P002", "Yağ Filtresi", 250, 20, (short) 5));
        stok.parcaEkle(new Parca("P001", "Fren Balatası", 750, 4, (short) 5));
        stok.parcaEkle(new Parca("P005", "Akü", 3200, 1, (short) 2));
    }

    // ---------- Ekleme ve arama ----------

    /** Parça, kodu küçük harfle ve boşluklu yazılsa da bulunur. */
    @Test
    void parcaKucukHarfVeBoslukluKodlaBulunur() {
        Parca p = stok.parcaBul(" p002 ");
        assertNotNull(p);
        assertEquals("P002", p.getParcaKodu());
    }

    /** Stokta olmayan bir kod arandığında null döner. */
    @Test
    void olmayanParcaIcinNullDoner() {
        assertNull(stok.parcaBul("P999"));
    }

    /** Aynı kodla ikinci bir parça eklenemez. */
    @Test
    void ayniKodlaIkinciParcaEklenemez() {
        assertThrows(GecersizDegerException.class,
                () -> stok.parcaEkle(new Parca("P001", "Başka Balata", 500, 3)));
    }

    /** Parçalar ekleme sırasından bağımsız olarak kod sırasıyla listelenir (TreeMap). */
    @Test
    void parcalarKodSirasiylaListelenir() {
        List<Parca> liste = stok.tumParcalar();
        assertEquals(3, liste.size());
        assertEquals("P001", liste.get(0).getParcaKodu());   // TreeMap: P001 < P002 < P005
        assertEquals("P002", liste.get(1).getParcaKodu());
        assertEquals("P005", liste.get(2).getParcaKodu());
    }

    // ---------- Stoktan düşme ----------

    /** Parça düşülünce stok istenen adet kadar azalır. */
    @Test
    void parcaDusulunceStokAzalir() throws StokYetersizException {
        stok.parcaDus("P002", 3);
        assertEquals(17, stok.parcaBul("P002").getStokAdedi());
    }

    /** Stok yetmezse exception parça kodu, istenen ve mevcut adedi taşır; stok değişmez. */
    @Test
    void stokYetmezseExceptionVeStokDegismez() {
        StokYetersizException hata = assertThrows(StokYetersizException.class,
                () -> stok.parcaDus("P002", 40));
        assertEquals("P002", hata.getParcaKodu());
        assertEquals(40, hata.getIstenen());
        assertEquals(20, hata.getMevcut());
        assertEquals(20, stok.parcaBul("P002").getStokAdedi());   // hiçbir şey düşülmedi
    }

    /** Stoktaki son parça da düşülebilir; stok 0 olur, eksiye inmez. */
    @Test
    void sonParcaDusulebilirStokSifirOlur() throws StokYetersizException {
        stok.parcaDus("P005", 1);
        assertEquals(0, stok.parcaBul("P005").getStokAdedi());
    }

    /** Stokta olmayan bir parçadan düşmek GecersizDegerException verir. */
    @Test
    void olmayanParcadanDusmekHataVerir() {
        assertThrows(GecersizDegerException.class, () -> stok.parcaDus("P999", 1));
    }

    // ---------- Stok seviyesi ----------

    /** Stok seviyesi YETERLİ, KRİTİK ve TÜKENDİ olarak doğru metni verir. */
    @Test
    void stokSeviyesiDogruMetniVerir() throws StokYetersizException {
        assertEquals("YETERLİ", stok.stokSeviyesi(stok.parcaBul("P002")));   // 20 > 5
        assertEquals("KRİTİK", stok.stokSeviyesi(stok.parcaBul("P001")));    // 4 <= 5
        stok.parcaDus("P005", 1);
        assertEquals("TÜKENDİ", stok.stokSeviyesi(stok.parcaBul("P005")));   // 0
    }

    /**
     * Kritik stok listesinde yalnızca stoğu minimum seviyede ya da altında olan parçalar yer alır.
     */
    @Test
    void kritikStoklarYalnizcaMinimumunAltindakileriListeler() {
        List<Parca> kritikler = stok.kritikStoklar();
        assertEquals(2, kritikler.size());
        assertEquals("P001", kritikler.get(0).getParcaKodu());
        assertEquals("P005", kritikler.get(1).getParcaKodu());
    }

    // ---------- Fiyat güncelleme ----------

    /** Fiyat güncellenince stok adedi ve minimum stok aynı kalır. */
    @Test
    void fiyatGuncellenirStokAdediKorunur() {
        stok.fiyatGuncelle("p001", 800);
        Parca p = stok.parcaBul("P001");
        assertEquals(800, p.getFiyat(), 0.001);
        assertEquals(4, p.getStokAdedi());
        assertEquals(5, p.getMinStok());
    }

    /** Stokta olmayan bir parçanın fiyatı güncellenemez. */
    @Test
    void olmayanParcaninFiyatiGuncellenemez() {
        assertThrows(GecersizDegerException.class, () -> stok.fiyatGuncelle("P999", 100));
    }

    // ---------- Eşzamanlılık ----------

    /**
     * Stokta tek akü varken iki thread aynı anda ister. parcaDus synchronized
     * olduğu için yalnızca biri başarılı olmalı, diğeri StokYetersizException
     * almalı ve stok eksiye düşmemelidir. Benzetim modu, kontrol ile düşme
     * arasına 100 ms bekleme koyarak yarışı zorlar.
     */
    @Test
    void ikiThreadAyniSonParcayiAlamaz() throws InterruptedException {
        int[] basarili = new int[1];
        int[] reddedilen = new int[1];
        Runnable talep = () -> {
            try {
                stok.parcaDus("P005", 1);
                synchronized (basarili) {
                    basarili[0]++;
                }
            } catch (StokYetersizException e) {
                synchronized (reddedilen) {
                    reddedilen[0]++;
                }
            }
        };

        stok.setBenzetimModu(true);
        Thread t1 = new Thread(talep);
        Thread t2 = new Thread(talep);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        stok.setBenzetimModu(false);

        assertEquals(1, basarili[0]);
        assertEquals(1, reddedilen[0]);
        assertEquals(0, stok.parcaBul("P005").getStokAdedi());
    }
}