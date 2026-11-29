package model;

/* İşçilik ve parça kalemlerinin ortak üst sınıfıdır. Tek başına bir
   kalem türü olmadığı için abstract tanımlanmıştır; tutar hesabı alt
   sınıflarda yapılır. */
public abstract class FaturaKalemi {
    private String aciklama;
    private int miktar;
    private double birimFiyat;
    private float kdvOrani;

    /* Alanlar setter'lar üzerinden atanır, böylece doğrulamalar yapıcıda da çalışır. */
    public FaturaKalemi(String aciklama, int miktar, double birimFiyat, float kdvOrani) {
        setAciklama(aciklama);
        setMiktar(miktar);
        setBirimFiyat(birimFiyat);
        setKdvOrani(kdvOrani);
    }

    /* Kalemin KDV hariç tutarını döndürür. Her alt sınıf kendine göre hesaplar. */
    public abstract double tutar();

    /* Kalem türünü döndürür: işçilik için 'I', parça için 'P'. */
    public abstract char kalemTipi();

    /* KDV tutarını hesaplar. Çalışma anında nesnenin ait olduğu alt sınıfın
    tutar() metodu çağrılır. */
    public double kdvTutari() {
        return tutar() * kdvOrani;
    }


    /* KDV dahil toplam tutarı döndürür. Hesaplama yönteminin alt sınıflarda
   değiştirilmemesi için final tanımlanmıştır. */
    public final double toplamTutar() {
        return tutar() + kdvTutari();
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        // TODO: null ya da boş değerde GecersizDegerException fırlatılacak
        this.aciklama = aciklama;
    }

    public int getMiktar() {
        return miktar;
    }

    public void setMiktar(int miktar) {
        // TODO: 1-100 aralığı dışında GecersizDegerException fırlatılacak
        this.miktar = miktar;
    }

    public double getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(double birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public float getKdvOrani() {
        return kdvOrani;
    }

    public void setKdvOrani(float kdvOrani) {
        this.kdvOrani = kdvOrani;
    }


    @Override
    public String toString() {
        return "FaturaKalemi{" + "aciklama='" + aciklama + '\'' + ", miktar=" + miktar + ", birimFiyat=" + birimFiyat + ", kdvOrani=" + kdvOrani + '}';
    }
}
