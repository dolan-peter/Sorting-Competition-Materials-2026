import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;
import sun.misc.Unsafe;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

// To run on a single core, compile and then run as:
// taskset -c 0 java GroupN
// To avoid file reading/writing connections to the server, run in /tmp 
// of your lab machine.

public class Group3 {

	public static void main(String[] args) throws InterruptedException, FileNotFoundException {

		if (args.length < 2) {
			System.out.println(
					"Running tests since input and output file names not specified");
			SortingCompetitionComparator.runComparatorTests();
			System.exit(0);
		}

		String inputFileName = args[0];
		String outFileName   = args[1];
		
		// Uncomment to test comparator methods

		String [] data = readData(inputFileName); // read data as strings
		
		String [] toSort = data.clone(); // clone the data

		Data[] tst = sort(toSort); // call the sorting method once for JVM warmup
		
		toSort = data.clone(); // clone again

		Thread.sleep(10); // to let other things finish before timing; adds stability of runs

		long start = System.currentTimeMillis();

		Data[] tsting = sort(toSort); // sort again

		long end = System.currentTimeMillis();

		System.out.println(end - start);

		writeOutResultData(tsting, outFileName); // write out the results

	}


	private static String [] readData(String inputFileName) throws FileNotFoundException {
		ArrayList<String> input = new ArrayList<>();
		Scanner in = new Scanner(new File(inputFileName));

		while (in.hasNext()) {
			input.add(in.next());
		}

		in.close();

		// the string array is passed just so that the correct type can be created
        return input.toArray(new String [0]);
    }

    // YOUR SORTING METHOD GOES HERE.
    // You may call other methods and use other classes.
    // Note: you may change the return type of the method.
    // You would need to provide your own function that prints your sorted array to
    // a file in the exact same format that my program outputs
    private static double cdf(double x, double shortLen, double longLen) {
        double a = shortLen;
        double b = longLen;
        if (x <= 4.0) return 0.0;
        if (x < a) return 0.25 * Math.pow((x - 4.0) / (a - 4.0), 3.0);
        if (x < b) return 0.25 + 0.50 * (x - a) / (b - a);
        return 0.75 + 0.25 * (1.0 - Math.exp(-(x - b) / (b - a)));
    }

    private static Data[] sort(String [] toSort) {
        int n = toSort.length;

        Data[] data = new Data[n]; //calculate each string once

        for(int i = 0; i < n; i++) data[i] = new Data(toSort[i]);
        int B = Math.max(1, n / 4); 
        int[] bucketMap = new int[n];
        int[] bucketIndex = new int[B+1];

        //filtering into appropriate buckets based on estimated lengths
        for (int i = 0; i < n; i++) {
            double apxLen = Math.sqrt(2.0 * data[i].value); //approximate length using the value of the string
            int b = (int) (cdf(apxLen, 500.0, 1000.0) * B); //map the approximate length to a bucket
            if (b >= B) b = B - 1; //handle the edge case where b is on the bound
            bucketMap[i] = b;
            bucketIndex[b+1]++; 
        } 

        //sort each bucket and then overwrite original array with new values from each bucket, in order
        for (int b = 0; b < B; b++) bucketIndex[b + 1] += bucketIndex[b];

        int[] next = Arrays.copyOf(bucketIndex, B);
        Data[] placed = new Data[n];
        // flatten buckets
        for (int i = 0; i < n; i++) {
            placed[next[bucketMap[i]]++] = data[i];
        }

        // most switches is like 30, so just theta of N comparisons
        insertionSort(placed);
        return placed;
    }

