# jarvis-ai-assistant

Türkçe Jarvis asistanı: Node/TypeScript sunucu + Kotlin Android istemcisi. İsteğe bağlı, varsayılan kapalı **Android Computer Use** (AccessibilityService) aşamalı eklenecek.

**Durum: Aşama 1** — sunucu (kaynak Jarvis + güvenlik katmanı) ve Android iskeleti (aç/kapat, izin açıklaması, acil durdurma; henüz ekran okumaz/eylem yapmaz). Ayrıntı: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Kaynak ve atıf
Sunucu tarafı [halilozat/jarvis](https://github.com/halilozat/jarvis) projesine dayanır (sahibinin izniyle, kullanıcı beyanı). Ayrıntı: [`ATTRIBUTION.md`](ATTRIBUTION.md).

## Sunucu
```bash
cd server && npm ci && cp .env.example .env   # .env'e kendi anahtarını yaz; depoya KOYMA
npx tsc --noEmit -p . && npm run test:guvenlik
npm start
```
Bulutta `ACCESS_TOKEN` zorunludur (bkz. `server/GUVENLIK.md`).

## Android (APK'yı GitHub Actions derler)
1. Depoya push et → **Actions → android** → çalışma bitince **Artifacts → jarvis-android** → `app-debug.apk` indir.
2. Telefonda kur. Ayarlar > Erişilebilirlik'ten Jarvis'i aç (Android 13/MIUI'de önce "Kısıtlı ayara izin ver").
3. Uygulamada kapsamı onayla; **ACİL DURDUR** her an kesin durdurur.

## Gizli bilgiler
API anahtarı ve `ACCESS_TOKEN` **asla** depoya girmez. Yalnızca sunucunun ortam değişkenlerine yazılır (`server/.env.example` şablondur).

## CI
`server.yml`: gizli değer taraması, tip denetimi, sunucu testleri. `android.yml`: gizli değer taraması, birim testleri, debug APK.
