package com.pmdeveloper.aquazen;

import com.pmdeveloper.aquazen.PuzzleModels.GameState;
import com.pmdeveloper.aquazen.PuzzleModels.MoveRecord;
import com.pmdeveloper.aquazen.PuzzleModels.Tube;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pure-Java deterministic solvable liquid sort puzzle generator, pour rules, undo, extra vial & smart hint.
 */
public final class PuzzleEngine {

    private PuzzleEngine() {}

    public static int colorCountForLevel(int level) {
        if (level <= 2) return 3;
        if (level <= 5) return 4;
        if (level <= 12) return 5;
        if (level <= 25) return 6;
        if (level <= 45) return 7;
        return 8;
    }

    public static GameState createLevel(int level) {
        int safeLevel = Math.max(1, Math.min(999, level));
        int colors = colorCountForLevel(safeLevel);
        int emptyTubes = 2;

        // Deterministic seeded shuffle across all tiles, retrying any accidental pre-solved tube
        Random rng = new Random(0xA9A2E4L * safeLevel + 31337L);
        GameState state = new GameState();
        state.level = safeLevel;

        for (int attempt = 0; attempt < 24; attempt++) {
            state.tubes.clear();
            List<Integer> pool = new ArrayList<>(colors * PuzzleModels.TUBE_CAPACITY);
            for (int c = 0; c < colors; c++) {
                for (int k = 0; k < PuzzleModels.TUBE_CAPACITY; k++) {
                    pool.add(c);
                }
            }
            Collections.shuffle(pool, rng);
            for (int t = 0; t < colors; t++) {
                Tube tube = new Tube();
                for (int k = 0; k < PuzzleModels.TUBE_CAPACITY; k++) {
                    tube.layers.add(pool.get(t * PuzzleModels.TUBE_CAPACITY + k));
                }
                state.tubes.add(tube);
            }
            for (int e = 0; e < emptyTubes; e++) {
                state.tubes.add(new Tube());
            }
            boolean hasSolvedNonEmpty = false;
            for (Tube tb : state.tubes) {
                if (!tb.isEmpty() && tb.isSolved()) {
                    hasSolvedNonEmpty = true;
                    break;
                }
            }
            if (!hasSolvedNonEmpty && findHintMove(state) != null) {
                break;
            }
        }
        return state;
    }

    public static boolean canPour(Tube from, Tube to) {
        if (from == null || to == null || from == to) return false;
        if (from.isEmpty() || to.isFull()) return false;
        if (to.isEmpty()) return !from.isUniformNotFull();
        return from.topColor() == to.topColor();
    }

    public static int pour(GameState state, int fromIdx, int toIdx) {
        if (state == null || fromIdx < 0 || toIdx < 0
                || fromIdx >= state.tubes.size() || toIdx >= state.tubes.size()) {
            return 0;
        }
        Tube from = state.tubes.get(fromIdx);
        Tube to = state.tubes.get(toIdx);
        if (!canPour(from, to)) return 0;

        int run = from.topRunLength();
        int space = PuzzleModels.TUBE_CAPACITY - to.layers.size();
        int moved = Math.min(run, space);
        int color = from.topColor();
        for (int i = 0; i < moved; i++) {
            from.layers.remove(from.layers.size() - 1);
            to.layers.add(color);
        }
        state.history.push(new MoveRecord(fromIdx, toIdx, moved));
        state.movesCount++;
        return moved;
    }

    public static boolean undo(GameState state) {
        if (state == null || state.history.isEmpty() || state.undosLeft <= 0) return false;
        MoveRecord last = state.history.pop();
        Tube from = state.tubes.get(last.fromIndex);
        Tube to = state.tubes.get(last.toIndex);
        for (int i = 0; i < last.count; i++) {
            if (!to.layers.isEmpty()) {
                int c = to.layers.remove(to.layers.size() - 1);
                from.layers.add(c);
            }
        }
        state.undosLeft--;
        return true;
    }

    public static boolean addExtraTube(GameState state) {
        if (state == null || state.extraTubeUsed) return false;
        state.tubes.add(new Tube());
        state.extraTubeUsed = true;
        return true;
    }

    public static int[] findHintMove(GameState state) {
        if (state == null) return null;
        int n = state.tubes.size();
        // Priority 1: pour into matching non-empty tube that consolidates colors cleanly
        for (int i = 0; i < n; i++) {
            Tube from = state.tubes.get(i);
            if (from.isEmpty() || from.isSolved()) continue;
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                Tube to = state.tubes.get(j);
                if (!to.isEmpty() && canPour(from, to)) {
                    return new int[]{i, j};
                }
            }
        }
        // Priority 2: pour mixed top color into an empty tube
        for (int i = 0; i < n; i++) {
            Tube from = state.tubes.get(i);
            if (from.isEmpty() || from.isSolved()) continue;
            for (int j = 0; j < n; j++) {
                Tube to = state.tubes.get(j);
                if (to.isEmpty() && canPour(from, to)) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

    public static boolean isLevelWon(GameState state) {
        if (state == null || state.tubes.isEmpty()) return false;
        for (Tube t : state.tubes) {
            if (!t.isSolved()) return false;
        }
        return true;
    }
}
