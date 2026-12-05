package terminalMS;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Calc {
    public static final List<Character> sTNumeral = genSTNumeral();

    public static List<Character> genSTNumeral() {
        List<Character> numeral = new ArrayList<>();
        for (int i = 0; i < 10; i++) { // 0~9
            numeral.add((char) (i + 48));
        }
        for (int i = 0; i < 26; i++) { // a~z
            numeral.add((char) (i + 97));
        }
        for (int i = 0; i < 26; i++) { // A~Z
            numeral.add((char) (i + 65));
        }
        return numeral;
    }

    public static long powLong(long l, int e) {
        if (e < 0) {
            throw new IllegalArgumentException("e:" + e + " is smaller than 0 !");
        }

        long result = 1;
        for (int i = 0; i < e; i++) {
            result *= l;

            // tmp
            if (Long.MAX_VALUE / result < l) {
                System.err.println("powLong: " + l + "^" + e + " overflow");
            }
        }

        return result;
    }

    public static long permutation(int n, int r) {
        if (n < 0) {
            throw new IllegalArgumentException("n:" + n + " is smaller than 0 !");
        }

        if (r > n) {
            throw new IllegalArgumentException("r:" + r + " is larger than n:" + n + " !");
        }

        long re = 1;

        for (int i = n - r + 1; i <= n; i++) {
            re *= i;

            // tmp
            if (Long.MAX_VALUE / i < re) {
                System.err.println("permutation: " + n + "P" + r + " overflow");
            }
        }

        return re;
    }

    public static long factorial(int n) {
        return permutation(n, n);
    }

    public static long combination(int n, int r) {
        if (r > n / 2) {
            return combination(n, n - r);
        }
        return permutation(n, r) / factorial(r);
    }

    public static List<Integer> compose(List<Integer> elementCountList, Random random) {
        List<Integer> availableEList = new ArrayList<>(1);

        for (int i = 0; i < elementCountList.size(); i++) {
            for (int j = 0; j < elementCountList.get(i); j++) {
                availableEList.add(i);
            }
        }

        int aCount = availableEList.size();

        List<Integer> list = new ArrayList<>(aCount);

        while (aCount > 0) {
            int r = random.nextInt(0, aCount);

            list.add(availableEList.get(r));
            availableEList.remove(r);

            aCount = availableEList.size();
        }

        return list;
    }

    public static String toNAry(long value, List<Character> numeral) {
        int n = numeral.size();

        if (n < 2) {
            throw new IllegalArgumentException("n:" + n + " is smaller than 2 !");
        }

        if (value < 0) {
            throw new IllegalArgumentException("value:" + value + " is smaller than 0 !");
        }

        int length = 1;
        try {
            while (powLong(n, length) <= value) {
                length++;
            }
        } catch (ArithmeticException e) {
        }

        StringBuilder sb = new StringBuilder();

        for (int i = length; i > 0; i--) {
            long divisor = powLong(n, i - 1);
            sb.append(numeral.get((int) (value / divisor))); // (value/divisor) is in [0,n-1]
            value %= divisor;
        }

        return sb.toString();
    }

    public static byte[] toNAryArray(long value, byte n, int length) {
        if (n < 2) {
            throw new IllegalArgumentException("n:" + n + " is smaller than 2 !");
        }
        if (powLong(n, length) <= value) {
            throw new IndexOutOfBoundsException(
                    "value:" + value + " is larger than n^length:" + n + "^" + length + " !");
        }

        byte[] ar = new byte[length];

        for (int i = 0; i < length; i++) {
            long divisor = powLong(n, length - 1 - i);
            ar[i] = (byte) (value / divisor); // (value/divisor) is in [0,n-1]
            value %= divisor;
        }

        return ar;
    }

    public static long fromNAry(String nAray, List<Character> numeral) {
        long result = 0;

        int n = numeral.size();
        String[] ar = nAray.split("");
        int length = ar.length;

        for (int i = 0; i < length; i++) {
            int index = numeral.indexOf(ar[i].charAt(0));

            if (index == -1) {
                throw new IllegalArgumentException("ar[i]:" + ar[i] + " is not member of numeral:" + numeral + " !");
            }

            result += index * powLong(n, length - 1 - i);
        }

        return result;
    }

    public static char toSTNumeral(int value) {
        int n = value;
        while (n < 0) { // convert n in [0,63]
            n += 62;
        }

        return toNAry(n, sTNumeral).charAt(0);
    }

    public static int fromSTNumeral(char sT) {
        return (int) fromNAry(String.valueOf(sT), sTNumeral);
    }

    public static List<Integer> permute(long index, List<Integer> elementCountList, int length, boolean disposable) {
        List<Integer> availableEList = new ArrayList<>(1);
        for (int i = 0; i < elementCountList.size(); i++) {
            for (int j = 0; j < elementCountList.get(i); j++) {
                availableEList.add(i);
            }
        }

        List<Integer> list = new ArrayList<>(length);

        for (int i = 0; i < length; i++) {
            int size = availableEList.size();
            if (size > 0) {
                int rIndex = ((int) (index % size));

                list.add(availableEList.get(rIndex));
                if (disposable) {
                    availableEList.remove(rIndex);
                }

                index /= size;
            } else {
                list.add(0);
            }
        }

        return list;
    }

    public static List<Boolean> choose(List<Boolean> list, long index, int n, int r) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("index:" + index + " is smaller than 0 !");
        }
        if (index >= combination(n, r)) {
            throw new IndexOutOfBoundsException(
                    "index:" + index + " is larger than nCr - 1:" + (combination(n, r) - 1) + " !");
        }
        if (r < 0) {
            throw new IllegalArgumentException("r:" + r + " is smaller than 0 !");
        }
        if (r > n) {
            throw new IllegalArgumentException("r:" + r + " is larger than n:" + n + " !");
        }

        if (r > 0) {
            long nextIndex = index;
            int addECount = 1;

            for (int i = 1; i <= n - r; i++) {
                long c = combination(n - i, r - 1);
                if (nextIndex >= c) {
                    nextIndex -= c;
                    addECount++;
                } else {
                    break;
                }
            }

            // if addECount = 3, add {f, f, t}
            for (int i = 1; i < addECount; i++) {
                list.add(false);
            }
            list.add(true);

            return choose(list, nextIndex, n - addECount, r - 1);
        } else {
            for (int i = 0; i < n; i++) {
                list.add(false);
            }
            return list;
        }
    }

    public static List<Boolean> choose(long index, int n, int r) {
        return choose(new ArrayList<>(1), index, n, r);
    }

    public static int[] rearrange(long index, int[] elementCounts, int[] eSum, long pattern) {
        int sum = eSum[0];
        long classSize = pattern;

        int[] ar = new int[sum];
        for (int i = 0; i < sum; i++) {
            ar[i] = -1;
        }

        for (int i = 0; i < elementCounts.length; i++) {
            classSize /= combination(eSum[i], elementCounts[i]);
            List<Boolean> cList = choose(index / classSize, eSum[i], elementCounts[i]);
            int cI = 0;
            for (int j = 0; j < sum; j++) {
                if (ar[j] == -1) {
                    if (cList.get(cI)) {
                        ar[j] = i;
                    }
                    cI++;
                }
            }
            index %= classSize;
        }

        return ar;
    }

    public static int[] rearrange(long index, int[] elementCounts) {
        int[] eSum = reverse(getCumulative(reverse(elementCounts))); // {a, b, c} -> {a+b+c, b+c, c}

        return rearrange(index, elementCounts, eSum, patternOfRearrange(elementCounts, eSum));
    }

    public static long patternOfRearrange(int[] elementCounts, int[] eSum) {
        long r = 1;

        for (int i = 0; i < elementCounts.length; i++) {
            r *= combination(eSum[i], elementCounts[i]);

            // tmp
            if (Long.MAX_VALUE / combination(eSum[i], elementCounts[i]) < r) {
                System.err.println("patternOfRearrange: overflow");
            }
        }

        return r;
    }

    public static long patternOfRearrange(int[] elementCounts) {
        int[] eSum = reverse(getCumulative(reverse(elementCounts))); // {a, b, c} -> {a+b+c, b+c, c}

        return patternOfRearrange(elementCounts, eSum);
    }

    public static int[] getCumulative(int[] ar) {
        int[] r = new int[ar.length];

        int sum = 0;
        for (int i = 0; i < r.length; i++) {
            sum += ar[i];
            r[i] = sum;
        }

        return r;
    }

    public static int[] reverse(int[] ar) {
        int[] r = new int[ar.length];

        for (int i = 0; i < r.length; i++) {
            r[i] = ar[ar.length - 1 - i];
        }

        return r;
    }

    // def {[n: 3, eC: {4, 2, 1, 1}]} 11 = 3+4+3+1
    // i=0 {0, [n: 3, eC: {2, 1, 1}]} 3 = 1+2
    // j=0 {0, 1, [n: 2, eC: {1, 1}]} 1 = 1
    // k=0 {0, 1, 1, [n: 1, eC: {1}]} 1
    // j=1 {0, 2, [n: 1, eC: {1, 1}]} 2 = 1+1
    // k=0 {0, 2, 1, [n: 1, eC: {1}]} 1
    // k=1 {0, 2, 0, [n: 0, eC: {1}]} 1
    // i=1 {1, [n: 2, eC: {2, 1, 1}]} 4 = 1+2+1
    // ...
    // i=2 {2, [n: 1, eC: {2, 1, 1}]} 3 = 2+1
    // ...
    // i=3 {3, [n: 0, eC: {2, 1, 1}]} 1 = 1
    // ...
    public static int patternOfChoise(int n, List<Integer> elementCountList) {
        List<Integer> list = new ArrayList<>(elementCountList);
        int f = list.getFirst();

        if (list.size() == 1) {
            if (f < n) {
                return 0;
            }
            return 1;
        }

        list.removeFirst();

        int r = 0;

        for (int i = 0; i <= f && i <= n; i++) {
            r += patternOfChoise(n - i, list);
        }

        return r;
    }
}
