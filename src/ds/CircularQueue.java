package ds;

// import adt.QueueADT;  // <-- XOÁ

public class CircularQueue<T> { // <-- bỏ "implements QueueADT<T>"
    private Object[] a;
    private int head = 0, tail = 0, cnt = 0;

    public CircularQueue(){ this(16); }
    public CircularQueue(int capacity){ a = new Object[Math.max(1, capacity)]; }

    public void enqueue(T x) {                   // <-- bỏ @Override
        if (cnt == a.length) resize(a.length * 2);
        a[tail] = x;
        tail = (tail + 1) % a.length;
        cnt++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {                         // <-- bỏ @Override
        if (isEmpty()) throw new IllegalStateException("Queue empty");
        T v = (T) a[head];
        a[head] = null;
        head = (head + 1) % a.length;
        cnt--;
        return v;
    }

    @SuppressWarnings("unchecked")
    public T peek() {                            // <-- bỏ @Override
        if (isEmpty()) throw new IllegalStateException("Queue empty");
        return (T) a[head];
    }

    public boolean isEmpty() { return cnt == 0; } // <-- bỏ @Override
    public int size()       { return cnt; }       // <-- bỏ @Override

    private void resize(int n){
        Object[] b = new Object[n];
        for (int i = 0; i < cnt; i++) b[i] = a[(head + i) % a.length];
        a = b; head = 0; tail = cnt;
    }

    // --- thêm để Main gọi được ---
    public void display() {
        for (int i = 0; i < cnt; i++) {
            @SuppressWarnings("unchecked")
            T v = (T) a[(head + i) % a.length];
            System.out.println(v);
        }
    }
}
