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
            long tmp = result;
            result *= l;

            if (result / tmp != l) {
                throw new IndexOutOfBoundsException("result overflows !");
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
        }

        return re;
    }

    public static long factorial(int n) {
        return permutation(n, n);
    }

    public static long combination(int n, int r) {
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

    public static int[] rearrange(long index, int[] elementCounts) {
        int eSize = elementCounts.length;

        int[] eSum = new int[eSize];
        int sum = 0;
        for (int i = eSize - 1; i >= 0; i--) {
            sum += elementCounts[i];
            eSum[i] = sum;
        }

        int[] ar = new int[sum];
        for (int i = 0; i < sum; i++) {
            ar[i] = -1;
        }

        int cI;
        List<Boolean> cList;
        long classSize = 1;

        for (int i = 0; i < eSize; i++) {
            classSize *= combination(eSum[i], elementCounts[i]);
        }

        for (int i = 0; i < eSize; i++) {
            classSize /= combination(eSum[i], elementCounts[i]);
            cList = choose(index / classSize, eSum[i], elementCounts[i]);
            cI = 0;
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

    public static long patternOfRearrange(int[] elementCounts) {
        int eSize = elementCounts.length;
        
        int[] classSizes = new int[eSize];
        int sum = 0;
        for (int i = eSize - 1; i >= 0; i--) {
            sum += elementCounts[i];
            classSizes[i] = sum;
        }

        long r = 1;

        for (int i = 0; i < eSize; i++) {
            r *= combination(classSizes[i], elementCounts[i]);
        }

        return r;
    }
}
