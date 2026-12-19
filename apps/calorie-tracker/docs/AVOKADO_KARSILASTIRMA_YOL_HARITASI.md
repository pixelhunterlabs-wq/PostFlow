# Avokado kıyaslaması ve Kalori Takip geliştirme planı

Tarih: 2026-12-19

## İncelenen ürünler

1. Avokado App (App Store id1636776322): diyetisyenle plan takibi,
   öğün günlüğü, grafikler, diyetisyenle paylaşım ve topluluk.
   Kaynak: https://apps.apple.com/tr/app/avokado-app/id1636776322
2. Avokado - AI Calorie Tracker (App Store id6739010720): fotoğrafla
   yemek analizi, oruç sayacı, buzdolabı fotoğrafıyla tarif önerileri,
   BMI, ana ekran widget'ları, AI haftalık rapor ve abonelik.
   Kaynak: https://apps.apple.com/tr/app/avokado-ai-calorie-tracker/id6739010720

Rakiplerin uygulama kodları, tarifleri, marka varlıkları veya özel
besin veritabanları kopyalanmamalı. Besin değerleri açık kaynak
verilerle ayrıca doğrulanmalıdır.

## 19 Aralık 2026'da uygulananlar

- Ana sayfa: daha kompakt kalori kartı, üç makro ilerleme göstergesi,
  dört temel öğün için doğrudan yemek ekleme düğmeleri.
- Öğün kaydı: kuşluk, ikindi ve gece öğünü türleri de destekleniyor.
- Türkçe besin kataloğu: yaklaşık 179 kayda 258 tahmini kayıt eklendi,
  toplam 437. Mevcut eski kayıtlar silinmedi.
- Yeni gruplar: ekmek ve tahıllar, bakliyatlar, soslar/yağlar;
  çorba, kahvaltılık, et-tavuk, balık, sebze, ev yemeği, meyve,
  tatlı, kuruyemiş, içecek, salata ve atıştırmalıklar genişletildi.
- Türkçe karakterli/fuzzy arama ve kaşık-bardak gram dönüşümü korundu.
- Yeni besinlerin tamamı isEstimate=true olarak işaretlendi.

## Kalan işler: henüz uygulanmış sayılmamalı

1. Besinlerin doğrulanmış 100 g değerlerini açık lisanslı USDA
   FoodData Central / Open Food Facts kaynaklarıyla eşleştirmek.
2. Marka, restoran ve paketli ürünlerde dinamik arama / barkod
   kapsamını ve veri kaynağı gösterimini iyileştirmek.
3. Tarif/buzdolabı görseli analizi için AI yetki ve kullanım kotası
   sınırlarını doğrulamak.
4. İsteğe bağlı oruç sayacı, BMI açıklamaları, ana ekran widget'ı,
   haftalık rapor ve diyetisyenle paylaşım için ayrı veri/gizlilik
   tasarımları yapmak.
5. Sağlık verilerini güvenli işlemek, gerekli izin/aydınlatmayı
   almak; tıbbi tavsiye iddiasından kaçınmak.
6. Google OAuth mobil regresyon testi, Supabase ve Play Billing
   gerçek cihaz doğrulaması.
7. Her kod değişikliğinde test + debug APK derlemesi.

## Güvenilirlik

Yerel katalog kayıtları ilaç, hastalık veya klinik beslenme için
kesin değer kaynağı değildir. Ev yemeği yağ ve reçeteye bağlı
değişir. Kullanıcı gramı ve besin değerlerini elle düzeltebilmelidir.
