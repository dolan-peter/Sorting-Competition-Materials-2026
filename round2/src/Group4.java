
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
//Anton and Nursultan
public class Group4 {

    public static void main(String[] args)
            throws InterruptedException, FileNotFoundException {

        if (args.length < 2) {
            System.out.println(
                    "Running tests since input and output file names not specified");
            SortingCompetitionComparator.runComparatorTests();
            System.exit(0);
        }

        String inputFileName = args[0];
        String outFileName = args[1];

        String[] data = readData(inputFileName);
        String[] toSort = data.clone();

        sort(toSort);

        toSort = data.clone();

        Thread.sleep(10);

        long start = System.currentTimeMillis();
        sort(toSort);
        long end = System.currentTimeMillis();

        System.out.println(end - start);

        writeOutResult(toSort, outFileName);
    }

    private static String[] readData(String inputFileName)
            throws FileNotFoundException {

        ArrayList<String> input = new ArrayList<>();
        Scanner in = new Scanner(new File(inputFileName));

        while (in.hasNext()) {
            input.add(in.next());
        }

        in.close();

        return input.toArray(new String[0]);
    }


    private static void sort(String[] data) {

        int n = data.length;

        long[] sums = new long[n];
        int[] ones = new int[n];
        int[] lengths = new int[n];

        for (int i = 0; i < n; i++) {

            String s = data[i];
            lengths[i] = s.length();

            long sum = 0;
            int count = 0;
            int position = 1;

            for (int j = s.length() - 1; j >= 0; j--, position++) {
                if (s.charAt(j) == '1') {
                    sum += 2L * position - 1;
                    count++;
                }
            }

            sums[i] = sum;
            ones[i] = count;
        }

        int[] indexes = new int[n];
        int[] temp = new int[n];

        for (int i = 0; i < n; i++) {
            indexes[i] = i;
        }

        mergeSort(indexes, temp, 0, n - 1,
                sums, ones, lengths, data);

        String[] sorted = new String[n];

        for (int i = 0; i < n; i++) {
            sorted[i] = data[indexes[i]];
        }

        System.arraycopy(sorted, 0, data, 0, n);
    }

    private static void mergeSort(
            int[] indexes, int[] temp, int left, int right,
            long[] sums, int[] ones, int[] lengths, String[] data) {

        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;

        mergeSort(indexes, temp, left, mid,
                sums, ones, lengths, data);

        mergeSort(indexes, temp, mid + 1, right,
                sums, ones, lengths, data);

        if (compare(indexes[mid], indexes[mid + 1],
                sums, ones, lengths, data) <= 0) {
            return;
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {

            if (compare(indexes[i], indexes[j],
                    sums, ones, lengths, data) <= 0) {
                temp[k++] = indexes[i++];
            } else {
                temp[k++] = indexes[j++];
            }
        }

        while (i <= mid) {
            temp[k++] = indexes[i++];
        }

        while (j <= right) {
            temp[k++] = indexes[j++];
        }

        for (int x = left; x <= right; x++) {
            indexes[x] = temp[x];
        }
    }

    private static int compare(
            int a, int b, long[] sums,
            int[] ones, int[] lengths, String[] data) {

        int result = Long.compare(sums[a], sums[b]);

        if (result != 0) return result;

        result = Integer.compare(ones[a], ones[b]);

        if (result != 0) return result;

        result = Integer.compare(lengths[a], lengths[b]);

        if (result != 0) return result;

        return data[a].compareTo(data[b]);
    }


    public static void runComparatorTests() {

            String str24a = "101101";
            String str24b = "110011";
            String str24c = "10010000";
            String str24d = "1100000";
            String str25 = "11111";

            System.out.println(toVal(str24a));
            System.out.println(toVal(str24b));
            System.out.println(toVal(str24c));
            System.out.println(toVal(str24d));
            System.out.println(toVal(str25));

            System.out.println("Comparing arr1 and arr2");
            System.out.println(
                    (new SortingCompetitionComparator()).compare(str24a, str25));
            System.out.println(
                    (new SortingCompetitionComparator()).compare(str24a, str24c));
            System.out.println(
                    (new SortingCompetitionComparator()).compare(str24a, str24b));
            System.out.println(
                    (new SortingCompetitionComparator()).compare(str24c, str24d));
        }
    }
}

