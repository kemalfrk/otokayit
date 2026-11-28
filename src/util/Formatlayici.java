package util;

import java.util.Locale;


/**
 * Metin doğrulama ve biçimlendirme işlemleri için yardımcı (utility) sınıf.
 * <p>
 * Plaka ve telefon numarası kontrolü ile para tutarlarının biçimlendirilmesi
 * bu sınıfta toplanır; böylece aynı kontrol kodu farklı sınıflarda tekrar
 * yazılmaz. Musteri ve Arac sınıflarının setter'ları bu metotları kullanır.
 * <p>
 * Sınıf {@code final}'dır (kalıtım alınamaz) ve yapıcısı {@code private}'tır
 * (nesnesi oluşturulamaz); tüm metotları static olarak çağrılır.
 */


public final class Formatlayici {

    /** Plaka uzunluğunun alt sınırı (örn. "34A1234" → 7 karakter). */
    private static final int MIN_PLAKA_UZUNLUGU = 7;

    /** Plaka uzunluğunun üst sınırı (örn. "06ABC1234" → 9 karakter). */
    private static final int MAKS_PLAKA_UZUNLUGU = 9;

    /** Türkiye'deki en büyük il plaka kodu. */
    private static final int MAKS_IL_KODU = 81;

    /** Telefon numarasının olması gereken uzunluğu (örn. "05321234567"). */
    private static final int TELEFON_UZUNLUGU = 11;

    private Formatlayici() {
    }

    /**
     * Kullanıcının girdiği plakayı standart biçime getirir: baştaki ve
     * sondaki boşlukları siler, büyük harfe çevirir, aradaki boşlukları kaldırır.
     * <p>
     * Örnek: {@code " 06 abc 123 "} → {@code "06ABC123"}
     * <p>
     * Büyük harfe çevirirken {@link Locale#ROOT} kullanılır; aksi halde Türkçe
     * bölge ayarlı bilgisayarda "i" harfi "İ" (noktalı) olur ve plaka bozulur.
     *
     * @param plaka kullanıcının girdiği plaka
     * @return normalize edilmiş plaka; parametre null ise null
     */


    public static String plakaNormalizeEt(String plaka){
        if(plaka==null){
            return null;
        }
        return plaka.trim().toUpperCase(Locale.ROOT).replace(" ", "");

    }
    public static boolean plakaGecerliMi(String plaka) {
        // 0. Normalize et; null ise geçersiz
        plaka = plakaNormalizeEt(plaka);
        if (plaka == null) {
            return false;
        }
        // 1. Uzunluk kontrolü
        int uzunluk = plaka.length();
        if (uzunluk < MIN_PLAKA_UZUNLUGU || uzunluk > MAKS_PLAKA_UZUNLUGU) {
            return false;
        }

        // 2. İl kodu: ilk iki karakter rakam olmalı ve 1-81 arasında olmalı.
        // parseInt'ten önce rakam kontrolü yapılır, böylece NumberFormatException oluşmaz.
        if (!Character.isDigit(plaka.charAt(0)) || !Character.isDigit(plaka.charAt(1))) {
            return false;
        }
        int ilKodu = Integer.parseInt(plaka.substring(0, 2));
        if (ilKodu < 1 || ilKodu > MAKS_IL_KODU) {
            return false;
        }

        // 3. İl kodundan sonraki harfleri say. İlk rakam görüldüğünde döngüden çıkılır.
        // i döngünün dışında tanımlanır; döngü bitince harflerin bittiği konumu gösterir.
        int i;
        int harfSayisi = 0;
        for (i = 2; i < uzunluk; i++) {
            char c = plaka.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                harfSayisi++;
            } else {
                break;
            }
        }
        if (harfSayisi < 1 || harfSayisi > 3) {
            return false;
        }

        // 4. Kalan karakterler: 2-4 tane olmalı ve hepsi rakam olmalı
        int rakamSayisi = uzunluk - i;
        if (rakamSayisi < 2 || rakamSayisi > 4) {
            return false;
        }
        for (int j = i; j < uzunluk; j++) {
            if (!Character.isDigit(plaka.charAt(j))) {
                return false;
            }
        }

        return true;
    }
    /**
     * Telefon numarasının geçerli olup olmadığını kontrol eder.
     * <p>
     * Kurallar: tam 11 karakter, "0" ile başlar, tüm karakterler rakamdır.
     * Örnek: "05321234567" geçerli, "5321234567" (10 hane) geçersiz.
     *
     * @param telefon kontrol edilecek telefon numarası
     * @return telefon geçerliyse true, değilse false
     */
    public static boolean telefonGecerliMi(String telefon) {
        if (telefon == null) {
            return false;
        }
        if (telefon.length() != TELEFON_UZUNLUGU) {
            return false;
        }
        if (!telefon.startsWith("0")) {
            return false;
        }
        for (int i = 0; i < telefon.length(); i++) {
            if (!Character.isDigit(telefon.charAt(i))) {
                return false;
            }
        }
        return true;
    }
    /**
     * Para tutarını iki ondalık basamakla ve "TL" ekiyle biçimlendirir.
     * <p>
     * Örnek: {@code 1234.5} → {@code "1234,50 TL"} (ondalık ayracı bilgisayarın
     * bölge ayarına göre virgül veya nokta olabilir).
     *
     * @param tutar biçimlendirilecek tutar
     * @return biçimlendirilmiş tutar metni
     */

    public static String paraFormatla(double tutar) {
        return String.format("%.2f TL", tutar);
    }

    /**
     * Para tutarını biçimlendirir ve KDV'nin dahil olup olmadığını belirtir.
     * {@link #paraFormatla(double)} metodunun aşırı yüklenmiş (overload) halidir.
     * <p>
     * Örnek: {@code paraFormatla(1234.5, true)} → {@code "1234,50 TL (KDV dahil)"}
     *
     * @param tutar    biçimlendirilecek tutar
     * @param kdvDahil tutar KDV dahilse true, hariçse false
     * @return biçimlendirilmiş tutar metni ve KDV bilgisi
     */

    public static String paraFormatla(double tutar, boolean kdvDahil) {
        return paraFormatla(tutar) + (kdvDahil ? " (KDV dahil)" : " (KDV hariç)");
    }

}
