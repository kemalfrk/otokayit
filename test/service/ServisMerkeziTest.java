package service;

import exception.GecersizDegerException;
import exception.KayitBulunamadiException;
import exception.StokYetersizException;
import model.Arac;
import model.ElektrikliOtomobil;
import model.FaturaKalemi;
import model.IsEmri;
import model.Musteri;
import model.Otomobil;
import model.Parca;
import model.Usta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link ServisMerkezi} sınıfının birim testleri.
 * <p>
 * Kapsanan davranışlar:
 * <ul>
 *   <li>Singleton: her çağrıda aynı nesnenin dönmesi</li>
 *   <li>Araç kaydında plaka tekilliği ve sahibin kayıtlı olması</li>
 *   <li>İşçilik ücretinin araç tipine göre katsayıyla hesaplanması</li>
 *   <li>Parça kullanımında stoktan düşme ve tamamlanmış iş emri kuralı</li>
 *   <li>Araç geçmişinin plakaya göre iç içe koleksiyonda tutulması</li>
 * </ul>
 * ServisMerkezi Singleton olduğu için tüm testler aynı nesneyi paylaşır ve
 * kayıtlar testler arasında silinmez. Bu yüzden her test kendi plakasını ve
 * parça kodunu üretir; sonuçlar sabit numaralarla değil, testin kendi
 * oluşturduğu kayıtlar üzerinden karşılaştırılır.
 */
class ServisMerkeziTest {

    /** Testler arasında çakışmayan plaka ve parça kodu üretmek için sayaç. */
    private static int sayac = 100;

    /** Testlerin paylaştığı tek servis merkezi. */
    private ServisMerkezi merkez;

    /** Her testte yeniden oluşturulan araç sahibi. */
    private Musteri musteri;

    /** Saatlik ücreti 900 TL olan usta. */
    private Usta usta;

    /**
     * Her test yeni bir müşteri ve 900 TL/saat ücretli bir ustayla başlar.
     */
    @BeforeEach
    void hazirla() {
        merkez = ServisMerkezi.getInstance();
        musteri = new Musteri("Test", "Müşteri", "05321234567");
        merkez.musteriEkle(musteri);
        usta = new Usta("Test Usta", "Elektrik", 900);
        merkez.ustaEkle(usta);
    }

    /** Daha önce kullanılmamış, geçerli biçimde bir plaka üretir (örn. 06TS101). */
    private static String yeniPlaka() {
        sayac++;
        return "06TS" + sayac;
    }

    /** Testin müşterisine ait bir otomobil oluşturup kaydeder. */
    private Arac otomobilKaydet(String plaka) throws KayitBulunamadiException {
        Arac a = new Otomobil(plaka, "Renault", (short) 2019, 85000,
                musteri.getMusteriNo(), "Sedan", (byte) 4);
        merkez.aracKaydet(a);
        return a;
    }

    /** Stoğa testin kendine ait bir parça ekler ve kodunu döndürür. */
    private String parcaEkle(int stokAdedi) {
        sayac++;
        String kod = "PT" + sayac;
        merkez.getStok().parcaEkle(new Parca(kod, "Test Parçası", 250, stokAdedi, (short) 1));
        return kod;
    }

    // ---------- Singleton ----------

    /** Singleton: getInstance() her çağrıda aynı nesneyi döndürür. */
    @Test
    void getInstanceHerZamanAyniNesneyiDondurur() {
        assertSame(ServisMerkezi.getInstance(), ServisMerkezi.getInstance());
    }

    // ---------- Araç kaydı ----------

