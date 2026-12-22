package util;

import exception.GecersizDegerException;
import model.Arac;
import model.ElektrikliOtomobil;
import model.Otomobil;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Hesaplayici} sınıfının birim testleri.
 * <p>
 * Ondalıklı sonuçlar {@code assertEquals(beklenen, gerçek, tolerans)} ile
 * karşılaştırılır; double hesaplarda tam eşitlik beklenmez.
 */
class HesaplayiciTest {

    private static final double TOLERANS = 0.001;

    @Test
    void kdvVeIndirimDogruHesaplanir() {
        assertEquals(200.0, Hesaplayici.kdvHesapla(1000), TOLERANS);
        assertEquals(1200.0, Hesaplayici.kdvDahil(1000), TOLERANS);
        assertEquals(900.0, Hesaplayici.indirimUygula(1000, 10), TOLERANS);
    }

    @Test
    void iscilikUcretiAracTipineGoreHesaplanir() {
        Arac toyota = new Otomobil("06ABC123", "Toyota", (short) 2020, 45000, "M001", "Sedan", (byte) 4);
        Arac tesla = new ElektrikliOtomobil("34XYZ789", "Tesla", (short) 2023, 12000,
                "M002", "Sedan", (byte) 4, 75.0f, 92);

        // Motor (2): 6.0 saat × 500 × 1.0
        assertEquals(3000.0, Hesaplayici.tahminiIscilikUcreti(toyota, 2, 500), TOLERANS);
        // Fren (1): 2.0 saat × 500 × 1.25
        assertEquals(1250.0, Hesaplayici.tahminiIscilikUcreti(tesla, 1, 500), TOLERANS);
    }

    @Test
    void gecersizGirislerHataVerir() {
        Arac toyota = new Otomobil("06ABC123", "Toyota", (short) 2020, 45000, "M001", "Sedan", (byte) 4);

        assertThrows(GecersizDegerException.class, () -> Hesaplayici.indirimUygula(1000, 150));
        assertThrows(GecersizDegerException.class, () -> Hesaplayici.kdvHesapla(-1));
        assertThrows(GecersizDegerException.class, () -> Hesaplayici.standartSure(toyota, 7));
    }

    @Test
    void enBuyukVerilenKuralaGoreBulunur() {
        List<Integer> sayilar = new ArrayList<>();
        sayilar.add(3);
        sayilar.add(12);
        sayilar.add(7);

        Integer enBuyuk = Hesaplayici.enBuyuk(sayilar, new Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                return Integer.compare(a, b);
            }
        });
        assertEquals(12, enBuyuk.intValue());
    }
}