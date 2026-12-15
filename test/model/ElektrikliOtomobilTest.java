package model;

import exception.GecersizDegerException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link ElektrikliOtomobil} sınıfının birim testleri.
 * <p>
 * Batarya durumu ve şarj kontrolü eşik değerlere göre çalıştığı için
 * her eşiğin hem kendisi hem bir altı test edilir (90/89, 70/69, 50/49).
 */
class ElektrikliOtomobilTest {

    /** Testlerde yalnızca batarya sağlığı değişen bir araç oluşturur. */
    private ElektrikliOtomobil aracOlustur(int bataryaSagligi) {
        return new ElektrikliOtomobil("34XYZ789", "Tesla", (short) 2023, 12000,
                "M002", "Sedan", (byte) 4, 75.0f, bataryaSagligi);
    }

    @Test
    void iscilikKatsayisiOtomobildenYuzdeYirmiBesFazladir() {
        assertEquals(1.25, aracOlustur(92).iscilikKatsayisi(), 0.001);
    }

    @Test
    void bataryaDurumuEsikDegerlerdeDogruDegisir() {
        assertEquals("Çok iyi", aracOlustur(90).bataryaDurumu());
        assertEquals("İyi",     aracOlustur(89).bataryaDurumu());
        assertEquals("İyi",     aracOlustur(70).bataryaDurumu());
        assertEquals("Orta",    aracOlustur(69).bataryaDurumu());
        assertEquals("Orta",    aracOlustur(50).bataryaDurumu());
        assertEquals("Zayıf",   aracOlustur(49).bataryaDurumu());
    }

    @Test
    void sarjGerekliMiYetmisinAltindaTrueDoner() {
        assertFalse(aracOlustur(70).sarjGerekliMi());
        assertTrue(aracOlustur(69).sarjGerekliMi());
    }

    @Test
    void bataryaSagligiYuzunUstundeHataVerir() {
        assertThrows(GecersizDegerException.class, () -> aracOlustur(101));
    }
}