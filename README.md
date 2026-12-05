# Öğrenci Proje ve Görev Takip Sistemi

Veri Yapıları dersi kapsamında geliştirilen görev takip uygulaması.

## Veri Yapıları
- `GorevLinkedList`: Çift yönlü bağlı liste (görev ekleme, silme, listeleme)
- `GorevHashTablosu`: Hash tablosu (görev no, proje, ekip üyesi, sorumlu, durum ve geciken görev sorgulama)
- `TaskPriorityQueue`: Min-Heap öncelik kuyruğu (öncelik ve teslim tarihine göre sıralama)
- `UndoStack`: Yığın (son görev durumu değişikliğini geri alma)

## Çalıştırma
```bash
javac -encoding UTF-8 -d out src/model/*.java src/datastructures/*.java src/storage/*.java src/ui/*.java src/Main.java
java -cp out Main
```
