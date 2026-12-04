# VY-006 | Öğrenci Proje ve Görev Takip Sistemi

Bir proje grubunun görevlerini **sorumlu, öncelik ve teslim tarihiyle** takip eden, hazır veri yapısı kütüphaneleri (`ArrayList`, `LinkedList`, `HashMap`, `PriorityQueue`, `Stack`) kullanılmadan sıfırdan yazılmış 4 temel veri yapısını birleştiren Java uygulamasıdır.

## Ekip Üyeleri ve Veri Yapıları
- **Ceren Çetin:** `GorevHashTablosu` — Separate Chaining Hash Table (O(1) görev no ve üye no sorgulama)
- **Ebrar Gökçe Bahşi:** `TaskPriorityQueue` — Min-Heap Öncelik Kuyruğu (öncelik ve teslim tarihine göre sıralama)
- **Gül Çevik:** `UndoStack` — LIFO Bağlı Liste Yığını (ekleme, silme ve durum güncelleme için geri alma)
- **İbrahim Halil Yıldırım:** `GorevLinkedList` — Çift Yönlü Bağlı Liste / Doubly Linked List (dinamik CRUD işlemleri)

## Klasör Yapısı
```text
src/
├── Main.java
├── model/
│   ├── GorevDurumu.java
│   ├── ProjeDurumu.java
│   ├── GrupUyesi.java
│   ├── GrupSorumlusu.java
│   ├── Gorev.java
│   ├── Proje.java
│   └── Grup.java
├── datastructures/
│   ├── GorevLinkedList.java
│   ├── GorevHashTablosu.java
│   ├── TaskPriorityQueue.java
│   └── UndoStack.java
└── ui/
    └── GorevTakipArayuzu.java
```

## Derleme ve Çalıştırma
```bash
javac -encoding UTF-8 -d out src/model/*.java src/datastructures/*.java src/ui/*.java src/Main.java
java -cp out Main
```
