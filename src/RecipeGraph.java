import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Recipe Management: Directed Acyclic Graph (DAG) dengan adjacency list.
 * Satu objek RecipeGraph adalah template resep yang tidak berubah selama permainan.
 * Status penyelesaian dan in-degree yang berjalan disimpan terpisah per pesanan
 * pada class OrderProgress, sehingga satu pesanan tidak memengaruhi pesanan lain.
 */
public class RecipeGraph {
    private final String recipeId;
    private final String menuName;
    private final Map<String, RecipeStep> steps = new LinkedHashMap<>();
    private final Map<String, List<String>> adjacencyList = new LinkedHashMap<>();
    private final Map<String, Integer> inDegree = new LinkedHashMap<>();

    public RecipeGraph(String recipeId, String menuName) {
        this.recipeId = recipeId;
        this.menuName = menuName;
    }

    public void addVertex(RecipeStep step) {
        steps.put(step.getStepId(), step);
        adjacencyList.put(step.getStepId(), new ArrayList<>());
        inDegree.put(step.getStepId(), 0);
    }

    /** Edge from -> to: tahapan "to" baru bisa dikerjakan setelah "from" selesai. */
    public void addEdge(String from, String to) {
        if (!steps.containsKey(from) || !steps.containsKey(to)) {
            throw new IllegalArgumentException("Vertex tidak dikenal pada edge " + from + " -> " + to);
        }
        adjacencyList.get(from).add(to);
        inDegree.put(to, inDegree.get(to) + 1);
    }

    /**
     * Topological Sort (algoritma Kahn). Mengembalikan satu urutan pengerjaan yang valid.
     * Melempar IllegalStateException bila graph ternyata mengandung siklus.
     */
    public List<String> topologicalSort() {
        Map<String, Integer> degree = copyInDegree();
        Deque<String> queue = new ArrayDeque<>();
        for (String id : steps.keySet()) {
            if (degree.get(id) == 0) {
                queue.add(id);
            }
        }
        List<String> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            order.add(current);
            for (String next : adjacencyList.get(current)) {
                int remaining = degree.get(next) - 1;
                degree.put(next, remaining);
                if (remaining == 0) {
                    queue.add(next);
                }
            }
        }
        if (order.size() != steps.size()) {
            throw new IllegalStateException("Graph resep " + recipeId + " mengandung siklus.");
        }
        return order;
    }

    /**
     * Tahapan yang boleh dikerjakan sekarang: in-degree 0 dan belum selesai.
     * Urutan hasil mengikuti urutan vertex ditambahkan.
     */
    public List<String> getAvailableSteps(Map<String, Integer> currentInDegree, Set<String> completed) {
        List<String> available = new ArrayList<>();
        for (String id : steps.keySet()) {
            if (currentInDegree.get(id) == 0 && !completed.contains(id)) {
                available.add(id);
            }
        }
        return available;
    }

    public int getTotalDuration() {
        int total = 0;
        for (RecipeStep step : steps.values()) {
            total += step.getDuration();
        }
        return total;
    }

    public Map<String, Integer> copyInDegree() { return new LinkedHashMap<>(inDegree); }
    public RecipeStep getStep(String stepId) { return steps.get(stepId); }
    public Collection<RecipeStep> getSteps() { return Collections.unmodifiableCollection(steps.values()); }
    public List<String> getNext(String stepId) { return Collections.unmodifiableList(adjacencyList.get(stepId)); }
    public int getStepCount() { return steps.size(); }
    public String getRecipeId() { return recipeId; }
    public String getMenuName() { return menuName; }
}
