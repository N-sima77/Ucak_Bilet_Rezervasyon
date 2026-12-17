# Dönem Projesi Raporu: Uçak Bileti Rezervasyon Sistemi (Python 3.10+)

## 1. Kalıp özeti

| # | Kalıp | Tür | Dosya | Çözdüğü problem | Kalıp olmasaydı |
|---|-------|-----|-------|-----------------|-----------------|
| 1 | Factory Method | Yaratımsal | domain/biletler.py | Bilet sınıfına göre ürün + satış kuralı (promosyon yalnızca yurt içi) | Servis içinde sınıfa göre if/elif zincirleri, yeni bilet türünde servis değişir |
| 2 | Decorator | Yapısal | domain/ekstralar.py | Bagaj/yemek/öncelikli biniş kombinasyonları | Bilet x ekstra kombinasyonu kadar sınıf (3 x 2^3 = 24) veya Bilet'te boolean bayraklar |
| 3 | State | Davranışsal | domain/durumlar.py | Rezervasyon durumuna göre geçerli/geçersiz işlemler | Her metotta `if durum == ...` blokları |
| 4 | Observer | Davranışsal | domain/olaylar.py | Durum değişince e-posta/SMS/log tetiklemek | Rezervasyon sınıfı tüm bildirim kodlarını bilmek zorunda kalır |
| 5 | Strategy (dile gömülü: lambda) | - | domain/indirimler.py | İndirim hesaplama kuralları | IndirimStrategy + her indirim için sınıf |
| 6 | Visitor (dile gömülü: match-case) | - | domain/e_bilet.py | Bilet türüne göre e-bilet metni | accept()/visit_*() metotları |

Katılımcı rolleri: her dosyanın başındaki docstring'de ve sınıfların yanındaki yorumlarda belirtilmiştir.

## 2. Mimari kalıp: Katmanlı mimari
presentation -> services -> domain ; services -> repository -> domain
(Üst katman alt katmanı çağırır, domain hiçbir katmana bağımlı değildir.)

## 3. Not
`logging` gibi kütüphane kalıpları sayıya dahil değildir; sayılan 4 kalıp (Factory Method, Decorator, State, Observer) projede elle yazılmıştır.

## 4. Starbuzz ile eşleştirme
Beverage -> Bilet | CondimentDecorator -> EkstraDekorator | Size -> Rota | get_size() delegasyonu -> rota() delegasyonu

## 5. Decorator'ın dezavantajları (projede görülenler)
- Nesne kimliği kaybolur: `isinstance(EkBagaj(EkonomiBilet(...)), EkonomiBilet)` False. Bu yüzden `temel_bilet()` eklendi.
- Zincirde 2-3 nesne olunca hata ayıklama zorlaşır.

## 6. UML sınıf diyagramı
(Her kalıp için ayrı diyagram çiz: draw.io veya PlantUML)

## 7. Testler
`python -m unittest discover -s tests -t .` -> 16 test
