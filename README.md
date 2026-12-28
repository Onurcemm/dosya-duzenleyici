# Dosya Düzenleyici

Dağınık bir klasördeki dosyaları türüne göre klasörlere ayıran, Java ile yazılmış küçük bir masaüstü uygulaması. Mac ve Windows'ta çalışır.

| Önce | Sonra |
|---|---|
| ![Düzenlemeden önce](gorseller/once.png) | ![Düzenledikten sonra](gorseller/sonra.png) |

## Neler yapar?

- Taşımadan önce onay ister.
- **Geri al** ile taşınan dosyaları eski yerine döndürür.
- Hedefte aynı isimli dosya varsa üstüne yazmaz, `foto (1).jpg` gibi boş bir ad bulur.
- Klasörü seçebilir ya da pencereye sürükleyip bırakabilirsin.

| Klasör | Dosya türleri |
|---|---|
| Resimler | jpg, jpeg, png, gif, heic, webp, svg, bmp, tiff |
| Belgeler | pdf, doc, docx, txt, xls, xlsx, ppt, pptx, csv, rtf, md |
| Arsivler | zip, rar, 7z, tar, gz |
| Muzikler | mp3, wav, m4a, flac |
| Videolar | mp4, mov, mkv, avi |
| Kurulumlar | dmg, pkg, exe, msi, app |
| Kodlar | java, py, js, html, css, json, xml |
| Diger | tanınmayan ve uzantısız dosyalar |

## Nelere dokunmaz?

- Klasörlere ve içlerindekilere (Mac'teki `.app` paketleri hariç)
- Kısayollara (`lnk`, `url`)
- Yarım inen ve geçici dosyalara (`crdownload`, `part`, `tmp`)
- Gizli dosyalara
- Mac'te Uygulamalar klasöründeki uygulamalara

## İndir ve aç

**Java kurmana gerek yok**, uygulama ihtiyacı olan her şeyi içinde taşıyor. [Son sürüm sayfasından](https://github.com/Onurcemm/dosya-duzenleyici/releases/latest) bilgisayarına uygun dosyayı indir:

| Bilgisayar | Dosya |
|---|---|
| Windows | `dosya-duzenleyici-windows.zip` |
| Mac (Apple çipli, M1 ve sonrası) | `dosya-duzenleyici-mac-apple.zip` |
| Mac (Intel) | `dosya-duzenleyici-mac-intel.zip` |

- **Windows:** Zip'e sağ tıklayıp "Tümünü ayıkla" de, açılan klasördeki `Dosya Duzenleyici.exe`'ye çift tıkla. `.exe`'yi klasörden ayırma, yanındaki dosyalara ihtiyacı var.
- **Mac:** Zip'i aç, `Dosya Duzenleyicisi.app`'e çift tıkla.

Uygulama ücretli bir geliştirici sertifikasıyla imzalanmadığı için ilk açılışta uyarı çıkabilir. Windows'ta "Ek bilgi" ve "Yine de çalıştır" seçeneklerini kullan. Mac'te Sistem Ayarları > Gizlilik ve Güvenlik bölümünün altından "Yine de Aç" de.

İlk denemeyi önemli dosyalarının olmadığı bir klasörde yapmanı öneririm.

## Koddan çalıştırma

Bu bölüm yalnızca kodu incelemek veya değiştirmek isteyenler için. JDK 11 veya üstü gerekir:

```
cd dosya-duzenleyici/src
javac -encoding UTF-8 -d ../../out *.java
java -cp ../../out RenkliArayuz
```

Terminal menüsünü kullanmak için son satırda `RenkliArayuz` yerine `Main` yaz.

## Kodun yapısı

| Dosya | Görevi |
|---|---|
| [`Main.java`](dosya-duzenleyici/src/Main.java) | Türü belirleme, taşıma, geri alma ve terminal menüsü |
| [`RenkliArayuz.java`](dosya-duzenleyici/src/RenkliArayuz.java) | Renkli ve animasyonlu pencere |
| [`Arayuz.java`](dosya-duzenleyici/src/Arayuz.java) | İlk, sade pencere |

Dış kütüphane kullanılmadı, pencere Swing ile yazıldı.

## Hakkında

Bu projeyi Java öğrenirken yaptım. Renkli pencerenin tasarımında, Mac ve Windows için açılabilir uygulama hazırlamada ve kodun gözden geçirilmesinde Claude'dan yardım aldım.