    private static void insertionSort(Data[] arr) {
        for (int i = 1; i < arr.length; i++) {
            Data key = arr[i];
            int j = i - 1;
            while (j >= 0 && compareData(arr[j], key) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    private static int compareData(Data d1, Data d2) {
        if (d1.value != d2.value) {
            return Integer.compare(d1.value, d2.value);
        }
        if (d1.ones != d2.ones) {
            return Integer.compare(d1.ones, d2.ones);
        }
        if (d1.origStr.length() != d2.origStr.length()) {
            return Integer.compare(d1.origStr.length(), d2.origStr.length());
        }
        // grab reference of Strings private byte[] by the reference to it's string and 
        // the offset of where the reference to the byte[] value lies
        byte[] txt1 = rawMemAccess4Nerds.unsafe(d1.origStr);
        byte[] txt2 = rawMemAccess4Nerds.unsafe(d2.origStr);
        return Arrays.compare(txt1, txt2);
    }

    private static class Data {
        String origStr;
        // byte[] text;
        // Max size on curr seed is 6600
        // Expected Value is like 13 million -- 4 * sigma_0^3300 i + 3300 
        // max value of int 2^31 - 1 well beyond

        // int technically faster in loops vectorization
        int value;
        int ones;

        Data(String t){
            origStr = t;
            // grab reference of Strings private byte[] by the reference to it's string and 
            // the offset of where the reference to the byte[] value lies
            byte[] text = rawMemAccess4Nerds.unsafe(t);

            int idxs = 0, os = 0;
            int n = text.length;
            for (int i = 0; i < n; i++) {
                // vectorized lookup & branchless chk for 1
                int bit = text[i] & 1;
                // store idx -- I reverse the index from the length after the loop
                idxs += bit * i;
                // ones have to be stored and will tell us info about the sigma loop
                os += bit;
            }
            // pull out all constants in the sigma loop 
            value = 2 * ((n - 1) * os - idxs) + os;
            ones=os;
            }
        }
        private static class rawMemAccess4Nerds {
            static Field f;
            static Unsafe U;
            static {
                try {
                    // internal jdk object with special privileges
                    f = Unsafe.class.getDeclaredField("theUnsafe");
                    // allow access
                    f.setAccessible(true);
                    // grab singleton instance that can view private memory
                    U = (Unsafe) f.get(null);
                } catch (ReflectiveOperationException e) {
                    // obligatory
                    throw new ExceptionInInitializerError(e);
                }
            }
            // 20 == U.objectFieldOffset(String.class.getDeclaredField("value")); 
            static final long offset = 20; 
            // technically this is how we should access
            static public byte[] unsafe(String t){
                // try catch fallback for Lord George's ever pincering gaze
                try {
                    return (byte[]) U.getObject(t,offset);
                } catch (Exception e) {
                    // fallback that just manually copies byte[] -- actually a massive problem 
                    // if it hits because saving the extra memory causes a lot of problems for the compiler optimizations and garbage collection
                    // on my machine lose about 30ms if this were to hit everytime not including Exception overhead which is also substantial
                    return (byte[]) t.getBytes(StandardCharsets.ISO_8859_1);
                }
            }
        }
private static class SortingCompetitionComparator implements Comparator<String> {
    private static int toVal(String seq){
        int result = 0;
        int n = seq.length();
        int j = 1;
        for(int i = n-1; i>=0; i--){
            if(seq.charAt(i)=='1'){
                result += 2*j-1;
            }
            j++;				
        }

        return result;
    }
    private static int countOnes(String seq){
        int count = 0;
        int n = seq.length();
        for(int i = n-1; i>=0; i--){
            if(seq.charAt(i)=='1'){
                count++;
            }			
        }

        return count;
    }

    @Override
    public int compare(String seq1, String seq2) {
        int val1 = toVal(seq1);
        int val2 = toVal(seq2);
        int count1 = countOnes(seq1);
        int count2 = countOnes(seq2);

        if(val1 != val2){
            return val1 - val2; // Values are different
        } 

        if(count1 != count2){
            return count1 - count2; // # of ones are different
        } 

        if(seq1.length() != seq2.length()){
            return seq1.length() - seq2.length(); // Strings are different lengths
        }

        return seq1.compareTo(seq2);
    }

    public static void runComparatorTests() {
        String str24a = "101101";
        String str24b = "110011";
        String str24c = "10010000"; 
        String str24d = "1100000"; 
        String str25  = "11111";
        System.out.println(toVal(str24a)); // Should get 1 + 5 + 7 + 11   = 24
        System.out.println(toVal(str24b)); // Should get 1 + 3 + 9 + 11   = 24			 		
        System.out.println(toVal(str24c)); // Should get 9 + 15           = 24			 		
        System.out.println(toVal(str24d)); // Should get 13 + 11          = 24			 		
        System.out.println(toVal(str25)); // Should get 1 + 3 + 5 + 7 + 9 = 25

        System.out.println("Comparing arr1 and arr2");
        System.out.println((new SortingCompetitionComparator()).compare(str24a, str25)); //Neg	
        System.out.println((new SortingCompetitionComparator()).compare(str24a, str24c)); //Pos
        System.out.println((new SortingCompetitionComparator()).compare(str24a, str24b)); //Neg
        System.out.println((new SortingCompetitionComparator()).compare(str24c, str24d)); //Pos
    }		
}

private static void writeOutResult(String [] sorted, String outputFilename) throws FileNotFoundException {
    PrintWriter out = new PrintWriter(outputFilename);
    for (String s : sorted) {			
        out.println(s);
    }
    out.close();
}		
private static void writeOutResultData(Data[] sorted, String outputFilename) throws FileNotFoundException {
    PrintWriter out = new PrintWriter(outputFilename);
    for (Data s: sorted) {			
        out.println(s.origStr);
    }
    out.close();
}		
}
