#!/bin/bash
# Cift tiklaninca Terminal'de acilir, klasoru sorar ve programi o klasorde baslatir.
BURASI="$(cd "$(dirname "$0")" && pwd)"
JAR="$BURASI/dosya-duzenleyici.jar"

# Kurulu Java'yi bul, yoksa IntelliJ'nin icindekini kullan
JAVA=""
JAVA_KLASORU="$(/usr/libexec/java_home -v 11+ 2>/dev/null)"
for ADAY in "$JAVA_KLASORU/bin/java" \
    "$HOME"/Library/Java/JavaVirtualMachines/*/Contents/Home/bin/java \
    /opt/homebrew/opt/openjdk/bin/java \
    /Applications/IntelliJ*.app/Contents/jbr/Contents/Home/bin/java \
    "$HOME"/Applications/IntelliJ*.app/Contents/jbr/Contents/Home/bin/java; do
    if [ -x "$ADAY" ]; then JAVA="$ADAY"; break; fi
done
if [ -z "$JAVA" ]; then
    echo "Java bulunamadi."
    exit 1
fi

echo "Hangi klasor?"
echo "1) Indirilenler"
echo "2) Masaustu"
read -r -p "Seciminiz: " SECIM
case "$SECIM" in
    1) KLASOR="$HOME/Downloads" ;;
    2) KLASOR="$HOME/Desktop" ;;
    *) echo "Hatali giris."; exit 1 ;;
esac

cd "$KLASOR" || exit 1
if ! ls "$KLASOR" >/dev/null 2>&1; then
    echo "Klasore erisilemedi. Sistem Ayarlari > Gizlilik ve Guvenlik > Dosyalar ve Klasorler"
    echo "bolumunden Terminal'e izin ver."
    exit 1
fi
"$JAVA" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar "$JAR" --bu-klasor
