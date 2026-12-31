# Kurulum ve Çalıştırma (Kotlin sürümü)

## Gereksinimler

| Gereksinim | Ayrıntı |
|------------|---------|
| JDK | **11 veya üstü** (Android Studio'nun kendi JDK'sı yeterlidir) |
| IDE (isteğe bağlı) | Android Studio veya IntelliJ IDEA |
| İnternet | Yalnızca ilk Gradle senkronizasyonunda (Gradle ve Kotlin eklentisi indirilir) |
| Git | Depoyu klonlamak için (ZIP indirmek de yeterlidir) |

Alan katmanı **harici kütüphane kullanmaz**; test için yalnızca `kotlin-test` (JUnit 5) gerekir ve Gradle bunu kendisi indirir.

## 1. Depoyu alma

```bash
git clone https://github.com/N-sima77/Ucak_Bilet_Rezervasyon.git
cd Ucak_Bilet_Rezervasyon/kotlin
```

Git kullanmıyorsanız GitHub'da **Code → Download ZIP** ile indirip `kotlin` klasörünü açın.

## 2. Android Studio / IntelliJ ile çalıştırma

1. `File → Open` ile **`kotlin` klasörünü** seçin (içinde `build.gradle.kts` bulunan klasör).
2. Sağ altta Gradle senkronizasyonunun bitmesini bekleyin (ilk seferde birkaç dakika sürebilir).
3. `src/main/kotlin/ucak/Main.kt` dosyasını açın, `main` işlevinin yanındaki yeşil ▶ düğmesine basın.
4. Argüman vermek için `Run → Edit Configurations → MainKt → Program arguments` alanına `--demo` veya `--ai-demo` yazın. Boş bırakırsanız etkileşimli menü açılır.

## 3. Komut satırından (Gradle)

```bash
./gradlew run --args="--demo"         # rezervasyon, State ve Observer demosu
./gradlew run --args="--ai-demo"      # yapay zekâ asistanı simülasyonu
./gradlew run                         # etkileşimli konsol menüsü
./gradlew test                        # testler
```

Windows'ta `gradlew.bat` kullanın. macOS/Linux'ta "Permission denied" alırsanız `chmod +x gradlew` çalıştırın.

## 4. Gradle'sız (yalnızca `kotlinc` ile)

```bash
./derle.sh --demo
```

## 5. Çalıştırma modları

| Argüman | Ne yapar? |
|---------|-----------|
| *(yok)* | Etkileşimli konsol menüsü (0-12) |
| `--demo` | Bilet, ekstra, indirim, ödeme, check-in, iptal, State hatası, geri alma, **grup rezervasyonu** ve **Facade ile asistanlı rezervasyon**; Observer bildirimleri |
| `--ai-demo` | Yapay zekâ asistanı simülasyonu: normal akış, tekrar deneme, önbellek, güvenilmez çıktıların reddi, insan onayı |

## 6. Menüyü kullanma

Rezervasyon için menüden `2` seçin ve soruları yanıtlayın:

| Soru | Örnek cevap |
|------|-------------|
| Yolcu adı | `Ayşe` |
| Sefer no | `TK101` (geçerli seferler: `TK101`, `TK102`, `TK202`; `1` ile listelenir) |
| Sınıf | `ekonomi`, `business` veya `promosyon` |
| Ekstralar | `bagaj,oncelik` (boş bırakılabilir) |
| İndirim | `ogrenci`, `sadakat`, `kampanya` veya boş |

Sonra `3` ödeme, `4` check-in, `5` iptal, `6` e-bilet, `7` rezervasyon listesi için **PNR** (örn. `PNR0001`) ister. **`9` son işlemi geri alır** (ödeme, check-in veya iptal). **`10` grup oluşturur** (PNR'leri virgülle ayırın), **`11` grup işlemi yapar** (`ode`, `checkin`, `iptal`; bir rezervasyon işlemi yapamazsa tüm grup işlemi geri alınır), **`12` grupları listeler**.
`8` ile yapay zekâ asistanı: `Ankara'ya öğrenci indirimiyle bagajlı ekonomi bilet istiyorum` gibi serbest metin yazılır, asistanın anladığı özet gösterilir ve `e` ile onaylanır. Girdiler büyük/küçük harf ve Türkçe karakter farkına dayanıklıdır (`Öğrenci` = `ogrenci`).

## 7. Yapay zekâ asistanı: demo modu ve gerçek model

Varsayılan olarak asistan **demo modunda** çalışır: gerçek bir yapay zekâ servisine bağlanmaz, basit kurallarla serbest metni anlar. İnternet ve anahtar gerekmez; testler ve `--ai-demo` bu modu kullanır.

Gerçek model (Google Gemini) için `GEMINI_API_KEY` ortam değişkenini tanımlayın:

| Ortam | Komut |
|-------|-------|
| Windows PowerShell | `$env:GEMINI_API_KEY="anahtarınız"` |
| Windows cmd | `set GEMINI_API_KEY=anahtarınız` |
| macOS / Linux | `export GEMINI_API_KEY="anahtarınız"` |
| Android Studio | `Run → Edit Configurations → Environment variables` alanına `GEMINI_API_KEY=anahtarınız` |

İsteğe bağlı: `GEMINI_MODEL` ile model adı değiştirilir. Açılışta asistanın hangi modda olduğu ekrana yazılır.

> **Güvenlik:** API anahtarını asla koda, README'ye veya depoya yazmayın. `.gitignore` içinde `.env` ve `*.key` dosyaları hariç tutulmuştur.

## 8. Sık karşılaşılan sorunlar

| Belirti | Çözüm |
|---------|-------|
| `Unsupported class file major version` veya JDK uyumsuzluğu | `Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK` alanında Android Studio'nun JDK'sını (17 veya üstü) seçin |
| Eklenti veya bağımlılık indirilemiyor | İnternet/proxy ayarını kontrol edin; ilk senkronizasyon internet ister |
| `Permission denied: ./gradlew` | `chmod +x gradlew` |
| Türkçe karakterler `?` görünüyor | Windows terminalinde `chcp 65001`; Android Studio'nun Run penceresinde sorun yoktur |
| Menüde `ai-demo` yazınca "Geçersiz seçim" | `--demo`/`--ai-demo` menüye değil programa **argüman** olarak verilir; menüde yalnızca 0-12 geçerlidir |
| `Sefer bulunamadı` | Geçerli seferler `TK101`, `TK102`, `TK202` |
| `./gradlew run` menüsünde klavye çalışmıyor | `./gradlew run --console=plain` deneyin veya `Main.kt`'yi doğrudan çalıştırın |

## 9. Projeyi GitHub deposuna ekleme

`kotlin` klasörü, mevcut depoda Python projesinin yanına eklenir:

```bash
git clone https://github.com/N-sima77/Ucak_Bilet_Rezervasyon.git
cd Ucak_Bilet_Rezervasyon
# paketten çıkan "kotlin" ve ".github" klasörlerini bu klasörün içine kopyalayın
git add kotlin .github
git commit -m "Kotlin sürümü: alan katmanı, yapay zekâ asistanı, testler ve dokümanlar"
git push
```

Commit'leri **gerçek ilerlemeye göre** atın (örneğin hava durumu adaptörü, yeni bir kalıp, Android ekranı ayrı çalışmalar olarak ayrı commit'lerdir). Depoda **Actions** sekmesinden otomatik testin sonucunu görebilirsiniz.
