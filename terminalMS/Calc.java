package terminalMS;

import java.util.ArrayList;
import java.util.Collections;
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

    private static Random genRandom() {
        return new Random();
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

    public static List<Integer> comb(List<Integer> elementCountList, Random random) {
        List<Integer> list = new ArrayList<>();

        int n = 0;

        for (int i = 0; i < elementCountList.size(); i++) {
            int targetValue = elementCountList.get(i);

            for (int j = 0; j < targetValue; j++) {
                list.add(i);
            }

            n += targetValue;
        }

        for (int i = 0; i < list.size(); i++) {
            Collections.swap(list, i, random.nextInt(0, n));
        }
        return list;
    }

    public static List<Integer> comb(List<Integer> elementCountList) {
        return comb(elementCountList, genRandom());
    }

    public static List<Integer> comb(int n, int r, Random random) {
        if (r > n) {
            throw new IllegalArgumentException("r:" + r + " is larger than n:" + n + " !");
        }

        List<Integer> list = new ArrayList<>();
        list.add(n - r);
        list.add(r);

        return comb(list, random);
    }

    public static List<Integer> comb(int n, int r) {
        return comb(n, r, genRandom());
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
        return (int)fromNAry(String.valueOf(sT), sTNumeral);
    }
}
