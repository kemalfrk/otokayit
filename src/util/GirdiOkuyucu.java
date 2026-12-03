package util;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Kullanıcıdan klavye girdisi okuyan yardımcı (utility) sınıftır.
 * <p>
 * Programın tamamı tek bir {@link Scanner} nesnesi kullanır; birden fazla
 * Scanner açmak aynı girdi akışında karışıklığa yol açacağı için Scanner
 * bu sınıfta bir kez oluşturulur ve tüm metotlar onu paylaşır.
 * <p>
 * Kullanıcı hatalı bir değer girdiğinde (örn. sayı beklenen yere harf)
 * program sonlanmaz; kullanıcı uyarılır ve aynı soru yeniden sorulur.
 * <p>
 * Sınıfın tüm metotları {@code static} olduğundan nesne oluşturulmasına
 * gerek yoktur; bunu engellemek için yapıcı {@code private} tanımlanmıştır.
 * Kullanım örneği: {@code int secim = GirdiOkuyucu.sayiOku("Seçim", 0, 10);}
 */
public class GirdiOkuyucu {

    /** Tüm programın paylaştığı tek klavye okuyucusu. */
    private static final Scanner scanner = new Scanner(System.in);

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
}