package util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link TarihYardimcisi} sınıfının birim testleri.
 * <p>
 * Biçimlendirme, gecikme kontrolü, gün ekleme ve gün farkı hesapları sınanır.
 * Gecikme testleri sabit bir tarih yerine bugüne göre kurulur; böylece testler
 * hangi gün çalıştırılırsa çalıştırılsın aynı sonucu verir.
 */
class TarihYardimcisiTest {

    // ---------- Biçimlendirme ----------

    /** Tarih gg.aa.yyyy biçiminde yazılır. */
    @Test
    void tarihGunAyYilBiciminde() {
        assertEquals("03.12.2026", TarihYardimcisi.formatla(LocalDate.of(2026, 12, 3)));
    }

    /** Tarih-saat gg.aa.yyyy SS:dd biçiminde yazılır. */
    @Test
    void tarihSaatSaatDakikaIleBicimlenir() {
        LocalDateTime zaman = LocalDateTime.of(2026, 12, 14, 9, 5);
        assertEquals("14.12.2026 09:05", TarihYardimcisi.formatla(zaman));
    }

    // ---------- Gecikme kontrolü ----------

    /** Teslim tarihi dün olan iş gecikmeli sayılır. */
    @Test
    void dunkuTeslimTarihiGecikmelidir() {
        assertTrue(TarihYardimcisi.gecikmeliMi(LocalDate.now().minusDays(1)));
    }

    /** Teslim tarihi bugün ya da yarın olan iş gecikmeli sayılmaz. */
    @Test
    void bugunVeYarinGecikmeliDegildir() {
        assertFalse(TarihYardimcisi.gecikmeliMi(LocalDate.now()));
        assertFalse(TarihYardimcisi.gecikmeliMi(LocalDate.now().plusDays(1)));
    }

    // ---------- Gün ekleme ----------

    /** Tahmini teslim, başlangıç tarihine verilen gün sayısını ekler. */
    @Test
    void tahminiTeslimGunEkler() {
        assertEquals(LocalDate.of(2026, 12, 17),
                TarihYardimcisi.tahminiTeslim(LocalDate.of(2026, 12, 14), 3));
    }

    /** Gün eklenirken ay ve yıl geçişi doğru hesaplanır: 30.12.2026 + 3 gün = 02.01.2027. */
    @Test
    void tahminiTeslimYilGecisiniDogruHesaplar() {
        assertEquals(LocalDate.of(2027, 1, 2),
                TarihYardimcisi.tahminiTeslim(LocalDate.of(2026, 12, 30), 3));
    }

    // ---------- Gün farkı ----------

    /** Gün farkı iki tarih arasındaki gün sayısıdır; aynı gün için 0'dır. */
    @Test
    void gunFarkiIkiTarihArasindakiGunSayisidir() {
        assertEquals(5, TarihYardimcisi.gunFarki(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 19)));
        assertEquals(0, TarihYardimcisi.gunFarki(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 14)));
    }

    /** Artık yılda Şubat'ın 29 gün olduğu hesaba katılır. */
    @Test
    void gunFarkiSubatAyiniDogruSayar() {
        // 2028 artık yıl: 28 Şubat'tan 1 Mart'a 2 gün
        assertEquals(2, TarihYardimcisi.gunFarki(LocalDate.of(2028, 2, 28), LocalDate.of(2028, 3, 1)));
    }

    /** Sonraki tarih önce verilirse gün farkı negatif çıkar. */
    @Test
    void sonrakiTarihOnceVerilirseFarkNegatiftir() {
        assertEquals(-3, TarihYardimcisi.gunFarki(LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 14)));
    }
}