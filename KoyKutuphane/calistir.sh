#!/bin/bash
echo "============================================"
echo "  Koy Okulu Kutuphane - Derleme Scripti"
echo "============================================"

# SQLite JAR kontrolü
if [ ! -f "lib/sqlite-jdbc.jar" ]; then
    echo "HATA: lib/sqlite-jdbc.jar bulunamadı!"
    echo "sqlite-jdbc-x.x.x.jar dosyasını lib/ klasörüne koyun"
    echo "ve adını sqlite-jdbc.jar olarak değiştirin."
    exit 1
fi

mkdir -p out

echo "[1/3] Kaynak dosyalar derleniyor..."
find src/main/java -name "*.java" > kaynak_listesi.txt

javac -encoding UTF-8 \
      -cp "lib/sqlite-jdbc.jar" \
      -d out \
      @kaynak_listesi.txt

rm kaynak_listesi.txt

if [ $? -ne 0 ]; then
    echo "DERLEME HATASI!"
    exit 1
fi

echo "[2/3] Derleme başarılı."
echo "[3/3] Uygulama başlatılıyor..."

java -cp "out:lib/sqlite-jdbc.jar" \
     -Dfile.encoding=UTF-8 \
     com.koykutuphane.Main
