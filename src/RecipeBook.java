import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Menyimpan keempat graph resep (Bab II laporan): Pasta, Steak, Chicken Soup, Fried Rice.
 * Vertex, durasi, dan edge mengikuti Tabel 2.1 sampai 2.8.
 */
public final class RecipeBook {
    private static final Map<String, RecipeGraph> RECIPES = new LinkedHashMap<>();
    private static final Map<String, String> MENU_TO_RECIPE = new LinkedHashMap<>();

    static {
        buildPasta();
        buildSteak();
        buildChickenSoup();
        buildFriedRice();
    }

    private RecipeBook() {
    }

    public static RecipeGraph get(String recipeId) {
        return RECIPES.get(recipeId);
    }

    public static RecipeGraph getByMenu(String menuName) {
        String id = MENU_TO_RECIPE.get(menuName);
        return id == null ? null : RECIPES.get(id);
    }

    public static Collection<RecipeGraph> getAll() {
        return RECIPES.values();
    }

    private static void register(RecipeGraph graph) {
        graph.topologicalSort(); // validasi: graph harus DAG, bila tidak program berhenti saat dimuat
        RECIPES.put(graph.getRecipeId(), graph);
        MENU_TO_RECIPE.put(graph.getMenuName(), graph.getRecipeId());
    }

    private static void buildPasta() {
        RecipeGraph g = new RecipeGraph("R-PASTA", "Pasta");
        g.addVertex(new RecipeStep("P1", "Prepare Ingredients", 1));
        g.addVertex(new RecipeStep("P2", "Boil Pasta", 2));
        g.addVertex(new RecipeStep("P3", "Prepare Sauce", 2));
        g.addVertex(new RecipeStep("P4", "Combine Pasta and Sauce", 1));
        g.addVertex(new RecipeStep("P5", "Plating", 1));
        g.addEdge("P1", "P2");
        g.addEdge("P1", "P3");
        g.addEdge("P2", "P4");
        g.addEdge("P3", "P4");
        g.addEdge("P4", "P5");
        register(g);
    }

    private static void buildSteak() {
        RecipeGraph g = new RecipeGraph("R-STEAK", "Steak");
        g.addVertex(new RecipeStep("S1", "Prepare Ingredients", 1));
        g.addVertex(new RecipeStep("S2", "Season Steak", 1));
        g.addVertex(new RecipeStep("S3", "Prepare Side Dish", 2));
        g.addVertex(new RecipeStep("S4", "Grill Steak", 5));
        g.addVertex(new RecipeStep("S5", "Plate Steak and Side Dish", 1));
        g.addVertex(new RecipeStep("S6", "Final Serving", 1));
        g.addEdge("S1", "S2");
        g.addEdge("S1", "S3");
        g.addEdge("S2", "S4");
        g.addEdge("S4", "S5");
        g.addEdge("S3", "S5");
        g.addEdge("S5", "S6");
        register(g);
    }

    private static void buildChickenSoup() {
        RecipeGraph g = new RecipeGraph("R-CHICKEN-SOUP", "Chicken Soup");
        g.addVertex(new RecipeStep("C1", "Prepare Ingredients", 1));
        g.addVertex(new RecipeStep("C2", "Cut Vegetables", 1));
        g.addVertex(new RecipeStep("C3", "Prepare Chicken", 1));
        g.addVertex(new RecipeStep("C4", "Boil Broth", 2));
        g.addVertex(new RecipeStep("C5", "Add Chicken and Vegetables", 1));
        g.addVertex(new RecipeStep("C6", "Simmer Soup", 1));
        g.addVertex(new RecipeStep("C7", "Plating", 1));
        g.addEdge("C1", "C2");
        g.addEdge("C1", "C3");
        g.addEdge("C1", "C4");
        g.addEdge("C2", "C5");
        g.addEdge("C3", "C5");
        g.addEdge("C4", "C5");
        g.addEdge("C5", "C6");
        g.addEdge("C6", "C7");
        register(g);
    }

    private static void buildFriedRice() {
        RecipeGraph g = new RecipeGraph("R-FRIED-RICE", "Fried Rice");
        g.addVertex(new RecipeStep("F1", "Prepare Ingredients", 1));
        g.addVertex(new RecipeStep("F2", "Prepare Seasonings", 1));
        g.addVertex(new RecipeStep("F3", "Cook Rice", 1));
        g.addVertex(new RecipeStep("F4", "Stir-Fry Ingredients", 1));
        g.addVertex(new RecipeStep("F5", "Combine Rice and Stir-Fried Ingredients", 1));
        g.addVertex(new RecipeStep("F6", "Plating", 1));
        g.addEdge("F1", "F2");
        g.addEdge("F1", "F3");
        g.addEdge("F2", "F4");
        g.addEdge("F4", "F5");
        g.addEdge("F3", "F5");
        g.addEdge("F5", "F6");
        register(g);
    }
}
