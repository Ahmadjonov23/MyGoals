package uz.mimigoals;

/** Toast va Snackbar ko'rsata oladigan oyna. */
interface Host {
    void toast(String text);

    void snack(String text);

    void snack(String text, String action, Runnable onAction);
}
