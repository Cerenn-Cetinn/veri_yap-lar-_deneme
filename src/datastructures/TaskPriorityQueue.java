package datastructures;

import model.Gorev;

public class TaskPriorityQueue {

    public enum SiralamaKriteri {
        ONCELIK,
        TESLIM_TARIHI
    }

    private Gorev[] heap;
    private int size;
    private int capacity;
    private final SiralamaKriteri kriter;

    public TaskPriorityQueue(int capacity, SiralamaKriteri kriter) {
        this.capacity = capacity;
        this.heap = new Gorev[capacity];
        this.size = 0;
        this.kriter = kriter;
    }

    public TaskPriorityQueue() {
        this(50, SiralamaKriteri.ONCELIK);
    }

    private int parent(int index) { return (index - 1) / 2; }
    private int leftChild(int index) { return (index * 2) + 1; }
    private int rightChild(int index) { return (index * 2) + 2; }

    private void swap(int i, int j) {
        Gorev temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void kapasiteArtir() {
        int yeniKapasite = capacity * 2;
        Gorev[] yeniDizi = new Gorev[yeniKapasite];
        for (int i = 0; i < size; i++) {
            yeniDizi[i] = heap[i];
        }
        heap = yeniDizi;
        capacity = yeniKapasite;
    }

    private boolean oncelikliMi(Gorev a, Gorev b) {
        if (kriter == SiralamaKriteri.TESLIM_TARIHI) {
            if (a.getTeslimTarihi() != null && b.getTeslimTarihi() != null) {
                if (!a.getTeslimTarihi().equals(b.getTeslimTarihi())) {
                    return a.getTeslimTarihi().isBefore(b.getTeslimTarihi());
                }
            }
            if (a.getOncelik() != b.getOncelik()) {
                return a.getOncelik() < b.getOncelik();
            }
            return a.getGorevNo() < b.getGorevNo();
        } else {
            if (a.getOncelik() != b.getOncelik()) {
                return a.getOncelik() < b.getOncelik();
            }
            if (a.getTeslimTarihi() != null && b.getTeslimTarihi() != null) {
                if (!a.getTeslimTarihi().equals(b.getTeslimTarihi())) {
                    return a.getTeslimTarihi().isBefore(b.getTeslimTarihi());
                }
            }
            return a.getGorevNo() < b.getGorevNo();
        }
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
        return isEmpty() ? null : heap[0];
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

    // Verilen görev dizisini seçilen kritere göre Min-Heap kullanarak sıralar
    public static Gorev[] sirala(Gorev[] kaynak, SiralamaKriteri kriter) {
        TaskPriorityQueue pq = new TaskPriorityQueue(kaynak.length > 10 ? kaynak.length : 10, kriter);
        for (int i = 0; i < kaynak.length; i++) {
            pq.insert(kaynak[i]);
        }
        Gorev[] sonuc = new Gorev[kaynak.length];
        int indeks = 0;
        while (!pq.isEmpty()) {
            sonuc[indeks++] = pq.extractMin();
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
