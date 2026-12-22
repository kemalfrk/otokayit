package model;

import exception.GecersizDegerException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link IscilikKalemi} sınıfının birim testleri.
 * <p>
 * Kapsanan davranışlar:
 * <ul>
 *   <li>Tutarın saat × birim fiyat olarak hesaplanması</li>
 *   <li>Üst sınıftan gelen KDV ve final toplamTutar() hesabı</li>
 *   <li>Saat, usta numarası, miktar ve KDV oranı doğrulamaları</li>
 * </ul>
 * Ondalıklı sonuçlar 0.001 toleransla karşılaştırılır.
 */
class IscilikKalemiTest {

    /** Karşılaştırmalarda kabul edilen yuvarlama farkı. */
    private static final double TOLERANS = 0.001;

    /** 2,5 saat × 800 TL, %20 KDV'li işçilik kalemi oluşturur (2000 TL + 400 TL KDV). */
    private IscilikKalemi kalem() {
        return new IscilikKalemi("Fren balatası değişimi", 1, 800, 0.20f, 2.5, "U001");
    }

    // ---------- Tutar hesapları ----------

    /** İşçilik tutarı saat ile saatlik ücretin çarpımıdır: 2,5 × 800 = 2000 TL. */
    @Test
    void tutarSaatCarpiUcrettir() {
        assertEquals(2000, kalem().tutar(), TOLERANS);
    }

    /** KDV tutarın %20'si, toplam ise tutar ile KDV'nin toplamıdır. */
    @Test
    void kdvVeToplamDogruHesaplanir() {
        IscilikKalemi k = kalem();
        assertEquals(400, k.kdvTutari(), TOLERANS);
        assertEquals(2400, k.toplamTutar(), TOLERANS);   // final metot: tutar + KDV
    }

    /** Saat güncellenince tutar yeni saate göre yeniden hesaplanır. */
    @Test
    void saatDegisinceTutarDaDegisir() {
        IscilikKalemi k = kalem();
        k.setSaat(4);
        assertEquals(3200, k.tutar(), TOLERANS);         // 4 × 800
    }

    /** Kalem tipi 'I' döner; saat ve usta numarası yapıcıda verildiği gibi saklanır. */
    @Test
    void kalemTipiVeAlanlarDogrudur() {
        IscilikKalemi k = kalem();
        assertEquals('I', k.kalemTipi());
        assertEquals(2.5, k.getSaat(), TOLERANS);
        assertEquals("U001", k.getUstaNo());
    }

    // ---------- Doğrulamalar ----------

    /** Sıfır ya da negatif saat GecersizDegerException ile reddedilir. */
    @Test
    void sifirVeNegatifSaatReddedilir() {
        IscilikKalemi k = kalem();
        assertThrows(GecersizDegerException.class, () -> k.setSaat(0));
        assertThrows(GecersizDegerException.class, () -> k.setSaat(-1));
    }

    /** Yalnızca boşluktan oluşan usta numarası reddedilir. */
    @Test
    void bosUstaNumarasiReddedilir() {
        IscilikKalemi k = kalem();
        assertThrows(GecersizDegerException.class, () -> k.setUstaNo("  "));
    }

    /** Miktar 1-100 aralığında kabul edilir; 0 ve 101 reddedilir (sınır değerler). */
    @Test
    void miktarSinirlariKontrolEdilir() {
        IscilikKalemi k = kalem();
        k.setMiktar(1);     // alt sınır: geçerli
        k.setMiktar(100);   // üst sınır: geçerli
        assertThrows(GecersizDegerException.class, () -> k.setMiktar(0));
        assertThrows(GecersizDegerException.class, () -> k.setMiktar(101));
    }

    /** KDV oranı 0 ile 1 arasında olmalıdır; 1.5 ve -0.1 reddedilir. */
    @Test
    void kdvOraniSifirIleBirArasindaOlmali() {
        IscilikKalemi k = kalem();
        assertThrows(GecersizDegerException.class, () -> k.setKdvOrani(1.5f));
        assertThrows(GecersizDegerException.class, () -> k.setKdvOrani(-0.1f));
    }
}