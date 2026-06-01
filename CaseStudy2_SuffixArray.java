import java.util.*;

// CO2 - BLAST-style Genome Search using Suffix Array
// Student: Aniketh Pani | Roll: 2520030184 | Section 8 | DSA-2

public class CaseStudy2_SuffixArray {

    // Build suffix array using naive O(n^2 log n) sort (fine for small inputs)
    static int[] buildSA(String s) {
        int n = s.length();
        Integer[] sa = new Integer[n];
        for (int i = 0; i < n; i++) sa[i] = i;
        Arrays.sort(sa, (a, b) -> s.substring(a).compareTo(s.substring(b)));
        return Arrays.stream(sa).mapToInt(Integer::intValue).toArray();
    }

    // Lower bound: first index in sa where suffix starts with pattern p
    static int lowerBound(String s, int[] sa, String p) {
        int lo = 0, hi = sa.length;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            String suffix = s.substring(sa[mid]);
            String prefix = suffix.length() >= p.length()
                    ? suffix.substring(0, p.length()) : suffix;
            if (prefix.compareTo(p) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // Upper bound: first index in sa where suffix no longer starts with pattern p
    static int upperBound(String s, int[] sa, String p) {
        int lo = 0, hi = sa.length;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            String suffix = s.substring(sa[mid]);
            String prefix = suffix.length() >= p.length()
                    ? suffix.substring(0, p.length()) : suffix;
            if (prefix.compareTo(p) <= 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // Find all positions where pattern p occurs in s using suffix array
    static List<Integer> findAllOccurrences(String s, int[] sa, String p) {
        int lo = lowerBound(s, sa, p);
        int hi = upperBound(s, sa, p);
        List<Integer> result = new ArrayList<>();
        for (int i = lo; i < hi; i++) result.add(sa[i]);
        Collections.sort(result);
        return result;
    }

    static void printSuffixArray(String s, int[] sa) {
        System.out.println("\nSuffix Array for S = \"" + s + "\":");
        System.out.printf("%-8s %-12s %s%n", "sa[i]", "Start Pos", "Suffix");
        System.out.println("─".repeat(45));
        for (int i = 0; i < sa.length; i++) {
            System.out.printf("sa[%d]    %-12d %s%n", i, sa[i], s.substring(sa[i]));
        }
    }

    public static void main(String[] args) {
        System.out.println("=== CO2: BLAST-style Genome Search — Suffix Array ===\n");

        // Case study reference string
        String s = "banana$";
        int[] sa = buildSA(s);

        printSuffixArray(s, sa);

        System.out.println("\nsa[] = " + Arrays.toString(sa));

        // Verify BST property (consecutive suffixes in lex order)
        System.out.println("\nVerification (consecutive suffixes in lex order):");
        boolean valid = true;
        for (int i = 0; i < sa.length - 1; i++) {
            if (s.substring(sa[i]).compareTo(s.substring(sa[i+1])) > 0) {
                valid = false;
                System.out.println("FAIL at index " + i);
            }
        }
        System.out.println(valid ? "PASS — all suffixes in lexicographic order" : "FAIL");

        // Pattern query
        String p = "an";
        System.out.println("\n--- Pattern Query: P = \"" + p + "\" ---");
        int lo = lowerBound(s, sa, p);
        int hi = upperBound(s, sa, p);
        System.out.println("lower_bound = " + lo + " (sa[" + lo + "]=" + sa[lo] + ")");
        System.out.println("upper_bound = " + hi);
        System.out.println("Matching sa indices: [" + lo + ", " + hi + ")");

        List<Integer> matches = findAllOccurrences(s, sa, p);
        System.out.println("Positions in S where \"" + p + "\" occurs: " + matches);
        for (int pos : matches) {
            System.out.println("  S[" + pos + "..] = \"" + s.substring(pos) + "\"  ✓ starts with \"" + p + "\"");
        }

        // Larger demo
        System.out.println("\n--- Extended Demo on longer sequence ---");
        String genome = "acgtacgttacgt$";
        int[] sa2 = buildSA(genome);
        String motif = "acgt";
        List<Integer> hits = findAllOccurrences(genome, sa2, motif);
        System.out.println("Reference: \"" + genome + "\"");
        System.out.println("Motif: \"" + motif + "\" => positions: " + hits);

        System.out.println("\n=== Complexity ===");
        System.out.println("buildSA (naive):     O(n^2 log n)  [SA-IS: O(n)]");
        System.out.println("findAllOccurrences:  O(|P| log n)");
        System.out.println("Memory (3Gbp genome): ~12-15 GB with SA-IS");
        System.out.println("vs FM-index: O(|P|) query, ~4.5 GB — used in BWA-MEM, Bowtie2");
    }
}
