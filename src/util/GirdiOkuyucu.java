package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Kullanıcıdan klavye girdisi okuyan yardımcı (utility) sınıftır.
 * <p>
 * Programın tamamı tek bir {@link Scanner} nesnesi kullanır; birden fazla
 * Scanner açmak aynı girdi akışında karışıklığa yol açacağı için Scanner
 * bu sınıfta bir kez oluşturulur ve tüm metotlar onu paylaşır.
 * <p>
 * Kullanıcı hatalı bir değer girdiğinde (örn. sayı beklenen yere harf,
 * yanlış biçimde tarih) program sonlanmaz; kullanıcı uyarılır ve aynı soru
 * yeniden sorulur. Sınıfta üç farklı exception türü yakalanır:
 * {@link InputMismatchException}, {@link NumberFormatException} ve
 * {@link DateTimeParseException}.
 * <p>
 * Sınıfın tüm metotları {@code static} olduğundan nesne oluşturulmasına
 * gerek yoktur; bunu engellemek için yapıcı {@code private} tanımlanmıştır.
 * Kullanım örneği: {@code int secim = GirdiOkuyucu.sayiOku("Seçim", 0, 10);}
 */
public class GirdiOkuyucu {

    /** Tüm programın paylaştığı tek klavye okuyucusu. */
    private static final Scanner scanner = new Scanner(System.in);

    /** Kullanıcıdan alınan tarihlerin biçimi (örn. 03.12.2026). */
    private static final DateTimeFormatter TARIH_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    // ---------- Yapıcı ----------

    /**
     * Bu sınıftan nesne oluşturulmasını engeller; metotlar
     * {@code GirdiOkuyucu.metotAdi(...)} biçiminde çağrılır.
     */
    private GirdiOkuyucu() {
    }

    // ---------- Tam sayı okuma ----------

    /**
     * Kullanıcıdan bir tam sayı okur.
     * <p>
     * Sayı yerine harf girilirse {@link InputMismatchException} yakalanır,
     * kullanıcı uyarılır ve geçerli bir sayı girilene kadar soru tekrarlanır.
     * Her okumadan sonra satır sonu {@code nextLine()} ile temizlenir; aksi
     * hâlde sonraki metin okumaları boş satır alır.
     *
     * @param mesaj kullanıcıya gösterilecek soru (örn. "Parça adedi")
     * @return kullanıcının girdiği tam sayı
     */
    public static int sayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj + ": ");
            try {
                int sayi = scanner.nextInt();
                scanner.nextLine();
                return sayi;
            } catch (InputMismatchException e) {
                System.out.println("Lütfen bir tamsayı giriniz.");
                scanner.nextLine();
            }
        }
    }

    /**
     * Kullanıcıdan belirli bir aralıkta tam sayı okur.
     * <p>
     * {@link #sayiOku(String)} metodunun aşırı yüklenmiş (overload) hâlidir;
     * harf kontrolü için o metodu çağırır, ardından sayının aralıkta olup
     * olmadığını denetler. Aralık dışındaki değerlerde kullanıcı uyarılır ve
     * {@code do-while} döngüsüyle soru yeniden sorulur. Menüde seçim almak
     * için kullanılır: {@code sayiOku("Seçim", 0, 10)}.
     *
     * @param mesaj kullanıcıya gösterilecek soru
     * @param min   kabul edilen en küçük değer (dahil)
     * @param max   kabul edilen en büyük değer (dahil)
     * @return {@code min} ile {@code max} arasında bir tam sayı
     */
    public static int sayiOku(String mesaj, int min, int max) {
        int sayi;
        do {
            sayi = sayiOku(mesaj + " (" + min + "-" + max + ")");
            if (sayi < min || sayi > max) {
                System.out.println("Lütfen " + min + " ile " + max + " arasında bir sayı giriniz.");
            }
        } while (sayi < min || sayi > max);
        return sayi;
    }

    // ---------- Ondalıklı sayı okuma ----------

    /**
     * Kullanıcıdan ondalıklı bir sayı okur (örn. fiyat, saat).
     * <p>
     * Girdi önce metin olarak okunur; virgül noktaya çevrildiği için
     * kullanıcı "12,5" ya da "12.5" yazabilir. Metin sayıya çevrilemezse
     * {@link NumberFormatException} yakalanır ve soru yeniden sorulur.
     * Satırın tamamı okunduğu için ayrıca satır sonu temizliği gerekmez.
     *
     * @param mesaj kullanıcıya gösterilecek soru (örn. "Birim fiyat")
     * @return kullanıcının girdiği ondalıklı sayı
     */
    public static double ondalikOku(String mesaj) {
        while (true) {
            System.out.print(mesaj + ": ");
            String satir = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(satir);
            } catch (NumberFormatException e) {
                System.out.println("Lütfen bir sayı giriniz (örn. 12.5).");
            }
        }
    }

    // ---------- Metin okuma ----------

    /**
     * Kullanıcıdan boş olmayan bir metin okur (örn. ad, plaka, açıklama).
     * <p>
     * Girdinin baştaki ve sondaki boşlukları temizlenir. Kullanıcı hiçbir
     * şey yazmazsa ya da yalnızca boşluk girerse uyarılır ve
     * {@code do-while} döngüsüyle soru yeniden sorulur.
     *
     * @param mesaj kullanıcıya gösterilecek soru (örn. "Plaka")
     * @return kenar boşlukları temizlenmiş, boş olmayan metin
     */
    public static String metinOku(String mesaj) {
        String metin;
        do {
            System.out.print(mesaj + ": ");
            metin = scanner.nextLine().trim();
            if (metin.isEmpty()) {
                System.out.println("Bu alan boş bırakılamaz.");
            }
        } while (metin.isEmpty());
        return metin;
    }

    // ---------- Tarih okuma ----------

    /**
     * Kullanıcıdan gg.aa.yyyy biçiminde bir tarih okur (örn. teslim tarihi).
     * <p>
     * Girdi {@link #TARIH_BICIMI} ile {@link LocalDate} nesnesine çevrilir.
     * Biçim hatalıysa ya da tarih geçersizse (örn. 32.13.2026)
     * {@link DateTimeParseException} yakalanır ve soru yeniden sorulur.
     *
     * @param mesaj kullanıcıya gösterilecek soru (örn. "Teslim tarihi")
     * @return kullanıcının girdiği tarih
     */
    public static LocalDate tarihOku(String mesaj) {
        while (true) {
            System.out.print(mesaj + " (gg.aa.yyyy): ");
            try {
                return LocalDate.parse(scanner.nextLine().trim(), TARIH_BICIMI);
            } catch (DateTimeParseException e) {
                System.out.println("Tarih biçimi hatalı, örnek: 03.12.2026");
            }
        }
    }
}