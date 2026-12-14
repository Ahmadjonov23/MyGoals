package uz.mimigoals;

/** Yutuqlar ro'yxati va ochilish shartlari. */
final class Achievements {
    static final String[] ICONS = {"🌟", "🏆", "👑", "✅", "💎", "🍅", "📖", "🔥", "🌿"};
    /** Guruh: 0 maqsad, 1 vazifa, 2 fokus, 3 seriya. */
    static final int[] GROUPS = {0, 0, 0, 1, 1, 2, 2, 3, 3};

    private Achievements() {
    }

    static boolean unlocked(Store s, int i) {
        switch (i) {
            case 0:
                return !s.goals().isEmpty() || s.completedGoals() > 0;
            case 1:
                return s.completedGoals() >= 1;
            case 2:
                return s.completedGoals() >= 5;
            case 3:
                return s.tasksDone() >= 5;
            case 4:
                return s.tasksDone() >= 25;
            case 5:
                return s.focusTotal() >= 1;
            case 6:
                return s.focusTotal() >= 10;
            case 7:
                return s.streak() >= 3;
            case 8:
                return s.streak() >= 7;
            default:
                return false;
        }
    }

    static int unlockedCount(Store s) {
        int n = 0;
        for (int i = 0; i < ICONS.length; i++) {
            if (unlocked(s, i)) {
                n++;
            }
        }
        return n;
    }
}
