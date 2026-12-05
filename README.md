# Öğrenci Proje ve Görev Takip Sistemi

## Proje Genel Tanımı

Bir proje grubunun görevlerini sorumlu, öncelik ve teslim tarihiyle takip eden bir uygulamadır. Görevler yapılacak, devam ediyor ve tamamlandı durumları arasında yönetilir.

---

## Proje Ekip Üyeleri ve İş Bölümü

- **Ceren Çetin:** Görev ve Üye Sorgulama & Hash Table / Hash Map Yapısı
- **Ebrar Gökçe Bahşi:** Görev Öncelik/Tarih Sıralaması & Priority Queue Yapısı
- **Gül Çevik:** Geri Alma (Undo) Mekanizması & Stack Veri Yapısı
- **İbrahim Halil Yıldırım:** Görev Listesi CRUD İşlemleri & Doubly Linked List Yapısı

---

## Kullanılan Teknolojiler

1. Dil: Java
2. Arayüz: Java Swing
3. Sürüm Kontrolü: GitHub

---

## Veri Yapıları ve Tercih Nedenleri

- **Stack (Undo/Geri Alma):** Son durum değişikliklerini geriye doğru işletmek amacıyla LIFO yapısı için tercih edildi.
- **Priority Queue (Min-Heap):** Teslim tarihi yaklaşan veya yüksek öncelikli görevlerin anında çekilmesi için kullanıldı.
- **Doubly Linked List (Görev Listesi):** Görevlerin dinamik yönetimi ve hızlı silme/ekleme operasyonları için seçildi.
- **Hash Table (Arama/Sorgulama):** Görev numarası veya sorumlusuna göre O(1) maliyetle anlık erişim sağlamak için kullanıldı.

---

## Proje Temel Klasör Yapısı

```text
veri_yap-lar-_deneme/
├── src/
│   ├── model/           # Gorev, Proje, Grup, GrupUyesi, GrupSorumlusu, durum enumları
│   ├── datastructures/  # GorevLinkedList, GorevHashTablosu, TaskPriorityQueue, UndoStack
│   ├── storage/         # VeriDeposu (kalıcı dosya kaydı)
│   ├── ui/              # GorevTakipArayuzu (Java Swing arayüzü)
│   └── Main.java        # Çalıştırma dosyası
├── README.md
└── .gitignore
```

## Çalıştırma

```bash
javac -encoding UTF-8 -d out src/model/*.java src/datastructures/*.java src/storage/*.java src/ui/*.java src/Main.java
java -cp out Main
```
