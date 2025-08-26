package algo.sort;

import java.util.ArrayList;
import java.util.List;
import model.Book;

public class MergeSort {

    /** Sort theo author (stable) */
    public static void byAuthor(List<Book> a) {
        if (a == null || a.size() <= 1) return;
        List<Book> tmp = new ArrayList<>(a);
        ms(a, tmp, 0, a.size() - 1);
    }

    private static void ms(List<Book> a, List<Book> t, int l, int r) {
        if (l >= r) return;
        int m = (l + r) >>> 1;
        ms(a, t, l, m);
        ms(a, t, m + 1, r);
        merge(a, t, l, m, r);
    }

    private static void merge(List<Book> a, List<Book> t, int l, int m, int r) {
        int i = l, j = m + 1, k = l;
        while (i <= m && j <= r) {
            // DÙNG GETTER để tránh lỗi "field not visible"
            if (a.get(i).getAuthor().compareTo(a.get(j).getAuthor()) <= 0) {
                t.set(k++, a.get(i++));
            } else {
                t.set(k++, a.get(j++));
            }
        }
        while (i <= m) t.set(k++, a.get(i++));
        while (j <= r) t.set(k++, a.get(j++));
        for (int x = l; x <= r; x++) a.set(x, t.get(x));
    }
}
