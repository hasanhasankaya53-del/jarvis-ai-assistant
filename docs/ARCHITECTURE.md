# Mimari

## Bileşenler
- `server/` — Node + Express + TypeScript. Beyin/sağlayıcı yönlendirme (`routellm.ts`, `beyin.ts`), güvenlik (`security.ts`, `kimlik.ts`, `cloud.ts`), araçlar (`tools.ts`).
- `android/` — Kotlin + Jetpack Compose istemci (Aşama 1: aç/kapat, izin açıklaması, acil durdurma, güvenlik çekirdeği).

## Durum (dürüst özet)
Kaynak: `halilozat/jarvis` (main, `657b10a`) sunucusu + devir paketindeki güncel dosyalar. Kaynak sahibi kullanım/değiştirme/yayım iznini verdi (kullanıcı beyanı); atıf: `ATTRIBUTION.md`.

| Parça | Durum |
|---|---|
| `server/` (kaynaktan; `web/`, `scenes/`, `ses-ornekleri/` alınmadı) | `tsc --noEmit` temiz; 8 test paketi geçti (güvenlik 100, beyin 51, sohbet 3, kitaplık 23, haber 56, bekçi 54, toplantı 54, ultron 71). |
| Devir paketi: `security.ts`, `kimlik.ts`, `cloud.ts`, `guvenlik-test.ts`, `routellm.ts`, `beyin.ts`, `index.ts`, `tools.ts` | Kaynağın üstüne yazıldı. `routellm.ts`'te tek satırlık tip düzeltmesi (`KAYNAK as string`), davranış değişmedi. |
| Sunucu açılışı | Yerelde açıldı: `/healthz` 200, tokensız `/api/state` 401, tokenlı 200. Gerçek yapay zekâ cevabı **denenmedi** (anahtar yok). |
| Android çekirdek (`core/`) | Saf Kotlin; 20 birim testi yerelde geçti. |
| Android arayüz/servis (Aşama 1) | **Derlenmedi** — yalnızca GitHub Actions derleyecek. |

`npm test` (selftest) ağ gerektirir; bu ortamda haber siteleri ve API anahtarı olmadığı için tam çalıştırılamadı, CI'ya konmadı.

## Computer Use (Android, aşamalı)
Ekranı telefondaki servis yürütür; sunucu yalnızca planlar. Sunucuya `AccessibilityService` eklenemez.

1. Aç/kapat + izin açıklaması + acil durdurma ekranı (varsayılan KAPALI).
2. `JarvisAccessibilityService` iskeleti; Ayarlar'dan elle açılır; izin kalkarsa otomasyon biter.
3. Erişilebilir ekran öğelerini okuma (şifre alanları maskeli).
4. Onaylı dokunma / kaydırma / yazma.
5. Eylem sonrası doğrulama + isteğe bağlı sanal imleç (`SYSTEM_ALERT_WINDOW`, ayrı izin).
6. Sunucu `/api/chat` ile görev planlama (ACCESS_TOKEN başlığıyla).
7. Birim testleri ve gerçek cihaz test talimatı.

## Güvenlik kuralları
- Anahtarlar yalnızca sunucu ortamında; depoda/APK'da yok. `scripts/secret-scan.sh` her push'ta çalışır.
- Ödeme, şifre, mesaj gönderme, silme, yayımlama, hesap güvenliği: her seferinde açık onay.
- CAPTCHA/biyometri/güvenlik uyarısı atlatılmaz; kontrol kullanıcıya döner.
- Ekran görüntüsü varsayılan olarak kaydedilmez. Durdur düğmesi her an çalışır.

## Test edilebilirlik
Bu geliştirme ortamında Android SDK/Gradle indirilemiyor; Android derlemesi yalnızca GitHub Actions'ta yapılır. Gerçek cihaz davranışı (Android 13/MIUI) kullanıcı testi olmadan "çalışıyor" sayılmaz.
