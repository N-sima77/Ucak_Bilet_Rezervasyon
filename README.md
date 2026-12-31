# Uçak Bileti Rezervasyon Sistemi

Bilet sınıfı, ekstralar ve indirimlerle fiyatlanan, rezervasyonun yaşam döngüsünü yöneten ve serbest metinden rezervasyon isteği çıkaran bir **yapay zekâ asistanı** içeren konsol tabanlı bir uçak bileti rezervasyon sistemidir. Projenin asıl amacı, derste işlenen tasarım kalıplarını gerçekçi bir problem üzerinde **açıkça** göstermektir.

> **📌 Güncel Sürüm Notu:** Bu projenin güncel sürümü **Kotlin** diline taşınmış olup ./kotlin klasörü altında geliştirilmektedir. İlerleyen aşamada mevcut Android hava durumu uygulamasıyla birleştirilmesi planlanmaktadır.
>
> **✅ 1. Genişletme Tamamlandı:**
> * **Singleton (`PnrUretici`):** Klasik GoF biçiminde (`private constructor`, `ornegiAl()`, çift kontrollü kilitleme) merkezi ve iş parçacığı güvenli PNR üretimi eklendi.
> * **Command (`Komut`, `IslemYoneticisi`, `OdemeKomutu`, `CheckInKomutu`, `IptalKomutu`):** Ödeme, check-in ve iptal işlemleri komut nesnesine dönüştürülerek işlem geçmişi ve geri alma desteği eklendi.
> * **Test Durumu:** Kotlin sürümünde toplam **101/101 birim test** başarıyla geçmektedir (`kotlin/README.md`).
> **✅ 2. Genişletme Tamamlandı:**
> - **Facade** (`UcakBiletiSistemi`): Rezervasyon alt sistemi (`RezervasyonServisi`) ve yapay zekâ asistanı tek bir cephe sınıfında birleştirildi. Sunum katmanı (`Konsol`) artık iki ayrı bağımlılık yerine yalnızca `UcakBiletiSistemi`'ni tanır ve doğal dil ile rezervasyon akışı (`asistanlaRezervasyon`) tek çağrıya indirgendi.
> - **Composite** (`RezervasyonBileseni`, `Rezervasyon`, `RezervasyonGrubu`): Aile/ekip rezervasyonlarını tekil bir bilet gibi yönetebilmek için ağaç yapısı ve ortak arayüz eklendi (`toplamTutar()`, `ode()`, `checkIn()`, `iptal()`, `ozet()`, `yapraklar()`). Konsol menüsüne grup oluşturma (10), grup işlemi (11) ve grup listeleme (12) seçenekleri eklendi.
> - **Command ile Sinerji (Atomik / Ya Hep Ya Hiç):** Grup işlemlerinde elemanlardan biri başarısız olursa önceki işlemlerin tutarlı kalması için 1. genişletmedeki **Command** geri alma (`geriAl()`) mekanizması devreye alınarak rollback güvenliği sağlandı.
> - **Test Durumu:** Kotlin sürümünde toplam **135/135** birim test başarıyla geçmektedir (`kotlin/README.md`).

---
## Problem

Bir havayolu rezervasyon sisteminde fiyat ve kurallar tek bir değere indirgenemez:

* Bilet sınıfı (Ekonomi, Business, Promosyon) hem fiyatı hem **satış ve iade kurallarını** değiştirir (örneğin Promosyon bilet yalnızca yurt içi seferlerde satılır ve iade edilmez).

* Ekstralar (ek bagaj, öncelikli biniş, sıcak yemek) rotaya göre farklı fiyatlanır ve istenen kombinasyonda eklenir.

* İndirim türü (öğrenci, sadakat, kampanya) çalışma zamanında seçilir.

* Rezervasyon *Opsiyonlu → Ödendi → Check-in yapıldı / İptal* durumlarından geçer; ödenmemiş bilete check-in yapılamaz.

* Her durum değişikliğinde e-posta, SMS ve log tetiklenir.

* Kullanıcı serbest metinle talep yazabilir; bir dil modeli bunu yapılandırılmış isteğe çevirir, ama **kullanıcı onaylamadan hiçbir işlem yapılmaz**.

