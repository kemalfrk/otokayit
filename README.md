# OtoKayit: Araç Servisi Kayıt Otomasyonu

Bir araç servisinin müşteri, araç, usta, parça stoğu ve iş emri kayıtlarını tutan Java konsol uygulaması.
Araç servise geldiğinde iş emri açılır ve bir ustaya atanır. Yapılan işçilik ve takılan parçalar iş emrine eklenir, parça stoktan düşer ve fatura KDV dahil hesaplanır.

**Ders:** BMT-209 Nesne Yönelimli Programlama, 2026-2027 Güz Dönemi, 1. Şube

## Grup Üyeleri

| Ad Soyad | Öğrenci No | GitHub |
|---|---|---|
| Kemal Faruk Talay | 25181617753 | [kemalfrk](https://github.com/kemalfrk) |
| Umut Selçuk | 24181616758 | [umutselcuk8](https://github.com/umutselcuk8) |

## Özellikler

- **Müşteri ve araç kaydı:** Otomobil, elektrikli otomobil ve hafif ticari araçlar desteklenir. Aynı plaka ikinci kez kaydedilemez.
- **İş emri takibi:** İş emri açılır, ustaya atanır, durumu güncellenir veya iptal edilir. Yalnızca izin verilen durum geçişleri yapılabilir.
- **Faturalama:** İşçilik ücreti, ustanın saatlik ücreti ve araç tipinin katsayısıyla hesaplanır. Fatura ara toplam, %20 KDV ve genel toplamı gösterir.
- **Araç geçmişi:** Plakaya göre eski iş emirleri, tahmini teslim tarihi ve gecikme bilgisi listelenir.
- **Raporlar:** Tarih, tutar veya plakaya göre sıralama, günlük ciro, usta iş yükü, araç tipi dağılımı ve en yüksek tutarlı iş emri.
- **Stok yönetimi:** Parça ekleme, fiyat güncelleme ve kritik stok listesi.
- **Eşzamanlı parça talebi benzetimi:** İki thread aynı parçayı ister. Stokta tek parça varsa yalnızca biri alır.
- **Kalıcı kayıt:** Veriler metin dosyalarında saklanır ve arka planda 60 saniyede bir otomatik kaydedilir.

## Gereksinimler

- JDK 17 veya üzeri
- Uygulama harici kütüphane gerektirmez. Testler için gereken JUnit jar dosyası `lib/` klasöründedir.

## Derleme ve Çalıştırma

```sh
git clone https://github.com/kemalfrk/otokayit.git
cd otokayit
javac -encoding UTF-8 -d out src/app/*.java src/model/*.java src/service/*.java src/util/*.java src/exception/*.java
java -cp out app.Main
```

Komutları proje kök klasöründe çalıştırın, çünkü program veri dosyalarını `veriler/` klasöründe arar.

Windows konsolunda Türkçe karakterler bozuk görünürse:

```sh
chcp 65001
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out app.Main
```

**IntelliJ IDEA:** Klasörü açın, proje SDK'sı olarak Java 17 seçin ve `src/app/Main.java` dosyasını çalıştırın. *Working directory* değeri proje kök klasörü olmalıdır.

## Birim Testleri

Projede 91 JUnit testi vardır. Önce kaynak kodları yukarıdaki gibi derleyin.

Windows:

```sh
javac -encoding UTF-8 -d out-test -cp "out;lib/junit-platform-console-standalone-6.1.2.jar" test/model/*.java test/service/*.java test/util/*.java
java -jar lib/junit-platform-console-standalone-6.1.2.jar execute -cp "out;out-test" --scan-classpath
```

Linux ve macOS'ta sınıf yolu ayıracı olarak `;` yerine `:` kullanın.

## Kullanım

```text
===== OTOKAYIT SERVİS =====
1. Müşteri ekle
2. Araç kaydet
3. İş emri aç ve ustaya ata
4. İş emri durumunu güncelle
5. İş emrine işlem/parça ekle
6. Fatura göster
7. Araç geçmişi
8. Raporlar
9. Stok işlemleri
10. Eşzamanlı parça talebi
0. Kaydet ve çık
```

İlk açılışta 3 örnek usta ve 5 örnek parça yüklenir. Denemek için önerilen sıra: 1 → 2 → 3 → 5 → 4 → 6 → 8. Menü 10 için stoğu 1 olan `P005` (Akü) parçası kullanılabilir.

Örnek fatura:

```text
========== FATURA ==========
İş emri : IE001
Plaka   : 06ABC123
Tarih   : 2026-12-28
Durum   : Tamamlandı
----------------------------
1. İşçilik Balata değişimi -> 2250,00 TL
2. Parça   Fren Balatası -> 1500,00 TL
----------------------------
Ara toplam : 3750,00 TL
KDV        : 750,00 TL
GENEL TOPLAM: 4500,00 TL (KDV dahil)
============================
```

### İş emri durumları

```mermaid
stateDiagram-v2
    s0: Açık
    s1: İşlemde
    s2: Parça Bekliyor
    s3: Tamamlandı
    s4: Teslim Edildi
    [*] --> s0
    s0 --> s1
    s1 --> s2
    s2 --> s1
    s1 --> s3
    s3 --> s4
    s4 --> [*]
```

Tamamlanmış bir iş emrine yeni işçilik veya parça eklenemez.

## Proje Yapısı

```text
otokayit/
├── src/
│   ├── app/         Main (giriş noktası), MenuYoneticisi
│   ├── model/       Varlık sınıfları ve arayüzler
│   ├── service/     ServisMerkezi, Depo<T>, StokYonetimi, RaporServisi, thread sınıfları
│   ├── util/        Dosya işlemleri, girdi okuma, hesaplama, tarih, biçimlendirme
│   └── exception/   Özel exception sınıfları
├── test/            JUnit birim testleri
├── lib/             JUnit jar dosyası
└── veriler/         Veri dosyaları (program çalışırken oluşur)
```

### Sınıf ilişkileri

```mermaid
classDiagram
    class Kayitli {
        <<interface>>
    }
    class Faturalanabilir {
        <<interface>>
    }
    class BataryaKontrollu {
        <<interface>>
    }
    class Arac {
        <<abstract>>
    }
    class FaturaKalemi {
        <<abstract>>
    }
    Kayitli <|.. Arac
    Kayitli <|.. Musteri
    Kayitli <|.. Usta
    Kayitli <|.. Parca
    Kayitli <|.. IsEmri
    Faturalanabilir <|.. IsEmri
    Arac <|-- Otomobil
    Arac <|-- HafifTicari
    Otomobil <|-- ElektrikliOtomobil
    BataryaKontrollu <|.. ElektrikliOtomobil
    FaturaKalemi <|-- IscilikKalemi
    FaturaKalemi <|-- ParcaKalemi
    IsEmri o-- FaturaKalemi
```

### Araç tipleri

| Sınıf | Dosyadaki tip kodu | İşçilik katsayısı | Bakım periyodu |
|---|---|---|---|
| `Otomobil` | `OTO` | 1,00 | 15.000 km |
| `ElektrikliOtomobil` | `EV` | 1,25 | 30.000 km |
| `HafifTicari` | `TICARI` | 1,15 | 10.000 km |

### Kullanılan nesne yönelimli programlama konuları

| Konu | Projedeki yeri |
|---|---|
| Soyut sınıf ve kalıtım | `Arac`, `FaturaKalemi` ve alt sınıfları |
| Arayüz | `Kayitli`, `Faturalanabilir`, `BataryaKontrollu` |
| Çok biçimlilik | `iscilikKatsayisi()`, `tutar()`, `dosyaSatiri()` |
| Generic sınıf ve metot | `Depo<T extends Kayitli>`, `Hesaplayici.enBuyuk()` |
| Koleksiyonlar | `ArrayList`, `HashSet`, `HashMap`, `LinkedHashMap`, `TreeMap` |
| Sıralama | `IsEmri` içinde `Comparable`, `RaporServisi` içinde `Comparator` |
| Özel exception | `GecersizDegerException` (unchecked), `KayitBulunamadiException` ve `StokYetersizException` (checked) |
| Singleton | `ServisMerkezi` |
| Thread ve senkronizasyon | `OtomatikKayitThread`, `ParcaTalepGorevi`, `StokYonetimi.parcaDus()` |
| Dosya işlemleri | `DosyaIslemleri` |

## Veri Dosyaları

Dosyalar `veriler/` klasöründe, UTF-8 kodlamayla ve alanları noktalı virgülle (`;`) ayrılmış olarak tutulur. Hatalı satırlar uyarı verilerek atlanır.

| Dosya | Alanlar |
|---|---|
| `musteriler.txt` | musteriNo; ad; soyad; telefon; email; kayitTarihi |
| `ustalar.txt` | ustaNo; adSoyad; uzmanlik; saatlikUcret; deneyimYili; aktif |
| `araclar.txt` | tip; plaka; marka; modelYili; kilometre; musteriNo; tipe özel alanlar |
| `parcalar.txt` | parcaKodu; ad; fiyat; stokAdedi; minStok |
| `isemirleri.txt` | isEmriNo; plaka; ustaNo; sikayet; acilisTarihi; durum |
| `kalemler.txt` | isEmriNo; tip (`I` işçilik, `P` parça); aciklama; miktar; birimFiyat; kdvOrani; tipe özel alanlar |

Çıkarken **0 (Kaydet ve çık)** seçeneğini kullanın. Pencere kapatılırsa son otomatik kayıttan sonraki değişiklikler kaybolur.
