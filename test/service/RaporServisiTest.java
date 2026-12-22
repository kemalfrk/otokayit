package service;

import model.Arac;
import model.ElektrikliOtomobil;
import model.HafifTicari;
import model.IsEmri;
import model.IscilikKalemi;
import model.Otomobil;
import model.Parca;
import model.Usta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link RaporServisi} sınıfının birim testleri.
 * <p>
 * Her testten önce depolar aynı örnek verilerle doldurulur:
 * <ul>
 *   <li>3 araç: Otomobil, ElektrikliOtomobil, HafifTicari</li>
 *   <li>2 usta: Ahmet ve Mehmet</li>
 *   <li>2 parça: Balata (stok 12, kritik değil) ve Filtre (stok 3, kritik)</li>
 *   <li>3 iş emri:
 *     <ul>
 *       <li>fren: Ahmet, 2 saat (1200 TL), Tamamlandı</li>
 *       <li>motor: Mehmet, 6 saat (3600 TL), İşlemde</li>
 *       <li>bakım: Ahmet, 2 saat (1200 TL), Teslim Edildi</li>
 *     </ul>
 *   </li>
 * </ul>
 * Numaralar static sayaçlarla üretildiği için anahtarlar sabit yazılmaz;
 * oluşturulan nesnelerden okunur ve nesneler {@code assertSame} ile karşılaştırılır.
 */
class RaporServisiTest {

    private RaporServisi rapor;
    private Usta ahmet;
    private Usta mehmet;
    private IsEmri fren;
    private IsEmri motor;
    private IsEmri bakim;

    /** {@code saat} saatlik, saati 500 TL ve %20 KDV'li bir işçilik kalemi oluşturur. */
    private IscilikKalemi iscilik(double saat, String ustaNo) {
        return new IscilikKalemi("İşçilik", 1, 500.0, 0.20f, saat, ustaNo);
    }

    @BeforeEach
    void hazirla() {
        Depo<IsEmri> isEmirleri = new Depo<>();
        Depo<Arac> araclar = new Depo<>();
        Depo<Usta> ustalar = new Depo<>();
        Depo<Parca> parcalar = new Depo<>();

        ahmet = new Usta("Ahmet Kaya", "Motor", 500);
        mehmet = new Usta("Mehmet Can", "Elektrik", 650);
        ustalar.ekle(ahmet);
        ustalar.ekle(mehmet);

        araclar.ekle(new Otomobil("06ABC123", "Toyota", (short) 2020, 45000, "M001", "Sedan", (byte) 4));
        araclar.ekle(new ElektrikliOtomobil("34XYZ789", "Tesla", (short) 2023, 12000,
                "M002", "Sedan", (byte) 4, 75.0f, 92));
        araclar.ekle(new HafifTicari("35DEF456", "Ford", (short) 2019, 98000, "M003", 1200, true));

        parcalar.ekle(new Parca("BLT01", "Balata", 450, 12));
        parcalar.ekle(new Parca("FLT01", "Filtre", 120, 3));

        fren = new IsEmri("06ABC123", ahmet.getUstaNo(), "Fren");
        fren.durumAyarla(IsEmri.ISLEMDE);
        fren.kalemEkle(iscilik(2.0, ahmet.getUstaNo()));
        fren.durumAyarla(IsEmri.TAMAMLANDI);

        motor = new IsEmri("34XYZ789", mehmet.getUstaNo(), "Motor");
        motor.durumAyarla(IsEmri.ISLEMDE);
        motor.kalemEkle(iscilik(6.0, mehmet.getUstaNo()));

        bakim = new IsEmri("35DEF456", ahmet.getUstaNo(), "Bakım");
        bakim.durumAyarla(IsEmri.ISLEMDE);
        bakim.kalemEkle(iscilik(2.0, ahmet.getUstaNo()));
        bakim.durumAyarla(IsEmri.TAMAMLANDI);
        bakim.durumAyarla(IsEmri.TESLIM_EDILDI);

        isEmirleri.ekle(fren);
        isEmirleri.ekle(motor);
        isEmirleri.ekle(bakim);

        rapor = new RaporServisi(isEmirleri, araclar, ustalar, parcalar);
    }

    @Test
    void elektrikliAracOtomobilOlarakSayilmaz() {
        // [0] Otomobil, [1] Elektrikli, [2] Ticari
        int[] dagilim = rapor.aracTipiDagilimi();
        assertEquals(1, dagilim[0]);
        assertEquals(1, dagilim[1]);
        assertEquals(1, dagilim[2]);
    }

    @Test
    void gunlukCiroyaSadeceTamamlanmisIslerGirer() {
        // fren (1200, Tamamlandı) + bakım (1200, Teslim) = 2400; motor (İşlemde) sayılmaz
        assertEquals(2400.0, rapor.gunlukCiro(LocalDate.now()), 0.001);
        // Başka bir günün cirosu 0 olmalı
        assertEquals(0.0, rapor.gunlukCiro(LocalDate.now().minusDays(1)), 0.001);
    }

    @Test
    void isEmirleriOnceTutaraSonraNumarayaGoreSiralanir() {
        List<IsEmri> sirali = rapor.isEmirleriTutaraGore();
        // motor (3600) önce; fren ve bakım eşit (1200), numarası küçük olan önce
        assertSame(motor, sirali.get(0));
        assertSame(fren, sirali.get(1));
        assertSame(bakim, sirali.get(2));
    }

    @Test
    void ustaIsYukuTablosuDogruDoldurulur() {
        int[][] tablo = rapor.ustaIsYuku();
        // Satır 0: Ahmet → 1 Tamamlandı, 1 Teslim Edildi
        assertEquals(1, tablo[0][IsEmri.TAMAMLANDI]);
        assertEquals(1, tablo[0][IsEmri.TESLIM_EDILDI]);
        // Satır 1: Mehmet → 1 İşlemde
        assertEquals(1, tablo[1][IsEmri.ISLEMDE]);
        assertEquals(0, tablo[1][IsEmri.TAMAMLANDI]);
    }

    @Test
    void kritikStoktakiParcalarListelenir() {
        List<Parca> kritikler = rapor.kritikStokluParcalar();
        assertEquals(1, kritikler.size());
        assertEquals("FLT01", kritikler.get(0).getParcaKodu());
    }
}