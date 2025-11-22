public class FenwickTree {
    private int n;
    private int[] t; // 1-индексация, t[0] не используется

    public int getN() {
        return n;
    }

    public FenwickTree(int size) {
        if (size <= 0) throw new IllegalArgumentException("Размер должен быть больше нуля");
        n = size;
        t = new int[n + 1];
    }

    public void build(int[] arr) {
        if (arr == null || arr.length != n)
            throw new IllegalArgumentException("Длина массива не равна " + n);
        for (int i = 0; i <= n; i++) t[i] = 0;
        for (int i = 0; i < n; i++) {
            update(i, arr[i]);
        }
    }

    public void update(int index, int delta) {
        if (index < 0 || index >= n)
            throw new IndexOutOfBoundsException("Индекс вне [0, " + (n - 1) + "]");
        for (int i = index + 1; i <= n; i += i & -i) {
            t[i] += delta;
        }
    }

    public int prefixSum(int index) {
        if (index < 0) return 0;
        if (index >= n) index = n - 1;
        int sum = 0;
        for (int i = index + 1; i > 0; i -= i & -i) {
            sum += t[i];
        }
        return sum;
    }

    public int rangeSum(int left, int right) {
        if (left > right) return 0;
        if (left == 0) return prefixSum(right);
        return prefixSum(right) - prefixSum(left - 1);
    }

    public int[] getCurrentArray() {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = prefixSum(i);
            if (i > 0) a[i] -= prefixSum(i - 1);
        }
        return a;
    }

    public int getInternalValue(int i) {
        if (i < 1 || i > n) throw new IndexOutOfBoundsException();
        return t[i];
    }
}