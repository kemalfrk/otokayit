package service;

import exception.GecersizDegerException;
import exception.KayitBulunamadiException;
import model.Musteri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Depo} sınıfının birim testleri.
 * <p>
 * Depo generic olduğu için herhangi bir {@code Kayitli} sınıfla test edilebilir;
 * burada {@code Musteri} kullanılır. Müşteri numaraları static bir sayaçla
 * üretildiği için anahtarlar sabit yazılmaz, oluşturulan nesneden okunur.
 */
class DepoTest {

    private Depo<Musteri> depo;
    private Musteri ali;
    private Musteri ayse;
    private Musteri can;

    /** Her test, eklenme sırası Ali, Ayşe, Can olan 3 müşterilik bir depoyla başlar. */
    @BeforeEach
    void hazirla() {
        depo = new Depo<>();
        ali = new Musteri("Ali", "Yılmaz", "05321234567");
        ayse = new Musteri("Ayşe", "Kaya", "05339876543");
        can = new Musteri("Can", "Demir", "05441112233");
        depo.ekle(ali);
        depo.ekle(ayse);
        depo.ekle(can);
    }

    @Test
    void ayniAnahtarIkiKezEklenemez() {
        assertThrows(GecersizDegerException.class, () -> depo.ekle(ali));
        assertEquals(3, depo.boyut());
    }

    @Test
    void varOlanKayitBulunurOlmayanIcinHataFirlatilir() throws KayitBulunamadiException {
        assertSame(ayse, depo.bul(ayse.getMusteriNo()));
        assertThrows(KayitBulunamadiException.class, () -> depo.bul("M999999"));
        assertThrows(KayitBulunamadiException.class, () -> depo.sil("M999999"));
    }

    @Test
    void siraliListeDeponunKendiSirasiniBozmaz() {
        List<Musteri> soyadaGore = depo.sirali(new Comparator<Musteri>() {
            @Override
            public int compare(Musteri a, Musteri b) {
                return a.getSoyad().compareTo(b.getSoyad());
            }
        });

        // Soyada göre: Demir, Kaya, Yılmaz
        assertSame(can, soyadaGore.get(0));
        assertSame(ayse, soyadaGore.get(1));
        assertSame(ali, soyadaGore.get(2));

        // Deponun kendi sırası hâlâ eklenme sırası: Ali, Ayşe, Can
        List<Musteri> tumu = depo.tumu();
        assertSame(ali, tumu.get(0));
        assertSame(ayse, tumu.get(1));
        assertSame(can, tumu.get(2));
    }

    @Test
    void tumuKopyaDondurur() {
        List<Musteri> liste = depo.tumu();
        liste.clear();

        // Dönen listeyi boşaltmak depoyu etkilememeli
        assertTrue(liste.isEmpty());
        assertEquals(3, depo.boyut());
    }
}
