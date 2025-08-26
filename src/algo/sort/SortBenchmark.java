package algo.sort;

import model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SortBenchmark {
    private static final Random rnd = new Random(42);

    public static void run() {
        int[] ns = {1000, 5000, 20000};
        System.out.println("n,Insertion(ms),Merge(ms)");
        for (int n : ns) {
            long t1 = avgMs(() -> InsertionSort.byTitle(randBooks(n)), 6, 1);
            long t2 = avgMs(() -> MergeSort.byAuthor(randBooks(n)),   6, 1);
            System.out.printf("%d,%d,%d%n", n, t1, t2);
        }
    }

    private static List<Book> randBooks(int n) {
        List<Book> L = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            // title, author, price(double), stock(int), currency(String)
            L.add(new Book(
                "T" + rnd.nextInt(),
                "A" + rnd.nextInt(),
                5.0 + rnd.nextInt(50),
                1,
                "USD"
            ));
        }
        return L;
    }

    private static long avgMs(Runnable r, int runs, int dropFirst) {
        long sum = 0;
        for (int i = 0; i < runs; i++) {
            long t = timeMs(r);
            if (i >= dropFirst) sum += t; // bỏ lượt warm-up đầu
        }
        return sum / Math.max(1, (runs - dropFirst));
    }

    private static long timeMs(Runnable r) {
        long s = System.nanoTime();
        r.run();
        return (System.nanoTime() - s) / 1_000_000;
    }
}