Bu kuralları iç içe `if/else` bloklarına dönüştürmeden, yeni bir bilet türü, ekstra, bildirim kanalı ya da model sağlayıcısı eklemenin mevcut kodu bozmadığı bir tasarım hedeflenmiştir.

## Kurulum ve Hızlı Başlangıç

Gereksinim: **Python 3.10 veya üstü** (harici kütüphane kurulumu gerekmez, standart kütüphane ile çalışır).

```
# 1. Repoyu bilgisayarınıza klonlayın
git clone https://github.com/<kullanici-adi>/ucak-bileti-rezervasyon.git
cd ucak-bileti-rezervasyon

# 2. Uygulamayı farklı modlarda çalıştırın
python main.py --demo        # Rezervasyon, State ve Observer demosu
python main.py --ai-demo     # Yapay zekâ asistanı simülasyonu (API anahtarı gerekmez)
python main.py               # Etkileşimli konsol menüsü

```

*(Not: Windows ortamında `python` komutu tanınmazsa yerine `py` kullanabilirsiniz. Gerçek Gemini API kullanmak isterseniz `GEMINI_API_KEY` ortam değişkenini tanımlayabilirsiniz; tanımlanmazsa sistem otomatik olarak `SahteLLM` simülasyonu ile çalışır.)*

## Tasarım Kalıpları

Her kalıp, gerçek bir sorunu çözer; kaldırıldığında tasarım bozulur. Ayrıntılı mimari rapor ve değerlendirmeler için [**RAPOR_ISKELETI.md**](RAPOR_ISKELETI.md) dosyasına bakabilirsiniz.

| \# | Kalıp | Tür | Çözdüğü Sorun | İlgili Dosya | 
| ----- | ----- | ----- | ----- | ----- | 
| 1 | **Factory Method** | Yaratımsal | Bilet sınıfına göre üretim ve satış kuralı | [`domain/biletler.py`](domain/biletler.py) | 
| 2 | **Decorator** | Yapısal | Ekstra kombinasyonlarında sınıf patlaması | [`domain/ekstralar.py`](domain/ekstralar.py) | 
| 3 | **State** | Davranışsal | Duruma göre geçerli/geçersiz işlemler | [`domain/durumlar.py`](domain/durumlar.py) | 
| 4 | **Observer** | Davranışsal | Durum değişince birden çok tarafı bilgilendirme | [`domain/olaylar.py`](domain/olaylar.py) | 
| 5 | **Adapter** | Yapısal | Dil modeli sağlayıcısından bağımsızlık, anahtarsız test | [`ai/adapterlar.py`](ai/adapterlar.py) | 
| 6 | **Decorator** *(ikinci kullanım)* | Yapısal | Model çağrısına tekrar deneme, önbellek ve log ekleme | [`ai/dekoratorlar.py`](ai/dekoratorlar.py) | 
| 7 | **Chain of Responsibility** | Davranışsal | Güvenilmez model çıktısını kural kural doğrulama | [`ai/dogrulama.py`](ai/dogrulama.py) | 
| – | Strategy → **lambda** *(dile gömülü, 1/2)* | Davranışsal | İndirim kuralları | [`domain/indirimler.py`](domain/indirimler.py) | 
| – | Visitor → **match-case** *(dile gömülü, 2/2)* | Davranışsal | Bilet türüne göre e-bilet metni | [`domain/e_bilet.py`](domain/e_bilet.py) | 

Üç GoF grubunun (yaratımsal, yapısal, davranışsal) hepsinden kalıp mevcuttur. Dile gömülü karşılıklar **en fazla iki** kalıp için kullanılmıştır. `logging`, `dataclasses`, `abc` gibi dil/kütüphane yapıları kalıp sayısına **dahil edilmemiştir**.

## Mimari

Katmanlı mimari uygulanmıştır: üst katman alt katmanı çağırır, **alan (`domain`) katmanı hiçbir dış katmana bağımlı değildir**.

```
flowchart TD
    CLI["presentation<br/>konsol menüsü"] --> AI["ai<br/>asistan, doğrulama, adapter"]
    CLI --> SRV["services<br/>RezervasyonServisi"]
    AI --> SRV
    SRV --> DOM["domain<br/>kalıplar ve iş kuralları"]
    SRV --> REP["repository<br/>bellek içi depolar"]
    REP --> DOM
    AI --> DOM

```

## Yapay Zekâ Asistanı

