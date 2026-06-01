import java.util.Random;

// CO1 - CloudWatch Log Eviction using Treap (Probabilistic Balanced BST)
// Student: Aniketh Pani | Roll: 2520030184 | Section 8 | DSA-2

class TreapNode {
    int key, priority;
    TreapNode left, right;

    TreapNode(int key) {
        this.key = key;
        this.priority = new Random().nextInt(100);
    }

    // Used for named key treap (CloudWatch stream-id simulation)
    TreapNode(int key, int priority) {
        this.key = key;
        this.priority = priority;
    }
}

public class CaseStudy1_Treap {

    static TreapNode root;

    // Split tree into two: keys <= key go to left, keys > key go to right
    static TreapNode[] split(TreapNode t, int key) {
        if (t == null) return new TreapNode[]{null, null};
        if (t.key <= key) {
            TreapNode[] r = split(t.right, key);
            t.right = r[0];
            return new TreapNode[]{t, r[1]};
        } else {
            TreapNode[] l = split(t.left, key);
            t.left = l[1];
            return new TreapNode[]{l[0], t};
        }
    }

    // Merge two treaps (all keys in l < all keys in r)
    static TreapNode merge(TreapNode l, TreapNode r) {
        if (l == null) return r;
        if (r == null) return l;
        if (l.priority >= r.priority) {
            l.right = merge(l.right, r);
            return l;
        } else {
            r.left = merge(l, r.left);
            return r;
        }
    }

    static TreapNode insert(TreapNode root, int key, int priority) {
        TreapNode n = new TreapNode(key, priority);
        TreapNode[] parts = split(root, key - 1);
        return merge(merge(parts[0], n), parts[1]);
    }

    static TreapNode delete(TreapNode root, int key) {
        TreapNode[] left = split(root, key - 1);
        TreapNode[] right = split(left[1], key);
        return merge(left[0], right[1]); // drop right[0] which contains exactly key
    }

    // Evict = remove root (highest priority)
    static TreapNode evict(TreapNode root) {
        if (root == null) return null;
        System.out.println("Evicting stream-id: " + root.key + " (priority=" + root.priority + ")");
        return merge(root.left, root.right);
    }

    static void inorder(TreapNode node) {
        if (node == null) return;
        inorder(node.left);
        System.out.print("(key=" + node.key + ", pri=" + node.priority + ") ");
        inorder(node.right);
    }

    static void printTree(TreapNode node, String prefix, boolean isLeft) {
        if (node == null) return;
        System.out.println(prefix + (isLeft ? "├── " : "└── ") +
                "key=" + node.key + " pri=" + node.priority);
        printTree(node.left,  prefix + (isLeft ? "│   " : "    "), true);
        printTree(node.right, prefix + (isLeft ? "│   " : "    "), false);
    }

    public static void main(String[] args) {
        System.out.println("=== CO1: CloudWatch Log Eviction — Treap ===\n");

        // Insertion sequence from case study:
        // (F=6,7), (B=2,3), (J=10,9), (A=1,1), (D=4,5), (CH=3,4), (L=12,8), (C=3,2)
        // Using integer keys for simplicity (alphabetical mapping)
        int[][] pairs = {
            {6, 7},   // F, 7
            {2, 3},   // B, 3
            {10, 9},  // J, 9
            {1, 1},   // A, 1
            {4, 5},   // D, 5
            {35, 4},  // CH, 4  (35 > D=4, < J=10 not possible; treating CH > C > B)
            {12, 8},  // L, 8
            {3, 2},   // C, 2
        };

        String[] labels = {"F(6,7)", "B(2,3)", "J(10,9)", "A(1,1)",
                           "D(4,5)", "CH(35,4)", "L(12,8)", "C(3,2)"};

        TreapNode treap = null;
        for (int i = 0; i < pairs.length; i++) {
            treap = insert(treap, pairs[i][0], pairs[i][1]);
            System.out.println("After inserting " + labels[i] + ":");
            printTree(treap, "", false);
            System.out.println();
        }

        System.out.println("Final Inorder (BST property check — ascending keys):");
        inorder(treap);
        System.out.println();
        System.out.println("Root (highest priority = eviction candidate): key=" +
                treap.key + " priority=" + treap.priority);

        System.out.println("\n--- Simulating Eviction ---");
        treap = evict(treap);
        System.out.println("Tree after eviction:");
        printTree(treap, "", false);

        System.out.println("\n=== Performance ===");
        System.out.println("Insert:  O(log n) expected");
        System.out.println("Delete:  O(log n) expected");
        System.out.println("Search:  O(log n) expected");
        System.out.println("Evict (remove root): O(log n)");
        System.out.println("Expected height: ~1.4 log n");
        System.out.println("Fairness: random priority => equal eviction probability per entry");
    }
}
