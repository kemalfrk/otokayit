package util;

import exception.GecersizDegerException;
import model.Arac;
import model.FaturaKalemi;
import model.IsEmri;
import model.IscilikKalemi;
import model.Musteri;
import model.Parca;
import model.ParcaKalemi;
import model.Usta;
import service.ServisMerkezi;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Verilerin dosyalardan okunmasını ve dosyalara yazılmasını sağlayan
 * yardımcı (utility) sınıftır.
 * <p>
 * Veriler proje klasöründeki {@code veriler} klasöründe, her satırı bir kayıt
 * olan ve alanları ';' ile ayrılmış metin dosyalarında tutulur. Yollar
 * göreli verilir ve {@link File#separator} ile birleştirilir; böylece
 * program Windows'ta da, Mac'te de çalışır.
 * <p>
 * Okumada iki farklı yapı kullanılır: {@code BufferedReader + FileReader}
 * ve {@code Scanner(File) + hasNextLine()}. Yazmada
 * {@code BufferedWriter + FileWriter} kullanılır. Dosyalar her durumda
 * kapansın diye hepsi try-with-resources içinde açılır.
 * <p>
 * Bozuk bir satır programı durdurmaz: satır atlanır ve kullanıcı uyarılır.
 */
public final class DosyaIslemleri {

    /** Veri dosyalarının bulunduğu klasör (proje klasörüne göre göreli). */
    private static final String VERI_KLASORU = "veriler";

    /** Müşteri dosyası: musteriNo;ad;soyad;telefon;email;kayitTarihi */
    private static final String MUSTERILER = "musteriler.txt";

    /** Usta dosyası: ustaNo;adSoyad;uzmanlik;saatlikUcret;deneyimYili;aktif */
    private static final String USTALAR = "ustalar.txt";

    /** Araç dosyası: tip;plaka;marka;modelYili;kilometre;musteriNo;ekAlanlar... */
    private static final String ARACLAR = "araclar.txt";

    /** Parça dosyası: parcaKodu;ad;fiyat;stokAdedi;minStok */
    private static final String PARCALAR = "parcalar.txt";

    /** İş emri dosyası: isEmriNo;plaka;ustaNo;sikayet;acilisTarihi;durum */
    private static final String IS_EMIRLERI = "isemirleri.txt";

    /**
     * Kalem dosyası:
     * işçilik → isEmriNo;I;aciklama;miktar;birimFiyat;kdvOrani;saat;ustaNo,
     * parça → isEmriNo;P;aciklama;miktar;birimFiyat;kdvOrani;parcaKodu
     */
    private static final String KALEMLER = "kalemler.txt";

    /**
     * Dosyadan okunan bir iş emrini "Açık" durumdan kaydedilen durumuna
     * getirmek için izlenecek geçerli geçişler. Satır indeksi hedef durumdur
     * (örn. hedef 4 "Teslim Edildi": Açık → İşlemde → Tamamlandı → Teslim Edildi).
     */
    private static final int[][] DURUM_YOLLARI = {
            {},
            {IsEmri.ISLEMDE},
            {IsEmri.ISLEMDE, IsEmri.PARCA_BEKLIYOR},
            {IsEmri.ISLEMDE, IsEmri.TAMAMLANDI},
            {IsEmri.ISLEMDE, IsEmri.TAMAMLANDI, IsEmri.TESLIM_EDILDI}
    };

    /** Bu sınıftan nesne oluşturulmasını engeller. */
    private DosyaIslemleri() {
    }

    // ---------- Yükleme ----------

    /**
     * Tüm verileri dosyalardan okuyup {@link ServisMerkezi}'ne yükler.
     * <p>
     * Klasör yoksa oluşturulur. Usta ya da parça kaydı hiç yoksa (ilk
     * çalıştırma ya da boş dosya) örnek ustalar ve parçalar yüklenir. Bilgi mesajı, hata olsa da olmasa da
     * {@code finally} bloğunda yazdırılır.
     */
    public static void tumunuYukle() {
        ServisMerkezi m = ServisMerkezi.getInstance();
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
        try {
            for (String satir : satirlariOku(USTALAR)) {
                try {
                    m.ustaEkle(Usta.satirdanOlustur(satir));
                } catch (GecersizDegerException e) {
                    satirAtlandi(USTALAR, e);
                }
            }
            for (String satir : satirlariScannerIleOku(PARCALAR)) {
                try {
                    m.getStok().parcaEkle(Parca.satirdanOlustur(satir));
                } catch (GecersizDegerException e) {
                    satirAtlandi(PARCALAR, e);
                }
            }
            if (m.tumUstalar().isEmpty()) {
                ornekUstalariYukle(m);
            }
            if (m.getStok().tumParcalar().isEmpty()) {
                ornekParcalariYukle(m);
            }
            for (String satir : satirlariOku(MUSTERILER)) {
                try {
                    m.musteriEkle(Musteri.satirdanOlustur(satir));
                } catch (GecersizDegerException e) {
                    satirAtlandi(MUSTERILER, e);
                }
            }
            for (String satir : satirlariOku(ARACLAR)) {
                try {
                    m.aracKaydet(Arac.satirdanOlustur(satir));
                } catch (Exception e) {
                    satirAtlandi(ARACLAR, e);
                }
            }
            isEmirleriniYukle(m);
        } catch (IOException e) {
            System.out.println("Veri dosyası okunamadı: " + e.getMessage());
        } finally {
            System.out.println("Yükleme tamamlandı: " + m.tumMusteriler().size() + " müşteri, "
                    + m.tumAraclar().size() + " araç, " + m.tumUstalar().size() + " usta, "
                    + m.getStok().tumParcalar().size() + " parça, "
                    + m.tumIsEmirleri().size() + " iş emri.");
        }
    }

    /**
     * İş emirlerini ve kalemlerini yükler.
     * <p>
     * {@code IsEmri} tamamlanmış bir iş emrine kalem eklenmesine izin vermediği
     * için her iş emri önce "Açık" olarak oluşturulur, kalemleri eklenir,
     * sonra {@link #DURUM_YOLLARI} izlenerek kaydedilen durumuna getirilir.
     *
     * @param m verilerin yükleneceği servis merkezi
     * @throws IOException dosya okunamazsa
     */
    private static void isEmirleriniYukle(ServisMerkezi m) throws IOException {
        Map<String, List<FaturaKalemi>> kalemler = kalemleriOku();
        for (String satir : satirlariOku(IS_EMIRLERI)) {
            try {
                int sonNoktaliVirgul = satir.lastIndexOf(';');
                int hedefDurum = Integer.parseInt(satir.substring(sonNoktaliVirgul + 1).trim());
                if (hedefDurum < 0 || hedefDurum >= DURUM_YOLLARI.length) {
                    throw new GecersizDegerException("Geçersiz durum: " + hedefDurum);
                }
                IsEmri e = IsEmri.satirdanOlustur(satir.substring(0, sonNoktaliVirgul + 1) + IsEmri.ACIK);
                List<FaturaKalemi> liste = kalemler.get(e.getIsEmriNo());
                if (liste != null) {
                    e.kalemEkle(liste);
                }
                for (int durum : DURUM_YOLLARI[hedefDurum]) {
                    e.durumAyarla(durum);
                }
                m.isEmriEkle(e);
            } catch (NumberFormatException | GecersizDegerException e) {
                satirAtlandi(IS_EMIRLERI, e);
            }
        }
    }

    /**
     * Kalem dosyasını okur ve kalemleri iş emri numarasına göre gruplar.
     *
     * @return iş emri no → o iş emrinin kalemleri
     * @throws IOException dosya okunamazsa
     */
    private static Map<String, List<FaturaKalemi>> kalemleriOku() throws IOException {
        Map<String, List<FaturaKalemi>> sonuc = new HashMap<>();
        for (String satir : satirlariOku(KALEMLER)) {
            String[] p = satir.split(";", -1);
            try {
                FaturaKalemi k;
                if (p[1].equals("I") && p.length == 8) {
                    k = new IscilikKalemi(p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4]),
                            Float.parseFloat(p[5]), Double.parseDouble(p[6]), p[7]);
                } else if (p[1].equals("P") && p.length == 7) {
                    k = new ParcaKalemi(p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4]),
                            Float.parseFloat(p[5]), p[6]);
                } else {
                    throw new GecersizDegerException("Hatalı kalem satırı: " + satir);
                }
                if (!sonuc.containsKey(p[0])) {
                    sonuc.put(p[0], new ArrayList<>());
                }
                sonuc.get(p[0]).add(k);
            } catch (NumberFormatException e) {
                System.out.println("Atlanan satır (" + KALEMLER + "): sayısal alan hatalı: " + satir);
            } catch (GecersizDegerException | ArrayIndexOutOfBoundsException e) {
                satirAtlandi(KALEMLER, e);
            }
        }
        return sonuc;
    }

    /**
     * Usta dosyası yoksa ya da boşsa örnek ustaları yükler; böylece program
     * iş emri açılamayacak şekilde boş açılmaz. Çıkışta dosyaya yazılırlar.
     *
     * @param m verilerin yükleneceği servis merkezi
     */
    private static void ornekUstalariYukle(ServisMerkezi m) {
        m.ustaEkle(new Usta("Ali Demir", "Mekanik", 800, (byte) 12));
        m.ustaEkle(new Usta("Ayşe Kaya", "Elektrik", 900, (byte) 8));
        m.ustaEkle(new Usta("Mehmet Can", "Kaporta", 700, (byte) 5));
        System.out.println("Usta kaydı bulunamadı: 3 örnek usta yüklendi.");
    }

    /**
     * Parça dosyası yoksa ya da boşsa örnek parçaları yükler. P005'in stoğu 1
     * olduğu için menü 10'daki eşzamanlı talep gösteriminde kullanılabilir.
     *
     * @param m verilerin yükleneceği servis merkezi
     */
    private static void ornekParcalariYukle(ServisMerkezi m) {
        m.getStok().parcaEkle(new Parca("P001", "Fren Balatası", 750, 12, (short) 5));
        m.getStok().parcaEkle(new Parca("P002", "Yağ Filtresi", 250, 20, (short) 5));
        m.getStok().parcaEkle(new Parca("P003", "Motor Yağı (1 L)", 420, 30, (short) 10));
        m.getStok().parcaEkle(new Parca("P004", "Buji", 350, 8, (short) 4));
        m.getStok().parcaEkle(new Parca("P005", "Akü", 3200, 1, (short) 2));
        System.out.println("Parça kaydı bulunamadı: 5 örnek parça yüklendi.");
    }

    // ---------- Kaydetme ----------

    /**
     * Tüm verileri dosyalara yazar.
     * <p>
     * Hem menüden (çıkışta) hem de otomatik kayıt thread'inden çağrılır.
     * {@code ServisMerkezi} üzerinde {@code synchronized} blok kullanıldığı için
     * kayıt sırasında başka bir thread verileri değiştiremez.
     */
    public static void tumunuKaydet() {
        ServisMerkezi m = ServisMerkezi.getInstance();
        new File(VERI_KLASORU).mkdirs();
        synchronized (m) {
            try {
                List<String> satirlar = new ArrayList<>();
                for (Musteri mu : m.tumMusteriler()) {
                    satirlar.add(mu.dosyaSatiri());
                }
                satirlariYaz(MUSTERILER, satirlar);

                satirlar = new ArrayList<>();
                for (Usta u : m.tumUstalar()) {
                    satirlar.add(u.dosyaSatiri());
                }
                satirlariYaz(USTALAR, satirlar);

                satirlar = new ArrayList<>();
                for (Arac a : m.tumAraclar()) {
                    satirlar.add(a.dosyaSatiri());
                }
                satirlariYaz(ARACLAR, satirlar);

                satirlar = new ArrayList<>();
                for (Parca p : m.getStok().tumParcalar()) {
                    satirlar.add(p.dosyaSatiri());
                }
                satirlariYaz(PARCALAR, satirlar);

                satirlar = new ArrayList<>();
                List<String> kalemSatirlari = new ArrayList<>();
                for (IsEmri e : m.tumIsEmirleri()) {
                    satirlar.add(e.dosyaSatiri());
                    for (FaturaKalemi k : e.getKalemler()) {
                        kalemSatirlari.add(kalemSatiri(e.getIsEmriNo(), k));
                    }
                }
                satirlariYaz(IS_EMIRLERI, satirlar);
                satirlariYaz(KALEMLER, kalemSatirlari);
            } catch (IOException e) {
                System.out.println("Veriler kaydedilemedi: " + e.getMessage());
            }
        }
    }

    /**
     * Bir fatura kalemini dosya satırına çevirir. Kalemin gerçek türü
     * {@code instanceof} ile anlaşılır ve alt sınıfa dönüştürülerek
     * (downcasting) türe özgü alanları okunur.
     *
     * @param isEmriNo kalemin ait olduğu iş emri
     * @param k        kalem
     * @return ';' ile ayrılmış satır
     */
    private static String kalemSatiri(String isEmriNo, FaturaKalemi k) {
        String ortak = isEmriNo + ";" + k.kalemTipi() + ";" + k.getAciklama().replace(";", ",")
                + ";" + k.getMiktar() + ";" + k.getBirimFiyat() + ";" + k.getKdvOrani();
        if (k instanceof IscilikKalemi) {
            IscilikKalemi ik = (IscilikKalemi) k;
            return ortak + ";" + ik.getSaat() + ";" + ik.getUstaNo();
        }
        ParcaKalemi pk = (ParcaKalemi) k;
        return ortak + ";" + pk.getParcaKodu();
    }

    // ---------- Dosya okuma / yazma yardımcıları ----------

    /**
     * @param dosyaAdi dosyanın adı
     * @return {@code veriler} klasörüne göre göreli yol (örn. "veriler/araclar.txt")
     */
    private static String yol(String dosyaAdi) {
        return VERI_KLASORU + File.separator + dosyaAdi;
    }

    /**
     * Dosyanın boş olmayan satırlarını {@code BufferedReader + FileReader} ile okur.
     * Boş satırlar {@code continue} ile atlanır. Dosya yoksa boş liste döner.
     *
     * @param dosyaAdi okunacak dosya
     * @return satırlar
     * @throws IOException okuma hatasında
     */
    private static List<String> satirlariOku(String dosyaAdi) throws IOException {
        List<String> satirlar = new ArrayList<>();
        File dosya = new File(yol(dosyaAdi));
        if (!dosya.exists()) {
            return satirlar;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                satirlar.add(satir);
            }
        }
        return satirlar;
    }

    /**
     * Dosyanın boş olmayan satırlarını {@code Scanner(File)} ve
     * {@code hasNextLine()} ile okur. Dosya yoksa boş liste döner.
     *
     * @param dosyaAdi okunacak dosya
     * @return satırlar
     * @throws IOException okuma hatasında
     */
    private static List<String> satirlariScannerIleOku(String dosyaAdi) throws IOException {
        List<String> satirlar = new ArrayList<>();
        File dosya = new File(yol(dosyaAdi));
        if (!dosya.exists()) {
            return satirlar;
        }
        try (Scanner tarayici = new Scanner(dosya, StandardCharsets.UTF_8)) {
            while (tarayici.hasNextLine()) {
                String satir = tarayici.nextLine();
                if (satir.trim().isEmpty()) {
                    continue;
                }
                satirlar.add(satir);
            }
        }
        return satirlar;
    }

    /**
     * Satırları dosyaya {@code BufferedWriter + FileWriter} ile yazar;
     * dosyada önceden bulunanların üzerine yazılır.
     *
     * @param dosyaAdi  yazılacak dosya
     * @param satirlar  yazılacak satırlar
     * @throws IOException yazma hatasında
     */
    private static void satirlariYaz(String dosyaAdi, List<String> satirlar) throws IOException {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(yol(dosyaAdi), StandardCharsets.UTF_8))) {
            for (String satir : satirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        }
    }

    /**
     * Okunamayan bir satır için uyarı yazar.
     *
     * @param dosyaAdi satırın okunduğu dosya
     * @param e        oluşan hata
     */
    private static void satirAtlandi(String dosyaAdi, Exception e) {
        System.out.println("Atlanan satır (" + dosyaAdi + "): " + e.getMessage());
    }
}