Kullanıcı serbest metinle talep yazar; model bunu yapılandırılmış bir rezervasyon isteğine çevirir:

```
"Ankara'ya öğrenci indirimiyle, bagajlı bir ekonomi bileti istiyorum"
   → {sefer: TK101, sınıf: ekonomi, ekstra: [bagaj], indirim: ogrenci}

```

* Model yalnızca **öneri** üretir; çıktısı doğrulama zincirinden (`SemaDogrulayici → SeferDogrulayici → SecenekDogrulayici`) geçer ve **kullanıcı onaylamadan işlem yapılmaz**.

* Bozuk çıktı, olmayan sefer ve talimat değiştirme (*prompt injection*) denemeleri zincirde reddedilir.

* API anahtarı yoksa **sahte model (`SahteLLM`)** kullanılır; `GEMINI_API_KEY` tanımlanırsa Google Gemini API devreye girer.

## Test Dokümantasyonu

Projede tüm tasarım kalıplarının davranışlarını, soyut sınıfların doğrudan örneklenememesini ve yapay zekâ hata/güvenlik senaryolarını doğrulayan **32 adet birim test** yer almaktadır. Testler yalnızca standart `unittest` kütüphanesini kullanır.

**Tüm testleri çalıştırmak için:**

```
python -m unittest discover -s tests -t . -v

```

* [`tests/test_kaliplar.py`](tests/test_kaliplar.py): Factory Method kuralları, Decorator fiyat zinciri, State geçişleri ve Observer bildirim testleri.

* [`tests/test_ai.py`](tests/test_ai.py): Adapter, LLM Decorator sırası (log/önbellek/tekrar deneme), doğrulama zinciri ve prompt injection testleri.

## Proje Yapısı

```
ucak-bileti-rezervasyon/
├── main.py                          # Giriş noktası: menü, --demo, --ai-demo
├── README.md                        # Proje, kurulum ve test dokümantasyonu
├── RAPOR_ISKELETI.md                # Mimari tasarım raporu
├── domain/                          # Alan katmanı: iş kuralları ve kalıplar
│   ├── biletler.py                  # Bilet, bilet sınıfları, Factory Method
│   ├── ekstralar.py                 # Decorator: bagaj, öncelikli biniş, yemek
│   ├── durumlar.py                  # State: rezervasyon durumları
│   ├── olaylar.py                   # Observer: e-posta, SMS, log
│   ├── indirimler.py                # Strategy → lambda (dile gömülü)
│   ├── e_bilet.py                   # Visitor → match-case (dile gömülü)
│   ├── rezervasyon.py               # Context + ConcreteSubject
│   └── rota.py, sefer.py            # Değer nesneleri
├── services/rezervasyon_servisi.py  # İş akışı yönetimi
├── repository/depolar.py            # Bellek içi depolar
├── presentation/cli.py              # Konsol kullanıcı arayüzü
├── ai/                              # Yapay zekâ asistanı katmanı
│   ├── arayuz.py                    # LLMIstemcisi (Adapter'ın Target arayüzü)
│   ├── adapterlar.py                # Adapter: GeminiAdapter, SahteLLM
│   ├── dekoratorlar.py              # Decorator: tekrar deneme, önbellek, log
│   ├── dogrulama.py                 # Chain of Responsibility doğrulayıcıları
│   ├── asistan.py                   # Asistan akışı (insan onayı)
│   ├── yapilandirma.py              # Model yapılandırması
│   └── demo.py                      # Yapay zekâ simülasyon demosu
└── tests/                           # 32 adet birim test
    ├── test_kaliplar.py
    └── test_ai.py

```

## Bilinen Sınırlar ve Yol Haritası

İlk geliştirme aşaması konsol uygulamasıdır; veriler bellekte tutulur (kalıcılık yoktur). Planlanan sonraki geliştirmeler:

* \[ \] Tasarımın Kotlin'e taşınması (saf Kotlin alan katmanı ve birim testleri)

* \[ \] Open-Meteo hava durumu servisi entegrasyonu (Adapter) ve rötar riski hesabı (Strategy)

* \[ \] Android arayüzü (Jetpack Compose): koltuk seçimi ve canlı uçuş simülasyonu (State, Observer)

* \[ \] Asistana araç kullanımı eklenmesi (hava sorgulama, alternatif sefer arama) — Command kalıbı
