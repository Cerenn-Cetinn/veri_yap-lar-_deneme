# VY-006 | Öğrenci Proje ve Görev Takip Sistemi

Bir proje grubunun görevlerini **sorumlu, öncelik ve teslim tarihiyle** takip eden, görevleri **Yapılacak**, **Devam Ediyor** ve **Tamamlandı** durumları arasında yöneten Java uygulamasıdır.

Tüm veri yapıları hazır koleksiyon kütüphaneleri (`ArrayList`, `LinkedList`, `HashMap`, `PriorityQueue`, `Stack`, `Arrays`) kullanılmadan sıfırdan yazılmıştır. Eklenen tüm projeler, üyeler, görevler ve geri alma geçmişi `veriler.txt` dosyasına otomatik kaydedilir; uygulama kapatılıp yeniden açıldığında veriler kaybolmaz.

## Uygulanan Gereksinimler (VY-006)
- **Kaydetme:** Proje, ekip üyesi ve sorumlusu belirlenmiş görev kaydı oluşturma ve `veriler.txt` dosyasına kalıcı kaydetme.
- **Silme:** Görevi ve ona ait geçersiz işlem geçmişini silme; yalnızca görevi bulunmayan üyeyi kaldırma.
- **Güncelleme:** Görev açıklamasını, sorumlusunu, önceliğini, teslim tarihini ve durumunu değiştirme.
- **Sıralama:** Görevleri teslim tarihine veya önceliğe göre Min-Heap (`TaskPriorityQueue`) ile sıralama.
- **Sorgulama:** Proje, görev numarası (O(1) Hash Table), sorumlu, durum ve geciken görevlere göre arama.
- **İşleyiş ve Kapsam:** Son görev durumu değişikliği geri alınabilir (`UndoStack`). Geri alma, görev durumunu ve proje özetini birlikte düzeltir. Silinen bir görevin eski işlem kaydı uygulanmaz.

## Kullanılan Veri Yapıları
- `GorevLinkedList` — Çift Yönlü Bağlı Liste (Doubly Linked List)
- `GorevHashTablosu` — Separate Chaining Hash Table
- `TaskPriorityQueue` — Min-Heap Öncelik Kuyruğu
- `UndoStack` — Bağlı Liste Tabanlı LIFO Stack
- `VeriDeposu` — Hazır kütüphanesiz UTF-8 kalıcı dosya depolama (`veriler.txt`)

## Klasör Yapısı
```text
src/
├── Main.java
├── model/
│   ├── Gorev.java
│   ├── GorevDurumu.java
│   ├── Grup.java
│   ├── GrupSorumlusu.java
│   ├── GrupUyesi.java
│   ├── Proje.java
│   └── ProjeDurumu.java
├── datastructures/
│   ├── GorevHashTablosu.java
│   ├── GorevLinkedList.java
│   ├── TaskPriorityQueue.java
│   └── UndoStack.java
├── storage/
│   └── VeriDeposu.java
└── ui/
    └── GorevTakipArayuzu.java
```

## Derleme ve Çalıştırma
```bash
javac -encoding UTF-8 -d out src/model/*.java src/datastructures/*.java src/storage/*.java src/ui/*.java src/Main.java
java -cp out Main
```
