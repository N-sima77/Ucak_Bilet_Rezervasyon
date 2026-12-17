# GitHub'a yükleme rehberi (bu dosya depoya konmaz)

Paketin içeriği:

| Klasör / dosya | Depodaki yeri |
|----------------|---------------|
| `kotlin/` | Depo kökünde `kotlin/` klasörü (Python dosyalarının yanında) |
| `.github/workflows/kotlin-test.yml` | Depo kökündeki `.github/workflows/` içine (Python için CI eklersen aynı klasöre) |
| `README-kotlin-eki.md` | Depo kökündeki **README.md** dosyasının sonuna yapıştır, bu dosyayı depoya koyma |

## Adımlar

```bash
git clone https://github.com/N-sima77/Ucak_Bilet_Rezervasyon.git
cd Ucak_Bilet_Rezervasyon
# paketteki "kotlin" ve ".github" klasörlerini buraya kopyala
git add kotlin .github
git commit -m "Kotlin sürümü: alan katmanı, yapay zekâ asistanı, testler ve dokümanlar"
git push
```

README.md'ye `README-kotlin-eki.md` içeriğini ekleyip ayrı bir commit atabilirsin.

## Yükledikten sonra kontrol et

1. `kotlin/docs/TASARIM_KALIPLARI.md` sayfasında diyagramlar çiziliyor mu? (GitHub Mermaid'i kendisi çizer.)
2. **Actions** sekmesinde "Kotlin testleri" çalıştı mı ve yeşil mi? Kırmızıysa log'u bana getir; Gradle'ı geliştirme ortamımda çalıştıramadığım için ilk gerçek Gradle çalıştırması orada olacak.
3. Kök README'de klon komutu ve klasör adı doğru mu?

## Commit'ler hakkında

Değerlendirmede commit **günleri** sayılıyor. Bunu dürüst yoldan kazanmak için işi gerçek ilerlemeye göre ayrı günlere yay:
bugün Kotlin sürümü ve dokümanlar; hava durumu adaptörü, hocanın isteyeceği yeni kalıp ve Android ekranları ayrı günlerde, ayrı commit'ler olarak.
Bitmiş işi sırf gün sayısı için parçalamak ya da tarihi değiştirmek doğru değildir.
