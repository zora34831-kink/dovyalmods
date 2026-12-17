# DOVYALMODS

Katalog aplikasi dan game Android dengan tampilan hijau-putih. Website berdiri sendiri; APK Android adalah aplikasi katalog dengan tampilan dan data yang sama.

## Bagian utama
- `index.html`, `styles.css`, `app.js` — website katalog.
- `catalog.js` — data aplikasi yang dipakai bersama oleh website dan APK.
- `manifest.webmanifest`, `sw.js`, `icons/` — dukungan instalasi website sebagai PWA.
- `app/src/main/assets/` — salinan tampilan dan katalog untuk APK Android.
- `.github/workflows/android.yml` — build APK debug.
- `.github/workflows/pages.yml` — workflow opsional untuk menerbitkan website lewat GitHub Pages.

## Menambahkan aplikasi ke katalog
Edit `catalog.js` dan isi array `window.DOVYALMODS_CATALOG`. Setiap item memakai format:

```js
{
  id: "nama-aplikasi",
  name: "Nama Aplikasi",
  category: "Alat",
  version: "1.0.0",
  size: "25 MB",
  developer: "Nama pengembang",
  description: "Deskripsi aplikasi.",
  iconUrl: "https://alamat-gambar/icon.png",
  screenshots: ["https://alamat-gambar/tangkapan-layar.png"],
  downloadUrl: "https://alamat-file/aplikasi.apk"
}
```

Kategori yang tersedia di halaman: `Alat`, `Fotografi`, `Produktivitas`, `Hiburan`, dan `Game`. Tautan unduhan harus menuju file APK yang memang boleh didistribusikan. Untuk menjaga tampilan APK sama dengan website, salin perubahan `catalog.js` ke `app/src/main/assets/catalog.js` setiap kali katalog diperbarui.

## Build APK
Buka tab **Actions** lalu jalankan workflow **Build DOVYALMODS APK**. Hasil build debug tersedia sebagai artifact `DOVYALMODS-debug`.

## Hosting website
Website perlu diterbitkan di hosting HTTPS agar bisa diakses publik dan mendukung PWA/service worker. Jika memakai GitHub Pages, aktifkan **Settings → Pages → Build and deployment → Source: GitHub Actions**. Jika memakai hosting lain, arahkan folder root repository ke hosting tersebut.

## Status saat ini
Kerangka katalog, detail aplikasi, pencarian, filter kategori, tautan download, dan tampilan APK sudah disiapkan. Katalog masih kosong; belum ada file APK pihak ketiga yang dimasukkan. APK debug harus diuji di perangkat sebelum dinyatakan siap rilis.
