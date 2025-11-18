package application; // Package for app classes

import databasePart1.DatabaseHelper; // DB helper access
import javafx.application.Platform; // Run later on UI thread
import javafx.geometry.Insets; // Padding/margins
import javafx.geometry.Pos; // Alignment enums
import javafx.scene.Node; // Generic UI node
import javafx.scene.control.Label; // Text label
import javafx.scene.control.TitledPane; // Collapsible section
import javafx.scene.control.TextField; // Title input field
import javafx.scene.input.MouseButton; // Mouse button detection
import javafx.scene.layout.HBox; // Horizontal layout
import javafx.scene.layout.Priority; // Grow priorities
import javafx.scene.layout.Region; // Spacer
import javafx.scene.layout.VBox; // Vertical layout
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Locale; // Locale for casefold

/**
 * SimilarThreadsPane shows live "Similar Threads" under the Ask page title field.  // Class purpose (1)
 * It searches previous posts by title/body, highlights matches in yellow, and opens a post on double-click. // Class purpose (2)
 */
public class SimilarThreadsPane { // Widget class

    private final DatabaseHelper databaseHelper; // DB source for search
    private final Session current; // Current user/session

    private final VBox listBox = new VBox(8); // Results container with 8px spacing
    private final TitledPane container; // Collapsible wrapper titled "Similar Threads"
    private final ExecutorService bg = Executors.newSingleThreadExecutor();
    // Optional: limit items rendered to keep UI responsive with single-char queries
    private int maxItems = 30; // Max items shown; set Integer.MAX_VALUE for no cap

    /**
     * Constructs the pane and basic UI container. // What: ctor builds container
     * Keeps the panel hidden until there’s at least one character in the title box. // Behavior: hidden by default
     */
    public SimilarThreadsPane(DatabaseHelper databaseHelper, Session current) { // ctor with deps
        this.databaseHelper = databaseHelper; // Save DB ref
        this.current = current; // Save session ref

        listBox.setFillWidth(true); // Children take full width
        listBox.setPadding(new Insets(8)); // Inner padding

        container = new TitledPane("Similar Threads", listBox); // Title + content
        container.setExpanded(true); // Start expanded
        container.setCollapsible(true); // Allow collapse
        container.setPadding(new Insets(8, 0, 0, 0)); // Top gap from title field

        container.setVisible(false); // Hidden until query exists
        container.setManaged(false); // Don’t occupy layout space when hidden
    }

    /**
     * Returns the root node so callers can add it to their layout. // What: expose UI node
     * Place this directly under the Title field in AskAQuestionPage. // How: where to insert
     */
    public Node getNode() { return container; } // Simple getter

    /**
     * Wires the pane to a title TextField to trigger search on each keystroke. // What: bind to title field
     * Also performs an initial refresh in case text was prefilled. // Behavior: initial check
     */
    public void bindTo(TextField titleField) {
        titleField.textProperty().addListener((obs, oldV, newV) -> refresh(newV));
        Platform.runLater(() -> refresh(titleField.getText()));
    }


