package algo.sort;

import java.util.List;
import model.Book;

public class InsertionSort {

    // GIỮ NGUYÊN: insertion sort cho mảng int
    public static void sort(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    // BỔ SUNG: insertion sort cho danh sách Book theo Title (để benchmark/Main gọi)
    public static void byTitle(List<Book> a) {
        for (int i = 1; i < a.size(); i++) {
            Book key = a.get(i);
            int j = i - 1;
            while (j >= 0 && a.get(j).getTitle().compareTo(key.getTitle()) > 0) {
                a.set(j + 1, a.get(j));
                j--;
            }
            a.set(j + 1, key);
        }
    }
}
