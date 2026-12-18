package tetris.game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HighScores {

    public record Entry(int score, int lines, int level) {
    }

    private static final int MAX_ENTRIES = 5;

    private final Path file;
    private final List<Entry> entries = new ArrayList<>();

    public HighScores() {
        file = Path.of(System.getProperty("user.home"), ".tetris-opengl", "highscores.txt");
        load();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] parts = line.trim().split(";");
                if (parts.length == 3) {
                    entries.add(new Entry(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2])));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("A rekordlista nem olvasható: " + e.getMessage());
            entries.clear();
        }
        sortAndTrim();
    }

    private void sortAndTrim() {
        entries.sort((a, b) -> Integer.compare(b.score(), a.score()));
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }

    public int submit(int score, int lines, int level) {
        if (score <= 0) {
            return -1;
        }
        Entry entry = new Entry(score, lines, level);
        entries.add(entry);
        sortAndTrim();
        int rank = entries.indexOf(entry);
        if (rank >= 0) {
            save();
        }
        return rank;
    }

    private void save() {
        List<String> output = new ArrayList<>();
        for (Entry entry : entries) {
            output.add(entry.score() + ";" + entry.lines() + ";" + entry.level());
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, output, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("A rekordlista nem menthető: " + e.getMessage());
        }
    }

    public List<Entry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public int best() {
        return entries.isEmpty() ? 0 : entries.get(0).score();
    }
}
