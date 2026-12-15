package model;

import exception.GecersizDegerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link IsEmri} sınıfının birim testleri.
 * <p>
 * Kapsanan davranışlar:
 * <ul>
 *   <li>Durum geçiş kuralları ve geçmiş kaydı</li>
 *   <li>Tamamlanmış iş emrine kalem eklenememesi</li>
 *   <li>Fatura toplamlarının hesaplanması</li>
 *   <li>Dosyadan yüklemede numara sayacının güncellenmesi</li>
 *   <li>Dosya satırı gidiş-dönüşü</li>
 * </ul>
 * İş emri numarası static bir sayaçla üretildiği ve testlerin çalışma sırası
 * garanti olmadığı için numaralar sabit değerle değil, o anki sayaca göre
 * karşılaştırılır.
 */
class IsEmriTest {

    /** Her testten önce yeniden oluşturulan, Açık durumdaki iş emri. */
    private IsEmri isEmri;

    /**
     * Her test temiz bir iş emriyle başlar; bir testin yaptığı durum
     * değişikliği diğer testleri etkilemez.
     */
    @BeforeEach
    void hazirla() {
        isEmri = new IsEmri("06ABC123", "U001", "Fren sesi");
    }

    /** 2 saat × 500 TL'lik, %20 KDV'li bir işçilik kalemi oluşturur (1000 TL + 200 TL KDV). */
    private IscilikKalemi iscilikKalemi() {
        return new IscilikKalemi("Fren bakımı", 1, 500.0, 0.20f, 2.0, "U001");
    }

    /** "IE007" gibi bir numaranın sayı kısmını döndürür. */
    private int numara(IsEmri e) {
        return Integer.parseInt(e.getIsEmriNo().substring(2));
    }

    // ---------- Durum geçişleri ----------

    @Test
    void yeniIsEmriAcikDurumdaBaslar() {
        assertEquals(IsEmri.ACIK, isEmri.getDurum());
        assertTrue(isEmri.getGecmis().isEmpty());
    }

    @Test
    void aciktanTamamlandiyaDogrudanGecilemez() {
        assertThrows(GecersizDegerException.class,
                () -> isEmri.durumAyarla(IsEmri.TAMAMLANDI));
        // Başarısız geçiş durumu değiştirmemeli
        assertEquals(IsEmri.ACIK, isEmri.getDurum());
    }

    @Test
    void gecerliGecislerGecmiseKaydedilir() {
        isEmri.durumAyarla(IsEmri.ISLEMDE);
        isEmri.durumAyarla(IsEmri.PARCA_BEKLIYOR);
        isEmri.durumAyarla(IsEmri.ISLEMDE);
        isEmri.durumAyarla(IsEmri.TAMAMLANDI);

        assertEquals(4, isEmri.getGecmis().size());
        IsEmri.DurumKaydi son = isEmri.getGecmis().get(3);
        assertEquals(IsEmri.ISLEMDE, son.getEskiDurum());
        assertEquals(IsEmri.TAMAMLANDI, son.getYeniDurum());
    }

    // ---------- Kalemler ve toplamlar ----------

    @Test
    void kalemToplamlariDogruHesaplanir() {
        isEmri.durumAyarla(IsEmri.ISLEMDE);
        isEmri.kalemEkle(iscilikKalemi());

        assertEquals(1000.0, isEmri.araToplam(), 0.001);
        assertEquals(1200.0, isEmri.genelToplam(), 0.001);
    }

    @Test
    void tamamlanmisIsEmrineKalemEklenemez() {
        isEmri.durumAyarla(IsEmri.ISLEMDE);
        isEmri.durumAyarla(IsEmri.TAMAMLANDI);

        assertThrows(GecersizDegerException.class,
                () -> isEmri.kalemEkle(iscilikKalemi()));
        assertEquals(0, isEmri.kalemSayisi());
    }

    // ---------- Dosya işlemleri ----------

    @Test
    void dosyadanYuklenenNumaradanSonrakiNumaraVerilir() {
        // Sayacın o anki değerinden 50 ileride bir numarayı "dosyadan yükle"
        int simdiki = numara(isEmri);
        String yuklenenNo = String.format("IE%03d", simdiki + 50);
        new IsEmri(yuklenenNo, "35DEF456", "U001", "Debriyaj",
                LocalDate.of(2026, 12, 1), IsEmri.ISLEMDE);

        // Sonra açılan yeni iş emri, yüklenen numaranın bir fazlasını almalı
        IsEmri yeni = new IsEmri("34XYZ789", "U002", "Yağ değişimi");
        assertEquals(simdiki + 51, numara(yeni));
    }

    @Test
    void dosyaSatirindanAyniIsEmriGeriOlusur() {
        String satir = "IE007;35DEF456;U001;Debriyaj kayıyor;2026-12-01;1";
        assertEquals(satir, IsEmri.satirdanOlustur(satir).dosyaSatiri());
    }
}