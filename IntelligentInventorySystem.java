import java.util.*;

// ================= PRODUCT CLASS =================
class Product {
    String name;
    int stock;
    int salesHistory[];

    Product(String name, int stock, int[] salesHistory) {
        this.name = name;
        this.stock = stock;
        this.salesHistory = salesHistory;
    }
}

// ================= INVENTORY MANAGER =================
class InventoryManager {
    HashMap<String, Product> inventory = new HashMap<>();
    PriorityQueue<Product> lowStockQueue = new PriorityQueue<>((a, b) -> a.stock - b.stock);

    void addProduct(Product p) {
        inventory.put(p.name, p);
        lowStockQueue.add(p);
    }

    void updateStock(String name, int qty) {
        Product p = inventory.get(name);
        if (p != null) {
            p.stock += qty;
            lowStockQueue.remove(p);
            lowStockQueue.add(p);
        }
    }

    void sellProduct(String name, int qty) {
        Product p = inventory.get(name);
        if (p != null && p.stock >= qty) {
            p.stock -= qty;
            lowStockQueue.remove(p);
            lowStockQueue.add(p);
            System.out.println(qty + " units of " + name + " sold.");
        } else {
            System.out.println("Not enough stock for " + name);
        }
    }

    void showLowStock() {
        System.out.println("Low Stock Products:");
        for (Product p : lowStockQueue) {
            if (p.stock < 10) {
                System.out.println(p.name + " - " + p.stock + " units");
            }
        }
    }
}

// ================= GRAPH FOR DELIVERY =================
class Graph {
    private final Map<String, List<Node>> adjList = new HashMap<>();

    static class Node {
        String city;
        int distance;
        Node(String city, int distance) {
            this.city = city;
            this.distance = distance;
        }
    }

    void addEdge(String src, String dest, int dist) {
        adjList.putIfAbsent(src, new ArrayList<>());
        adjList.putIfAbsent(dest, new ArrayList<>());
        adjList.get(src).add(new Node(dest, dist));
        adjList.get(dest).add(new Node(src, dist)); // Undirected
    }

    void shortestPath(String src) {
        Map<String, Integer> dist = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a.distance));

        for (String city : adjList.keySet()) {
            dist.put(city, Integer.MAX_VALUE);
        }
        dist.put(src, 0);
        pq.add(new Node(src, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            for (Node neighbor : adjList.get(current.city)) {
                int newDist = dist.get(current.city) + neighbor.distance;
                if (newDist < dist.get(neighbor.city)) {
                    dist.put(neighbor.city, newDist);
                    pq.add(new Node(neighbor.city, newDist));
                }
            }
        }

        System.out.println("Shortest distances from " + src + ":");
        for (Map.Entry<String, Integer> entry : dist.entrySet()) {
            System.out.println(entry.getKey() + " - " + entry.getValue() + " km");
        }
    }
}

// ================= TRIE FOR PRODUCT SEARCH =================
class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    boolean isEndOfWord;
}

class Trie {
    TrieNode root = new TrieNode();

    void insert(String word) {
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.isEndOfWord = true;
    }

    void searchPrefix(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) {
                System.out.println("No suggestions.");
                return;
            }
        }
        System.out.println("Suggestions for '" + prefix + "':");
        dfs(node, prefix);
    }

    void dfs(TrieNode node, String word) {
        if (node.isEndOfWord) {
            System.out.println(word);
        }
        for (char c : node.children.keySet()) {
            dfs(node.children.get(c), word + c);
        }
    }
}

// ================= DEMAND FORECASTING =================
class DemandForecast {
    int forecastNextMonth(int[] sales, int window) {
        if (sales.length < window) return 0;
        int sum = 0;
        for (int i = sales.length - window; i < sales.length; i++) {
            sum += sales[i];
        }
        return sum / window;
    }
}

// ================= MAIN PROGRAM =================
public class IntelligentInventorySystem {
    public static void main(String[] args) {
        InventoryManager inv = new InventoryManager();
        DemandForecast df = new DemandForecast();
        Trie productTrie = new Trie();
        Graph deliveryGraph = new Graph();

        // Sample Products
        inv.addProduct(new Product("Honey", 15, new int[]{12, 14, 16, 20}));
        inv.addProduct(new Product("Chyawanprash", 8, new int[]{5, 6, 7, 10}));
        inv.addProduct(new Product("AmlaJuice", 20, new int[]{8, 9, 12, 15}));

        productTrie.insert("Honey");
        productTrie.insert("Chyawanprash");
        productTrie.insert("AmlaJuice");

        // Inventory operations
        inv.sellProduct("Honey", 5);
        inv.showLowStock();

        // Forecasting
        int forecast = df.forecastNextMonth(new int[]{5, 6, 7, 10}, 3);
        System.out.println("Forecast for next month: " + forecast + " units");

        // Search
        productTrie.searchPrefix("Ch");

        // Graph for delivery
        deliveryGraph.addEdge("Factory", "Delhi", 200);
        deliveryGraph.addEdge("Factory", "Lucknow", 500);
        deliveryGraph.addEdge("Delhi", "Lucknow", 300);
        deliveryGraph.shortestPath("Factory");
    }
}
