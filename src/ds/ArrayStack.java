package ds;

// import adt.StackADT;  // <-- XOÁ dòng này

public class ArrayStack<T> { // <-- bỏ "implements StackADT<T>"
    private Object[] a = new Object[16];
    private int top = -1;

    public ArrayStack() {}
    public ArrayStack(int capacity){ a = new Object[Math.max(1, capacity)]; }

    public void push(T x) {                       // <-- bỏ @Override
        if (top + 1 == a.length) resize(a.length * 2);
        a[++top] = x;
    }

    @SuppressWarnings("unchecked")
    public T pop() {                              // <-- bỏ @Override
        if (isEmpty()) throw new IllegalStateException("Stack empty");
        T v = (T) a[top];
        a[top--] = null;
        return v;
    }

    @SuppressWarnings("unchecked")
    public T peek() {                             // <-- bỏ @Override
        if (isEmpty()) throw new IllegalStateException("Stack empty");
        return (T) a[top];
    }

    public boolean isEmpty() { return top < 0; }  // <-- bỏ @Override
    public int size()      { return top + 1; }    // <-- bỏ @Override

    private void resize(int n){
        Object[] b = new Object[n];
        System.arraycopy(a, 0, b, 0, top + 1);
        a = b;
    }
}
