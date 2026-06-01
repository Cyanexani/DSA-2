import java.util.*;

// CO3 - Linux Kernel Module Dependency Analysis using Tarjan's SCC
// Student: Aniketh Pani | Roll: 2520030184 | Section 8 | DSA-2

public class CaseStudy3_TarjanSCC {

    int V;
    List<List<Integer>> graph;

    int[] disc, low;
    boolean[] onStack;
    Deque<Integer> stack;
    int timer = 0;

    List<List<Integer>> allSCCs = new ArrayList<>();
    String[] names; // module names for display

    CaseStudy3_TarjanSCC(int v, String[] names) {
        this.V = v;
        this.names = names;
        graph = new ArrayList<>();
        for (int i = 0; i < v; i++) graph.add(new ArrayList<>());
        disc = new int[v];
        low = new int[v];
        onStack = new boolean[v];
        stack = new ArrayDeque<>();
        Arrays.fill(disc, -1);
    }

    void addEdge(int u, int v) {
        graph.get(u).add(v);
    }

    void dfs(int u) {
        disc[u] = low[u] = timer++;
        stack.push(u);
        onStack[u] = true;

        System.out.printf("  ENTER %-4s disc=%-3d low=%-3d  stack=%s%n",
                names[u], disc[u], low[u], stackNames());

        for (int v : graph.get(u)) {
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (onStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
                System.out.printf("  BACK-EDGE %s->%s  low[%s]=min(%d,%d)=%d%n",
                        names[u], names[v], names[u], low[u], disc[v], low[u]);
            }
        }

        // SCC root found
        if (low[u] == disc[u]) {
            List<Integer> scc = new ArrayList<>();
            System.out.print("  SCC FOUND (low==disc at " + names[u] + "): {");
            while (true) {
                int w = stack.pop();
                onStack[w] = false;
                scc.add(w);
                System.out.print(names[w]);
                if (w == u) break;
                System.out.print(", ");
            }
            System.out.println("}");
            allSCCs.add(scc);
        }

        System.out.printf("  RETURN %-4s low=%-3d%n", names[u], low[u]);
    }

    void findSCCs() {
        for (int i = 0; i < V; i++) {
            if (disc[i] == -1) dfs(i);
        }
    }

    String stackNames() {
        List<String> list = new ArrayList<>();
        for (int x : stack) list.add(names[x]);
        Collections.reverse(list);
        return list.toString();
    }

    void printCondensation() {
        System.out.println("\n=== Condensation DAG ===");
        System.out.println("(One node per SCC, edges between SCCs)");
        for (int i = 0; i < allSCCs.size(); i++) {
            List<Integer> scc = allSCCs.get(i);
            System.out.print("SCC" + (i+1) + " = {");
            for (int j = 0; j < scc.size(); j++) {
                System.out.print(names[scc.get(j)]);
                if (j < scc.size()-1) System.out.print(", ");
            }
            System.out.print("}  size=" + scc.size());
            if (scc.size() > 1) System.out.print("  *** REFACTORING CANDIDATE ***");
            System.out.println();
        }
    }

    void printRefactoring() {
        System.out.println("\n=== Refactoring Recommendations ===");
        for (List<Integer> scc : allSCCs) {
            if (scc.size() == 1) {
                int u = scc.get(0);
                // check self-loop
                boolean selfLoop = graph.get(u).contains(u);
                System.out.println(names[u] + " — trivial SCC" +
                        (selfLoop ? " (self-loop: remove self-dependency)" : ""));
            } else {
                System.out.print("SCC {");
                for (int i = 0; i < scc.size(); i++) {
                    System.out.print(names[scc.get(i)]);
                    if (i < scc.size()-1) System.out.print(", ");
                }
                System.out.println("} — size " + scc.size() +
                        ": mutual dependency cycle. Recommendation: extract common abstraction OR merge into single module.");
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== CO3: Linux Kernel Module Dependency — Tarjan's SCC ===\n");

        // 9 modules: m1..m9 (0-indexed internally)
        String[] names = {"m1","m2","m3","m4","m5","m6","m7","m8","m9"};
        CaseStudy3_TarjanSCC g = new CaseStudy3_TarjanSCC(9, names);

        // Graph edges (0-indexed)
        // m1->m2, m2->m3, m3->m1 (cycle: SCC1)
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 0);
        // m3->m4
        g.addEdge(2, 3);
        // m4->m5, m5->m4 (cycle: SCC2)
        g.addEdge(3, 4);
        g.addEdge(4, 3);
        // m4->m6
        g.addEdge(3, 5);
        // m6->m7, m7->m8, m8->m6 (cycle: SCC3)
        g.addEdge(5, 6);
        g.addEdge(6, 7);
        g.addEdge(7, 5);
        // m8->m9, m9->m9 (self-loop)
        g.addEdge(7, 8);
        g.addEdge(8, 8);

        System.out.println("Graph (V=9, E=12):");
        for (int i = 0; i < 9; i++) {
            System.out.print("  " + names[i] + " -> ");
            for (int v : g.graph.get(i)) System.out.print(names[v] + " ");
            System.out.println();
        }

        System.out.println("\n--- DFS Trace (Tarjan's Algorithm) ---");
        g.findSCCs();

        System.out.println("\n=== Final SCCs ===");
        int idx = 1;
        for (List<Integer> scc : g.allSCCs) {
            System.out.print("SCC" + idx++ + ": {");
            for (int i = 0; i < scc.size(); i++) {
                System.out.print(names[scc.get(i)]);
                if (i < scc.size()-1) System.out.print(", ");
            }
            System.out.println("}");
        }

        g.printCondensation();
        g.printRefactoring();

        System.out.println("\n=== Complexity ===");
        System.out.println("Time:  O(V + E) = O(9 + 12) = O(21)");
        System.out.println("Space: O(V) for disc[], low[], onStack[], stack");
        System.out.println("vs Kosaraju: same O(V+E) but Tarjan uses 1 DFS pass instead of 2");
        System.out.println("Condensation DAG load order: SCC{m1,m2,m3} -> SCC{m4,m5} -> SCC{m6,m7,m8} -> SCC{m9}");
    }
}
