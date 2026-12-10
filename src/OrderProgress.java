import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Status memasak satu pesanan: himpunan tahapan selesai (completed) dan in-degree yang
 * berjalan. Dibuat satu per pesanan agar pengerjaan satu pesanan tidak memengaruhi
 * pesanan lainnya, sedangkan RecipeGraph tetap berupa template.
 */
public class OrderProgress {
    private final RecipeGraph graph;
    private final Set<String> completed = new LinkedHashSet<>();
    private final Map<String, Integer> inDegree;

    public OrderProgress(RecipeGraph graph) {
        this.graph = graph;
        this.inDegree = graph.copyInDegree(); // hitung in-degree awal
    }

    public List<String> getAvailableSteps() {
        return graph.getAvailableSteps(inDegree, completed);
    }

    /** Validasi pilihan pemain berdasarkan prinsip Topological Sort: in-degree 0 dan belum selesai. */
    public boolean isAvailable(String stepId) {
        Integer degree = inDegree.get(stepId);
        return degree != null && degree == 0 && !completed.contains(stepId);
    }

    /** Menandai tahapan selesai lalu mengurangi in-degree semua tahapan penerus. */
    public void complete(String stepId) {
        completed.add(stepId);
        for (String next : graph.getNext(stepId)) {
            inDegree.put(next, inDegree.get(next) - 1);
        }
    }

    public boolean isCompleted(String stepId) { return completed.contains(stepId); }
    public boolean isAllCompleted() { return completed.size() == graph.getStepCount(); }
    public int getCompletedCount() { return completed.size(); }
    public Set<String> getCompleted() { return Collections.unmodifiableSet(completed); }
    public RecipeGraph getGraph() { return graph; }
}