    /**
     * Runs a search and renders results with yellow highlights. // What: search + render
     * Hides the panel if the query is empty; shows it for 1+ characters. // Behavior: show/hide
     */
    private void refresh(String query) {
        String q = (query == null) ? "" : query.trim();

        if (q.isEmpty()) {
            Platform.runLater(() -> {
                listBox.getChildren().clear();
                container.setExpanded(false);    // collapse
                container.setVisible(false);     // hide
                container.setManaged(false);     // remove from layout
            });
            return;
        }

        // Run DB lookup OFF the FX thread
        bg.submit(() -> {
            java.util.List<StudentHomePage.RelatedRow> rows = java.util.Collections.emptyList();
            try {
                rows = databaseHelper.searchRelatedQuestions(q);
            } catch (Exception e) {
                e.printStackTrace();
            }
            final java.util.List<StudentHomePage.RelatedRow> results = rows; // effectively final
            System.out.println("[SimilarThreads] results=" + results.size());  // <— debug line

            Platform.runLater(() -> {
                listBox.getChildren().clear();
                if (results.isEmpty()) {
                    Label none = new Label("No similar threads");
                    none.setStyle("-fx-text-fill:#777;");
                    listBox.getChildren().add(none);

                    container.setText("Similar Threads");
                    container.setExpanded(true);  
                } else {
                    int count = 0;
                    for (StudentHomePage.RelatedRow row : results) {
                        listBox.getChildren().add(renderRow(row, q));
                        if (++count >= maxItems) break;
                    }
                    container.setText("Similar Threads (" + results.size() + ")");
                    container.setExpanded(true);    // open when we have matches
                }
                container.setVisible(true);
                container.setManaged(true);
            });
        });
    }
    /**
     * Null-safe string helper to avoid NPEs when rendering. // What: safe string
     * Returns empty string for null input. // Behavior: normalize null
     */
    private static String safe(String s) { return s == null ? "" : s; } // Null → ""
    private static String timeAgo(long epochMs) {
        if (epochMs <= 0) return "just now";
        long seconds = Math.max(1, (System.currentTimeMillis() - epochMs) / 1000);
        if (seconds < 60)  return seconds + "s ago";
        long mins = seconds / 60;
        if (mins < 60)     return mins + "m ago";
        long hours = mins / 60;
        if (hours < 24)    return hours + "h ago";
        long days = hours / 24;
        if (days < 30)     return days + "d ago";
        long months = days / 30;
        if (months < 12)   return months + "mo ago";
        long years = months / 12;
        return years + "y ago";
    }
    /**
     * Builds one result card with highlighted title/preview and dbl-click to open. // What: row renderer
     * Uses ViewQuestionPage to show the selected thread in a new window. // Behavior: open on double-click
     */
    private VBox renderRow(StudentHomePage.RelatedRow row, String query) {
        VBox card = new VBox(3);
        card.setPadding(new Insets(8));
        card.setStyle("-fx-background-color:#ffffff;-fx-background-radius:10;"
                + "-fx-effect:dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0.2, 0, 1);");

        // Title with highlights
        HBox titleLine = buildHighlightedLine(safe(row.title), query, true);

        // NEW: subtitle "by author • 3h ago"
        String author = (row.author == null || row.author.isBlank()) ? "unknown" : row.author;
        String ago    = timeAgo(row.createdAtEpoch);
        Label meta = new Label("by " + author + " \u2022 " + ago); // \u2022 = •
        meta.setStyle("-fx-text-fill:#666; -fx-font-size: 11px;");

        // Preview line (still highlighted)
        HBox previewLine = buildHighlightedLine(safe(row.preview), query, false);
        previewLine.setStyle("-fx-opacity:0.85;");

        card.getChildren().addAll(titleLine, meta, previewLine);

        card.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                try { new ViewQuestionPage(databaseHelper, current, row.id, databaseHelper.ifResolved(row.id)).show(new javafx.stage.Stage()); }
                catch (Throwable ignored) {}
            }
        });
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color:#ffffff;-fx-background-radius:10;"
                + "-fx-effect:dropshadow(gaussian, rgba(0,0,0,0.12), 10, 0.25, 0, 2);"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color:#ffffff;-fx-background-radius:10;"
                + "-fx-effect:dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0.2, 0, 1);"));

        return card;
    }

    /**
     * Splits text into normal + highlighted segments matching the query. // What: highlight builder
     * Returns an HBox of Labels so we can style matched spans with yellow. // Output: inline segments
     */
    private HBox buildHighlightedLine(String text, String query, boolean bold) { // Build line
        HBox line = new HBox(2); // Horizontal segments with gap
        line.setAlignment(Pos.CENTER_LEFT); // Left align
        line.setFillHeight(true); // Match height

        if (text == null || text.isEmpty() || query == null || query.isEmpty()) { // Nothing to highlight
            line.getChildren().add(makeLabel(text, bold, false)); // Single plain label
            return line; // Done
        }

        String src = text; // Original text
        String qLower = query.toLowerCase(Locale.ROOT); // Query lowercase
        String sLower = src.toLowerCase(Locale.ROOT); // Text lowercase

        int i = 0; // Cursor
        while (i < src.length()) { // Walk string
            int idx = sLower.indexOf(qLower, i); // Next match
            if (idx < 0) { // No more matches
                line.getChildren().add(makeLabel(src.substring(i), bold, false)); // Tail segment
                break; // Exit
            }
            if (idx > i) { // Leading non-match
                line.getChildren().add(makeLabel(src.substring(i, idx), bold, false)); // Add plain segment
            }
            line.getChildren().add(makeLabel(src.substring(idx, idx + qLower.length()), bold, true)); // Add highlighted segment
            i = idx + qLower.length(); // Advance cursor
        }
        return line; // Return assembled line
    }

    /**
     * Creates a tiny label; when highlight=true it adds a yellow background. // What: segment label
     * Bold toggles font-weight for title rows. // Style: bold support
     */
    private Label makeLabel(String s, boolean bold, boolean highlight) { // Label factory
        Label L = new Label(s == null ? "" : s); // Safely handle null
        StringBuilder css = new StringBuilder(); // Inline style builder
        if (bold) css.append("-fx-font-weight: bold;"); // Optional bold
        if (highlight) css.append("-fx-background-color: yellow; -fx-padding: 0 2 0 2;"); // Yellow bg
        L.setStyle(css.toString()); // Apply styles
        return L; // Return label
    }

   

}

