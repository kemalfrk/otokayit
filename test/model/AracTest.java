package model;

import exception.GecersizDegerException;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Arac} hiyerarşisinin ortak davranışlarının birim testleri:
 * plakaya göre eşitlik ve dosya satırından doğru alt sınıfın oluşturulması.
 */
class AracTest {

    @Test
    void aynıPlakaliAraclarEsitSayilir() {
        // Plaka farklı yazılmış ama normalize edilince aynı oluyor
        Arac a1 = new Otomobil("06 abc 123", "Toyota", (short) 2020, 45000, "M001", "Sedan", (byte) 4);
        Arac a2 = new Otomobil("06ABC123", "Honda", (short) 2018, 90000, "M002", "Hatchback", (byte) 5);

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    void hashSetAyniPlakayiBirKezTutar() {
        Set<Arac> araclar = new HashSet<>();
        araclar.add(new Otomobil("06ABC123", "Toyota", (short) 2020, 45000, "M001", "Sedan", (byte) 4));
        araclar.add(new Otomobil("06ABC123", "Honda", (short) 2018, 90000, "M002", "Hatchback", (byte) 5));

        assertEquals(1, araclar.size());
    }

    @Test
    void satirdanOlusturDogruAltSinifiUretir() {
        Arac oto = Arac.satirdanOlustur("OTO;06ABC123;Toyota;2020;45000;M001;Sedan;4");
        Arac ev = Arac.satirdanOlustur("EV;34XYZ789;Tesla;2023;12000;M002;Sedan;4;75.0;92");
        Arac ticari = Arac.satirdanOlustur("TICARI;35DEF456;Ford;2019;98000;M003;1200;true");

        assertInstanceOf(Otomobil.class, oto);
        assertInstanceOf(ElektrikliOtomobil.class, ev);
        assertInstanceOf(HafifTicari.class, ticari);
    }

    @Test
    void bilinmeyenAracTipiHataVerir() {
        assertThrows(GecersizDegerException.class,
                () -> Arac.satirdanOlustur("MOTOR;06ABC123;Honda;2020;1000;M001"));
    }
}