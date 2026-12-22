package model;

import exception.GecersizDegerException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link ParcaKalemi} sınıfının birim testleri.
 * <p>
 * Kapsanan davranışlar:
 * <ul>
 *   <li>Tutarın adet × birim fiyat olarak hesaplanması</li>
 *   <li>İşçilik ve parça kalemlerinin tek bir {@code List<FaturaKalemi>} içinde toplanması</li>
 *   <li>Parça kodu, fiyat ve açıklama doğrulamaları</li>
 * </ul>
 * Ondalıklı sonuçlar 0.001 toleransla karşılaştırılır.
 */
class ParcaKalemiTest {

    /** Karşılaştırmalarda kabul edilen yuvarlama farkı. */
    private static final double TOLERANS = 0.001;

    /** 4 adet × 420 TL, %20 KDV'li parça kalemi oluşturur (1680 TL + 336 TL KDV). */
    private ParcaKalemi kalem() {
        return new ParcaKalemi("Motor Yağı (1 L)", 4, 420, 0.20f, "P003");
    }

    // ---------- Tutar hesapları ----------

    /** Parça tutarı adet ile birim fiyatın çarpımıdır: 4 × 420 = 1680 TL. */
    @Test
    void tutarAdetCarpiFiyattir() {
        assertEquals(1680, kalem().tutar(), TOLERANS);
    }

    /** KDV tutarın %20'si, toplam ise tutar ile KDV'nin toplamıdır. */
    @Test
    void kdvVeToplamDogruHesaplanir() {
        ParcaKalemi k = kalem();
        assertEquals(336, k.kdvTutari(), TOLERANS);
        assertEquals(2016, k.toplamTutar(), TOLERANS);
    }

    /** Kalem tipi 'P' döner; parça kodu yapıcıda verildiği gibi saklanır. */
    @Test
    void kalemTipiVeParcaKoduDogrudur() {
        ParcaKalemi k = kalem();
        assertEquals('P', k.kalemTipi());
        assertEquals("P003", k.getParcaKodu());
    }

    /**
     * Farklı alt sınıflar aynı üst sınıf listesinde tutulur; aynı tutar()
     * çağrısı her kalemde kendi sınıfının hesabını yapar (çok biçimlilik).
     */
    @Test
    void farkliKalemlerTekListedeToplanir() {
        List<FaturaKalemi> kalemler = new ArrayList<>();
        kalemler.add(new IscilikKalemi("Fren balatası değişimi", 1, 800, 0.20f, 2.5, "U001"));
        kalemler.add(kalem());
        double araToplam = 0;
        double genelToplam = 0;
        for (FaturaKalemi k : kalemler) {
            araToplam += k.tutar();
            genelToplam += k.toplamTutar();
        }
        assertEquals(3680, araToplam, TOLERANS);      // 2000 + 1680
        assertEquals(4416, genelToplam, TOLERANS);    // 3680 + 736 KDV
    }

    // ---------- Doğrulamalar ----------

    /** Sıfır ya da negatif birim fiyat GecersizDegerException ile reddedilir. */
    @Test
    void sifirVeNegatifFiyatReddedilir() {
        ParcaKalemi k = kalem();
        assertThrows(GecersizDegerException.class, () -> k.setBirimFiyat(0));
        assertThrows(GecersizDegerException.class, () -> k.setBirimFiyat(-50));
    }

    /** Boş parça kodu reddedilir. */
    @Test
    void bosParcaKoduReddedilir() {
        ParcaKalemi k = kalem();
        assertThrows(GecersizDegerException.class, () -> k.setParcaKodu(""));
    }

    /** Yalnızca boşluktan oluşan açıklamayla kalem oluşturulamaz. */
    @Test
    void bosAciklamaReddedilir() {
        assertThrows(GecersizDegerException.class,
                () -> new ParcaKalemi("   ", 1, 100, 0.20f, "P001"));
    }
}