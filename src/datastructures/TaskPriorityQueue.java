package datastructures;

import model.Gorev;

public class TaskPriorityQueue {
    private Gorev[] heap;
    private int size;
    private int capacity;

    public TaskPriorityQueue(int capacity) {
        this.capacity = capacity;
        this.heap = new Gorev[capacity];
        this.size = 0;
    }

    public TaskPriorityQueue() {
        this(50);
    }

    private int parent(int index) { return (index - 1) / 2; }
    private int leftChild(int index) { return (index * 2) + 1; }
    private int rightChild(int index) { return (index * 2) + 2; }

    private void swap(int i, int j) {
        Gorev temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    // Kapasite dolarsa diziyi kendi döngümüzle büyütürüz (hazır kütüphane yok)
    private void kapasiteArtir() {
        int yeniKapasite = capacity * 2;
        Gorev[] yeniDizi = new Gorev[yeniKapasite];
        for (int i = 0; i < size; i++) {
            yeniDizi[i] = heap[i];
        }
        heap = yeniDizi;
        capacity = yeniKapasite;
    }

    // Önce öncelik (1 en acil), eşitse teslim tarihi daha yakın olan öne geçer
    private boolean oncelikliMi(Gorev a, Gorev b) {
        if (a.getOncelik() != b.getOncelik()) {
            return a.getOncelik() < b.getOncelik();
        }
        if (a.getTeslimTarihi() != null && b.getTeslimTarihi() != null) {
            return a.getTeslimTarihi().isBefore(b.getTeslimTarihi());
        }
        return a.getGorevNo() < b.getGorevNo();
    }

    public void insert(Gorev gorev) {
        if (size >= capacity) {
            kapasiteArtir();
        }

        heap[size] = gorev;
        int current = size;
        size++;

        while (current > 0 && oncelikliMi(heap[current], heap[parent(current)])) {
            swap(current, parent(current));
            current = parent(current);
        }
    }

    public Gorev peek() {
        if (isEmpty()) {
            return null;
        }
        return heap[0];
    }

    public Gorev extractMin() {
        if (isEmpty()) {
            return null;
        }

        Gorev minTask = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;

        if (size > 0) {
            bubbleDown(0);
        }
        return minTask;
    }

    public boolean removeByGorevNo(int gorevNo) {
        int index = -1;
        for (int i = 0; i < size; i++) {
            if (heap[i].getGorevNo() == gorevNo) {
                index = i;
                break;
            }
        }
        if (index == -1) return false;

        heap[index] = heap[size - 1];
        heap[size - 1] = null;
        size--;

        if (index < size) {
            int current = index;
            while (current > 0 && oncelikliMi(heap[current], heap[parent(current)])) {
                swap(current, parent(current));
                current = parent(current);
            }
            bubbleDown(current);
        }
        return true;
    }

    // Kuyruğu bozmadan öncelik sırasına göre dizi döndürür
    public Gorev[] siraliListe() {
        TaskPriorityQueue kopya = new TaskPriorityQueue(capacity > 10 ? capacity : 10);
        for (int i = 0; i < size; i++) {
            kopya.insert(heap[i]);
        }
        Gorev[] sonuc = new Gorev[size];
        int indeks = 0;
        while (!kopya.isEmpty()) {
            sonuc[indeks++] = kopya.extractMin();
        }
        return sonuc;
    }

    private void bubbleDown(int index) {
        int smallest = index;
        int left = leftChild(index);
        int right = rightChild(index);

        if (left < size && oncelikliMi(heap[left], heap[smallest])) {
            smallest = left;
        }
        if (right < size && oncelikliMi(heap[right], heap[smallest])) {
            smallest = right;
        }
        if (smallest != index) {
            swap(index, smallest);
            bubbleDown(smallest);
        }
    }

    public boolean isEmpty() { return size == 0; }
    public int getSize() { return size; }
}
