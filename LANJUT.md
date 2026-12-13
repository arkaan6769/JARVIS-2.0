# JARVIS: catatan lanjutan

## Status (kode BELUM pernah dikompilasi; bukti build = log GitHub Actions)
| Phase | Isi | Status |
|---|---|---|
| 1 | Fondasi + workflow APK | Ditulis, perlu build |
| 2 | UI + settings | Sebagian: layar utama. Belum: settings, permissions, animasi |
| 3 | Perintah teks offline | Dasar: jam, tanggal, baterai, timer, volume, buka aplikasi |
| 4 | Suara | Dasar: tombol Bicara (pengenal bawaan HP, bisa memakai internet) + TTS |
| 5 | Wake word "Hey JARVIS" | Belum |
| 6 | Foreground service, layar mati | Belum |
| 7 | Kontrol aplikasi | Sebagian |
| 8 | Telepon, kontak, WhatsApp | Belum |
| 9 | Accessibility/scroll | Belum |
| 10 | Uji, privasi, APK final | Belum |

## Cara build (cukup browser)
1. Buat repo GitHub public.
2. Code > Codespaces > buat codespace, lalu seret jarvis.zip ke daftar file.
3. Di terminal: `unzip -o jarvis.zip && rm jarvis.zip && git add -A && git commit -m "phase 1" && git push`
4. Buka tab Actions. Jika hijau, unduh artifact `jarvis-debug-apk` (zip berisi APK).
5. Jika merah, salin bagian error dari log.

## Catatan
- Struktur masih satu modul `app` (paket `ai`, `executor`) agar build pertama sederhana.
- compile/target SDK 35; versi library belum tentu terbaru.
- APK debug dari tiap run memakai kunci berbeda: uninstall versi lama dulu. Kunci tetap akan ditambahkan nanti.

## Prompt untuk sesi berikutnya
> Lanjutkan proyek JARVIS (com.jarvis.assistant). Saya lampirkan LANJUT.md dan jarvis.zip.
> Hasil build terakhir: [hijau / tempel error]. Kerjakan Phase berikutnya yang belum selesai,
> berikan file lengkap dan ZIP terbaru, dan perbarui LANJUT.md.
