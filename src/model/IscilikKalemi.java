package model;

/* Ustanın yaptığı işçiliği temsil eden fatura kalemidir. FaturaKalemi'nden
   türetilmiştir; tutar, çalışılan saat ile saatlik ücret üzerinden hesaplanır. */
public class IscilikKalemi extends FaturaKalemi {
    private double saat;
    private String ustaNo;

    /* Ortak alanlar super(...) ile üst sınıfın yapıcısına gönderilir,
       saat ve usta numarası bu sınıfta atanır. */
    public IscilikKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani, double saat, String ustaNo) {
        super(aciklama, miktar, birimFiyat, kdvOrani);
        setSaat(saat);
        setUstaNo(ustaNo);
    }

    /* İşçilik tutarını döndürür: saat x saatlik ücret. */
    @Override
    public double tutar() {
        return saat * getBirimFiyat();
    }

    /* İşçilik kalemleri 'I' harfiyle gösterilir. */
    @Override
    public char kalemTipi() {
        return 'I';
    }


    public double getSaat() {
        return saat;
    }

    public void setSaat(double saat) {
        this.saat = saat;
    }

    public String getUstaNo() {
        return ustaNo;
    }

    public void setUstaNo(String ustaNo) {
        this.ustaNo = ustaNo;
    }


    /* Üst sınıfın toString() çıktısı super ile çağrılarak işçilik bilgileriyle birlikte gösterilir. */
    @Override
    public String toString() {
        return "IscilikKalemi{" + "saat=" + saat + ", ustaNo='" + ustaNo + '\'' + '}' + " " + super.toString();
    }

}
