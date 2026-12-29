<img src="src/main/resources/assets/baseless/icon.png" width="96" alt="">

# Baseless

[English](README.md)

Minecraft taşı, toprağı, çimi, kumu ve daha birçok bloğu rastgele döndürür, çiçekleri ve bambuyu da bloğun içinde biraz kaydırır. Bu rastgelelik yalnızca koordinattan hesaplanır. Yani base'inin bir görüntüsünü ya da videosunu gören biri, dünyada aynı görünen tek yeri aratıp bulabilir.

Baseless, oyun koordinatı kullanmadan önce onu gizli bir anahtarla karıştırır. Dünya vanilladaki kadar çeşitli görünür ama nerede olduğunu söylemez. Anahtar oyun her açıldığında yeniden üretilir ve hiçbir yere kaydedilmez.

![Aynı çim parçası vanillada ve Baseless ile, üstten, her bloğun yönü okla gösterilmiş](docs/blocks-tr.png)

*Aynı 12 × 8 çim bloğunun üstten görünüşü. Oyunun kendi dokusuyla ve modun gerçekten verdiği yönlerle çizildi.*

## Neden önemli

Her blok dört yönde durabilir, yani gördüğün her blok olası yerlerin sadece dörtte birini bırakır. Bütün dünyada tek bir yerin kalması için yaklaşık 28 blok yeter, tek bir çayır görüntüsünde ise yüzlercesi var.

![Görüntüden okunan blok sayısına göre dünyada o görüntüye uyan yer sayısı](docs/places-tr.png)

*Yüksekliğin bilindiği, 60 milyon × 60 milyon blokluk bir dünya için hesaplandı.*

## Rakamlarla

| | Vanilla | Baseless |
|---|---|---|
| 200 deneme avında bulunan base | **200** | **0** |
| Gerçek yerle uyuşan blok | %100 | %25, tahminle aynı |
| Gerçek ekran görüntüsüyle av | bulundu, 54 bloğun 54'ü uydu | bulunamadı, 53 bloğun 16'sı uydu |

- **Kapsam**: oyunun rastgele döndürdüğü ya da çeşitlendirdiği 38 bloğun ve kaydırdığı 39 bloğun hepsi
- **Yük**: çizilen blok başına yaklaşık 40 nanosaniye, dolu bir 16 × 16 × 16 bölüm için 0,2 ms'den az
- **Çarpışma**: her bloğun her halinde vanillayla aynı, bir testle doğrulanıyor

Deneme avları 30 blokluk bir görüntüyü 2.000 × 2.000 blokluk alanda arar. Ekran görüntüsünde yönler çimin piksellerinden okundu.

## Neleri gizler

- **Dönen bloklar**: hepsi. Bambu, nakarat bitkisi, ateş, nilüfer yaprağı, pirozom ve kaplumbağa yumurtası da dahil, düşen ve pistonla itilen bloklar da
- **Kayan bitkiler**: çiçekler, otlar, bambu, sivri damla taş ve bloğun ortasında durmayan diğer bütün bitkiler
- **Bulutlar**: desenleri tekrar eder ve desenin neresinde olduğunu gösterir
- **Bataklık çimi**: açık ve koyu lekeleri
- **Yağmur ve kar**: her sütunun ne hızla düştüğü ve deseninin nereden başladığı
- **Bayraklar**: dalgalanmanın hangi anında oldukları

Kaynak paketi olarak değil oyunun içinde çalışır, bu yüzden başka bir paket ya da sunucu bunu bozamaz. Sodium desteklenir.

## Neleri gizlemez

- Katman kayası. Deseni dünyanın seed'inden gelir, seed biliniyorsa aranabilir.
- Dünya sınırı. Boyutu biliniyorsa duvara olan uzaklık bir koordinatını ele verir.
- F3 ekranı, haritalar ve arazinin kendi şekli.

Bambu ve sivri damla taş bloğun ortasında çizilir ama onlara sunucudaki gerçek yerlerinde çarparsın, fark her yönde en fazla çeyrek bloktur. Başka türlü olsa sunucu seni geri çekerdi.

## Ayarlar

[Mod Menu](https://modrinth.com/mod/modmenu) içinden Baseless'i aç:

| | |
|---|---|
| **Vanilla gibi** | Vanilladaki kadar karışık, ama hiçbir şey ele vermez. Varsayılan. |
| **Hepsi aynı yönde** | Hiçbir blok dönmez, bitkiler ortada durur. |
| **Kapalı** | Düz vanilla. |

Mod Menu yoksa `config/baseless.json` içindeki `look` değerini `natural`, `same` ya da `off` yap.

## Kurulum

Fabric ve [Fabric API](https://modrinth.com/mod/fabric-api) ister, Minecraft 26.3 ve 26.4 içindir. Yalnızca sende olması yeter, sunucuya gerekmez.

## Derleme

```
gradlew build            Minecraft 26.3
gradlew build -Pmc=26.4.1
```

Jar `build/<sürüm>/libs` klasöründe olur. Java 25 ister.

## Lisans

[MIT](LICENSE)
