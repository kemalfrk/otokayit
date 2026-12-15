package model;

import exception.GecersizDegerException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Musteri} sınıfının birim testleri.
 * <p>
 * Müşteri numarası static bir sayaçla üretildiği ve testlerin çalışma sırası
 * garanti olmadığı için numaralar sabit değerle ("M001") değil, birbirine
 * göre karşılaştırılır.
 */
class MusteriTest {

    @Test
    void numaralarSiraylaVerilir() {
        Musteri m1 = new Musteri("Ali", "Yılmaz", "05321234567");
        Musteri m2 = new Musteri("Ayşe", "Kaya", "05339876543");

        int no1 = Integer.parseInt(m1.getMusteriNo().substring(1));   // "M007" → 7
        int no2 = Integer.parseInt(m2.getMusteriNo().substring(1));   // "M008" → 8
        assertEquals(no1 + 1, no2);
    }

    @Test
    void bosAdHataVerir() {
        assertThrows(GecersizDegerException.class,
                () -> new Musteri("", "Yılmaz", "05321234567"));
    }

    @Test
    void dosyaSatirindanAyniMusteriGeriOlusur() {
        String satir = "M042;Ali;Yılmaz;05321234567;ali@ornek.com;2026-12-01";
        Musteri m = Musteri.satirdanOlustur(satir);
        assertEquals(satir, m.dosyaSatiri());
    }
}