import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Main {

    private static void saveArrayToFile(int[] arr, String fileName) {
        try (PrintWriter pw = new PrintWriter(fileName)) {
            for (int i = 0; i < arr.length; i++) {
                if (i > 0) pw.print(" ");
                pw.print(arr[i]);
            }
            pw.println();
        } catch (IOException e) {
            System.err.println("Ошибка записи в " + fileName + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) throws FileNotFoundException {
        Scanner sc = new Scanner(System.in);

        int choice = -1;
        while (choice != 1 && choice != 2) {
            System.out.println("Введите массив");
            System.out.println("1. Из файла input.txt");
            System.out.println("2. Вручную");
            System.out.print("Выберите 1 или 2: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                if (choice != 1 && choice != 2) {
                    System.out.println("Ошибка: введите 1 или 2\n");
                }
            }
            else {
                System.out.println("Ошибка: введите 1 или 2\n");
                sc.next();
            }
        }


        int[] arr;
        if (choice == 1) {
            try (Scanner fileScanner = new Scanner(new File("input.txt"))) {
                int n = fileScanner.nextInt();
                arr = new int[n];
                for (int i = 0; i < n; i++) {
                    arr[i] = fileScanner.nextInt();
                }
                System.out.println("Массив из файла: " + java.util.Arrays.toString(arr));
            } catch (FileNotFoundException e) {
                System.err.println("Файл input.txt не найден!");
                return;
            } catch (Exception e) {
                System.err.println("Ошибка формата файла: " + e.getMessage());
                return;
            }
        }
        else {
                System.out.print("Введите длину массива (целое положительное число): ");
                while (!sc.hasNextInt()) {
                    System.out.println("Введите число");
                    sc.next();
                    System.out.print("Длина массива: ");
                }
                int n = sc.nextInt();
                if (n <= 0) {
                    System.err.println("Длина должна быть больше нуля");
                    return;
                }
                arr = new int[n];
                System.out.println("Введите массив из " + n + " целых чисел:");
                for (int i = 0; i < n; i++) {
                    while (!sc.hasNextInt()) {
                        System.out.println("Ошибка: введите целое число!");
                        sc.next();
                    }
                    arr[i] = sc.nextInt();
                }
                System.out.println("Введённый массив: " + java.util.Arrays.toString(arr));
        }

        //Создание и построение дерева
        FenwickTree ft = new FenwickTree(arr.length);
        ft.build(arr);
        System.out.println("Дерево Фенвика построено\n");

        //Работа с деревом
        while (true) {
            System.out.println("Команды (0-индексация):");
            System.out.println("1 index delta (обноаление элемента)");
            System.out.println("2 index (сумма от 0 до index)");
            System.out.println("3 left right (сумма на отрезке)");
            System.out.println("4 (визуаизация дерева)");
            System.out.println("0 (выход)");
            System.out.print("Введите команду");

            String cmd = sc.next();
            try {
                switch (cmd) {
                    case "1":
                        int i = sc.nextInt();
                        int d = sc.nextInt();
                        ft.update(i, d);
                        System.out.println("Update: a[" + i + "] += " + d);
                        break;
                    case "2":
                        int idx = sc.nextInt();
                        System.out.println("prefixSum(" + idx + ") = " + ft.prefixSum(idx));
                        break;
                    case "3":
                        int l = sc.nextInt();
                        int r = sc.nextInt();
                        System.out.println("rangeSum(" + l + ", " + r + ") = " + ft.rangeSum(l, r));
                        break;
                    case "4":
                        visualizeAsTree(ft);
                        break;
                    case "0":
                        saveArrayToFile(ft.getCurrentArray(), "output.txt");
                        System.out.println("Финальный массив сохранён в output.txt");
                        System.out.println("До свидания!");
                        sc.close();
                        return;
                    default:
                        System.out.println("Неверный ввод");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                sc.nextLine(); // сбросить строку
            }
        }
    }

    // Визуализация дерева в 1-индексации
    public static void visualizeAsTree(FenwickTree ft) {
        int n = ft.getN();
        if (n == 0) {
            System.out.println("Дерево пустое");
            return;
        }

        // Найдём родителя для каждого узла
        int[] parent = new int[n + 1]; // parent[i] = родитель узла i
        for (int i = 1; i <= n; i++) {
            int next = i + (i & -i);
            parent[i] = (next <= n) ? next : -1; // -1 = корень
        }

        // Ищем корни
        boolean[] isRoot = new boolean[n + 1];
        for (int i = 1; i <= n; i++) {
            if (parent[i] == -1) {
                isRoot[i] = true;
            }
        }

        // Строим детей для каждого узла
        int[] childCount = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            if (parent[i] != -1) {
                childCount[parent[i]]++;
            }
        }

        // Массив списков детей
        int[][] children = new int[n + 1][];
        for (int i = 1; i <= n; i++) {
            children[i] = new int[childCount[i]];
        }
        int[] ptr = new int[n + 1]; // указатели для заполнения
        for (int i = 1; i <= n; i++) {
            if (parent[i] != -1) {
                int p = parent[i];
                children[p][ptr[p]++] = i;
            }
        }

        // Сортируем детей по возрастанию (для порядка)
        for (int i = 1; i <= n; i++) {
            java.util.Arrays.sort(children[i]);
        }

        for (int i = 1; i <= n; i++) {
            if (isRoot[i]) {
                printTree(i, children, "", true, ft);
            }
        }
        System.out.println();
    }

    // Рекурсивная печать дерева
    private static void printTree(int node, int[][] children, String prefix, boolean isLast, FenwickTree ft) {
        System.out.println(prefix + (isLast ? "└ " : "├-") + "t[" + node + "] = " + ft.getInternalValue(node));

        int[] ch = children[node];
        for (int i = 0; i < ch.length; i++) {
            boolean last = (i == ch.length - 1);
            String newPrefix = prefix + (isLast ? "   " : "|  ");
            printTree(ch[i], children, newPrefix, last, ft);
        }
    }
}