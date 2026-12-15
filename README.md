# Öğrenci Proje ve Görev Takip Sistemi

## Proje Genel Tanımı

Bir proje grubunun görevlerini sorumlu, öncelik ve teslim tarihiyle takip eden bir uygulamadır. Görevler yapılacak, devam ediyor ve tamamlandı durumları arasında yönetilir; teslim tarihi geçmiş görevler geciken olarak gösterilir.

---

## Proje Ekip Üyeleri ve İş Bölümü

- **Ceren Çetin:** Görev ve Üye Sorgulama & Hash Table / Hash Map Yapısı
- **Ebrar Gökçe Bahşi:** Görev Öncelik/Tarih Sıralaması & Priority Queue Yapısı
- **Gül Çevik:** Geri Alma (Undo) Mekanizması & Stack Veri Yapısı
- **İbrahim Halil Yıldırım:** Görev Listesi CRUD İşlemleri & Doubly Linked List Yapısı

---

## Kullanılan Teknolojiler

1. Dil: Java
2. Arayüz: JavaFX
3. Veri Depolama: Projeye özel uzantılı metin dosyası (`gorev_takip.ogt`)
4. Sürüm Kontrolü: GitHub

---

## Veri Yapıları ve Tercih Nedenleri

- **Stack (Undo/Geri Alma):** Son durum değişikliklerini geriye doğru işletmek amacıyla LIFO yapısı için tercih edildi.
- **Priority Queue (Min-Heap):** Teslim tarihi yaklaşan veya yüksek öncelikli görevlerin anında çekilmesi için kullanıldı.
- **Doubly Linked List (Görev Listesi):** Görevlerin dinamik yönetimi ve hızlı silme/ekleme operasyonları için seçildi.
- **Hash Table (Arama/Sorgulama):** Görev numarası veya sorumlusuna göre O(1) maliyetle anlık erişim sağlamak için kullanıldı.

---

## Veri Kaydetme ve Yükleme (`.ogt`)

Projede hazır veritabanı kullanılmamıştır. Tüm kullanıcı hesapları, projeler, grup üyeleri, görevler ve geri alma kayıtları **`gorev_takip.ogt`** dosyasında saklanır. Program açıldığında bu dosyadaki veriler otomatik olarak 4 veri yapısına yüklenir; her kaydetme, güncelleme, silme ve geri alma işleminde dosya anlık olarak güncellenir.

- İlk açılışta sistem boş olarak başlar; **Hesap Oluştur** ekranından kendi hesabınızı oluşturup proje, üye ve görevlerinizi ekleyebilirsiniz.

---

## Proje Temel Klasör Yapısı

```text
veri_yap-lar-_deneme/
├── src/
│   ├── model/           # Gorev, Proje, Grup, GrupUyesi, Kullanici, durum enumları
│   ├── datastructures/  # GorevLinkedList, GorevHashTablosu, TaskPriorityQueue, UndoStack
│   ├── storage/         # VeriDeposu (.ogt dosya okuma/yazma)
│   ├── ui/              # GorevTakipFX, PencereYardimcisi, SimgeYardimcisi, style.css
│   └── Main.java        # Çalıştırma dosyası
├── gorev_takip.ogt      # Projeye özel uzantılı kalıcı veri dosyası
├── calistir_javafx.bat
├── README.md
└── .gitignore
```

## Çalıştırma

Windows üzerinde tek tıkla çalıştırmak için `calistir_javafx.bat` dosyasını çalıştırabilir veya terminalden:

```bash
javac --module-path "C:\Users\Ceren\javafx-sdk\javafx-sdk-21.0.5\lib" --add-modules javafx.controls -encoding UTF-8 -d out src/model/*.java src/datastructures/*.java src/storage/*.java src/ui/*.java src/Main.java
copy src\ui\style.css out\ui\style.css
java --module-path "C:\Users\Ceren\javafx-sdk\javafx-sdk-21.0.5\lib" --add-modules javafx.controls -cp out Main
```
