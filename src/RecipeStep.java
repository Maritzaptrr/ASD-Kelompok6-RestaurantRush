/**
 * Satu vertex pada graph resep: tahapan memasak (Tabel 2.9 laporan).
 */
public class RecipeStep {
    private final String stepId;
    private final String stepName;
    private final int duration;

    public RecipeStep(String stepId, String stepName, int duration) {
        this.stepId = stepId;
        this.stepName = stepName;
        this.duration = duration;
    }

    public String getStepId() { return stepId; }
    public String getStepName() { return stepName; }
    public int getDuration() { return duration; }
}
