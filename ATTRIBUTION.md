# Atıf ve kaynak

Bu projenin sunucu tarafı, **halilozat** tarafından geliştirilen **Jarvis** projesine dayanır:

- Kaynak: https://github.com/halilozat/jarvis (taban alınan sürüm: `main`, commit `657b10a`)
- Sahip: halilozat (GitHub)

Kaynak projenin sahibi, kodunun kullanılmasına, değiştirilmesine ve bu depoda yayımlanmasına **izin verdiğini** bu depoyu hazırlayan kullanıcıya bildirmiştir (kullanıcı beyanı; yazılı izin belgesi bu depoda yoktur). Kaynak depoda ayrı bir `LICENSE` dosyası bulunmadığından bu depoya da bir lisans eklenmemiştir; kaynak kodun hakları sahibine aittir.

## Bu depoda yapılan değişiklikler
- `web/`, `scenes/`, `ses-ornekleri/` alınmadı; yalnızca `server/` alındı (`server/src/data/world.ts` ultron modülü için `web/src/data/world.ts`'ten kopyalandı).
- Devir paketindeki güvenlik dosyaları eklendi/güncellendi: `security.ts`, `kimlik.ts`, `cloud.ts`, `guvenlik-test.ts`, `routellm.ts`, `beyin.ts`, `index.ts`, `tools.ts`.
- `routellm.ts` içinde tek satırlık tip düzeltmesi (`KAYNAK as string`).
- Yeni: `android/` (Kotlin + Jetpack Compose istemci, Computer Use), `scripts/`, `.github/workflows/`, `docs/`.

Kaynak depoya hiçbir değişiklik gönderilmemiştir.
