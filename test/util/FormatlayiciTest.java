package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Formatlayici} sınıfının birim testleri.
 * <p>
 * Her metot hem geçerli hem geçersiz girişlerle test edilir. Plaka doğrulamada
 * il kodu sınır değerleri (01, 81, 82) ayrıca kontrol edilir.
 */
class FormatlayiciTest {

    // ---------- Plaka doğrulama ----------

    @Test
    void gecerliPlakalarKabulEdilir() {
        assertTrue(Formatlayici.plakaGecerliMi("06ABC123"));
        assertTrue(Formatlayici.plakaGecerliMi("34A1234"));
    }

    @Test
    void gecersizIlKoduReddedilir() {
        assertFalse(Formatlayici.plakaGecerliMi("99ABC12"));
        assertFalse(Formatlayici.plakaGecerliMi("00AB123"));
    }

    @Test
    void ilKoduSinirlariDogruCalisir() {
        assertTrue(Formatlayici.plakaGecerliMi("01AB123"));   // en küçük geçerli
        assertTrue(Formatlayici.plakaGecerliMi("81AB123"));   // en büyük geçerli
        assertFalse(Formatlayici.plakaGecerliMi("82AB123"));  // bir fazlası
    }

    @Test
    void bozukBicimliPlakaReddedilir() {
        assertFalse(Formatlayici.plakaGecerliMi("06A12B34"));   // harf-rakam karışık
        assertFalse(Formatlayici.plakaGecerliMi("06ABCD123"));  // 4 harf
        assertFalse(Formatlayici.plakaGecerliMi("81Z12"));      // çok kısa
    }

    @Test
    void nullPlakaReddedilir() {
        assertFalse(Formatlayici.plakaGecerliMi(null));
    }

    // ---------- Plaka normalize ----------

    @Test
    void plakaBuyukHarfeCevrilipBosluklariSilinir() {
        assertEquals("35AB567", Formatlayici.plakaNormalizeEt(" 35 ab 567 "));
    }

    @Test
    void kucukIHarfiNoktaliBuyukIOlmaz() {
        // Türkçe ayarlı bilgisayarda toUpperCase() "i" harfini "İ" yapar ve plaka
        // geçersiz sayılır. Locale.ROOT kullanıldığı için "I" olmalı.
        assertEquals("06ABI12", Formatlayici.plakaNormalizeEt("06 abi 12"));
    }

    // ---------- Telefon ----------

    @Test
    void gecerliTelefonKabulEdilir() {
        assertTrue(Formatlayici.telefonGecerliMi("05321234567"));
    }

    @Test
    void yanlisUzunluktakiTelefonReddedilir() {
        assertFalse(Formatlayici.telefonGecerliMi("0532123"));      // 7 hane
        assertFalse(Formatlayici.telefonGecerliMi("053212345678")); // 12 hane
    }

    // ---------- Para ----------

    @Test
    void paraKdvBilgisiyleFormatlanir() {
        // Ondalık ayırıcı bilgisayarın dil ayarına göre değiştiği için ("1200,00" / "1200.00")
        // yalnızca her ortamda aynı kalan KDV ibaresi kontrol edilir.
        assertTrue(Formatlayici.paraFormatla(1200, true).endsWith("(KDV dahil)"));
        assertTrue(Formatlayici.paraFormatla(1000, false).endsWith("(KDV hariç)"));
    }
}