    /** Aynı plaka küçük harfle yazılsa bile ikinci kez kaydedilemez; HashSet.add false döner. */
    @Test
    void ayniPlakaIkinciKezKaydedilemez() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        Arac ilk = new Otomobil(plaka, "Renault", (short) 2019, 85000,
                musteri.getMusteriNo(), "Sedan", (byte) 4);
        Arac ikinci = new Otomobil(plaka.toLowerCase(), "Fiat", (short) 2018, 1000,
                musteri.getMusteriNo(), "Hatchback", (byte) 4);
        assertTrue(merkez.aracKaydet(ilk));
        assertFalse(merkez.aracKaydet(ikinci));   // HashSet: plakaya göre eşit
    }

    /** Sahibi kayıtlı olmayan araç KayitBulunamadiException ile reddedilir. */
    @Test
    void sahibiKayitliOlmayanAracReddedilir() {
        Arac a = new Otomobil(yeniPlaka(), "Renault", (short) 2019, 85000,
                "M999", "Sedan", (byte) 4);
        assertThrows(KayitBulunamadiException.class, () -> merkez.aracKaydet(a));
    }

    /** Araç, plaka boşluklu ve küçük harfle yazılsa da bulunur. */
    @Test
    void aracBoslukluVeKucukHarfliPlakaylaBulunur() throws KayitBulunamadiException {
        String plaka = yeniPlaka();                         // örn. 06TS103
        otomobilKaydet(plaka);
        String yazim = " " + plaka.substring(0, 2) + " " + plaka.substring(2, 4).toLowerCase()
                + " " + plaka.substring(4) + " ";           // " 06 ts 103 "
        assertEquals(plaka, merkez.aracBul(yazim).getPlaka());
    }

    /** aracBul(Musteri) overload'u müşterinin tüm araçlarını döndürür. */
    @Test
    void musterininAraclariListelenir() throws KayitBulunamadiException {
        otomobilKaydet(yeniPlaka());
        otomobilKaydet(yeniPlaka());
        assertEquals(2, merkez.aracBul(musteri).size());   // overload: aracBul(Musteri)
    }

    // ---------- İş emri ve işçilik ----------

    /** Kayıtlı olmayan bir ustaya iş emri açılamaz. */
    @Test
    void olmayanUstayaIsEmriAcilamaz() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        otomobilKaydet(plaka);
        assertThrows(KayitBulunamadiException.class, () -> merkez.isEmriAc(plaka, "U999", "Fren sesi"));
    }

    /** Otomobilde katsayı 1.0 olduğu için birim fiyat ustanın saatlik ücretine eşittir. */
    @Test
    void otomobildeIscilikUcretiUstaUcretidir() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        otomobilKaydet(plaka);
        IsEmri e = merkez.isEmriAc(plaka, usta.getUstaNo(), "Bakım");
        merkez.iscilikEkle(e.getIsEmriNo(), "Periyodik bakım", 2);
        FaturaKalemi k = e.getKalemler().get(0);
        assertEquals(900, k.getBirimFiyat(), 0.001);        // 900 × 1.0
        assertEquals(1800, k.tutar(), 0.001);               // 2 saat
    }

    /**
     * Aynı usta elektrikli araçta çalışınca işçilik %25 pahalıdır:
     * a.iscilikKatsayisi() çağrısı Arac referansı üzerinden yapılır,
     * ElektrikliOtomobil'in sürümü çalışır (dinamik bağlama).
     */
    @Test
    void elektrikliAractaIscilikKatsayiylaArtar() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        merkez.aracKaydet(new ElektrikliOtomobil(plaka, "Tesla", (short) 2023, 20000,
                musteri.getMusteriNo(), "Sedan", (byte) 4, 75f, 60));
        IsEmri e = merkez.isEmriAc(plaka, usta.getUstaNo(), "Şarj sorunu");
        merkez.iscilikEkle(e.getIsEmriNo(), "Batarya kontrolü", 4);
        FaturaKalemi k = e.getKalemler().get(0);
        assertEquals(1125, k.getBirimFiyat(), 0.001);       // 900 × 1.25
        assertEquals(4500, k.tutar(), 0.001);
    }

    // ---------- Parça kullanımı ----------

    /** Parça kullanılınca stoktan düşülür ve iş emrine parça kalemi eklenir. */
    @Test
    void parcaKullanilincaStokDuserVeKalemEklenir()
            throws KayitBulunamadiException, StokYetersizException {
        String plaka = yeniPlaka();
        otomobilKaydet(plaka);
        String kod = parcaEkle(10);
        IsEmri e = merkez.isEmriAc(plaka, usta.getUstaNo(), "Filtre değişimi");
        merkez.parcaKullan(e.getIsEmriNo(), kod, 4);
        assertEquals(6, merkez.getStok().parcaBul(kod).getStokAdedi());
        assertEquals(1, e.getKalemler().size());
        assertEquals(1000, e.araToplam(), 0.001);           // 4 × 250
    }

    /** Stok yetmezse StokYetersizException fırlatılır; ne stok değişir ne kalem eklenir. */
    @Test
    void stokYetmezseKalemEklenmez() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        otomobilKaydet(plaka);
        String kod = parcaEkle(2);
        IsEmri e = merkez.isEmriAc(plaka, usta.getUstaNo(), "Filtre değişimi");
        assertThrows(StokYetersizException.class, () -> merkez.parcaKullan(e.getIsEmriNo(), kod, 5));
        assertEquals(2, merkez.getStok().parcaBul(kod).getStokAdedi());
        assertTrue(e.getKalemler().isEmpty());
    }

    /**
     * Tamamlanmış iş emrine parça eklenemez; kontrol stoktan düşmeden önce
     * yapıldığı için stok değişmez.
     */
    @Test
    void tamamlanmisIsEmrineParcaEklenmezStokDusmez() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        otomobilKaydet(plaka);
        String kod = parcaEkle(10);
        IsEmri e = merkez.isEmriAc(plaka, usta.getUstaNo(), "Fren sesi");
        merkez.durumGuncelle(e.getIsEmriNo(), IsEmri.ISLEMDE);
        merkez.durumGuncelle(e.getIsEmriNo(), IsEmri.TAMAMLANDI);
        assertThrows(GecersizDegerException.class, () -> merkez.parcaKullan(e.getIsEmriNo(), kod, 1));
        assertEquals(10, merkez.getStok().parcaBul(kod).getStokAdedi());   // kontrol düşmeden önce
    }

    // ---------- Araç geçmişi ----------

    /** Her plakanın iş emirleri iç içe koleksiyonda ayrı bir listede tutulur. */
    @Test
    void aracGecmisiPlakayaGoreAyriTutulur() throws KayitBulunamadiException {
        String plaka1 = yeniPlaka();
        String plaka2 = yeniPlaka();
        otomobilKaydet(plaka1);
        otomobilKaydet(plaka2);
        merkez.isEmriAc(plaka1, usta.getUstaNo(), "Bakım");
        merkez.isEmriAc(plaka1, usta.getUstaNo(), "Lastik");
        merkez.isEmriAc(plaka2, usta.getUstaNo(), "Fren");
        assertEquals(2, merkez.aracGecmisi(plaka1).size());
        assertEquals(1, merkez.aracGecmisi(plaka2).size());
    }

    /** İptal edilen iş emri hem depodan hem de aracın geçmişinden silinir. */
    @Test
    void iptalEdilenIsEmriGecmistenDeSilinir() throws KayitBulunamadiException {
        String plaka = yeniPlaka();
        otomobilKaydet(plaka);
        IsEmri e = merkez.isEmriAc(plaka, usta.getUstaNo(), "Yanlış kayıt");
        merkez.isEmriIptal(e.getIsEmriNo());
        List<IsEmri> gecmis = merkez.aracGecmisi(plaka);
        assertTrue(gecmis.isEmpty());
        assertThrows(KayitBulunamadiException.class, () -> merkez.isEmriBul(e.getIsEmriNo()));
    }
}