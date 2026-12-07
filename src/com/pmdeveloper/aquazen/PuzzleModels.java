package com.pmdeveloper.aquazen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Pure-Java domain models for AquaZen cozy liquid sort puzzle.
 */
public final class PuzzleModels {

    public static final int TUBE_CAPACITY = 4;

    public static final class Tube {
        public final List<Integer> layers = new ArrayList<>();

        public Tube() {}

        public Tube(Tube other) {
            this.layers.addAll(other.layers);
        }

        public boolean isEmpty() {
            return layers.isEmpty();
        }

        public boolean isFull() {
            return layers.size() >= TUBE_CAPACITY;
        }

        public int topColor() {
            if (layers.isEmpty()) return -1;
            return layers.get(layers.size() - 1);
        }

        public int topRunLength() {
            if (layers.isEmpty()) return 0;
            int c = topColor();
            int count = 0;
            for (int i = layers.size() - 1; i >= 0; i--) {
                if (layers.get(i) == c) count++;
                else break;
            }
            return count;
        }

        public boolean isSolved() {
            if (layers.isEmpty()) return true;
            if (layers.size() != TUBE_CAPACITY) return false;
            int c = layers.get(0);
            for (int i = 1; i < layers.size(); i++) {
                if (layers.get(i) != c) return false;
            }
            return true;
        }

        public boolean isUniformNotFull() {
            if (layers.isEmpty()) return false;
            int c = layers.get(0);
            for (int i = 1; i < layers.size(); i++) {
                if (layers.get(i) != c) return false;
            }
            return true;
        }
    }

    public static final class MoveRecord {
        public final int fromIndex;
        public final int toIndex;
        public final int count;

        public MoveRecord(int fromIndex, int toIndex, int count) {
            this.fromIndex = fromIndex;
            this.toIndex = toIndex;
            this.count = count;
        }
    }

    public static final class GameState {
        public int level = 1;
        public final List<Tube> tubes = new ArrayList<>();
        public final Deque<MoveRecord> history = new ArrayDeque<>();
        public boolean extraTubeUsed = false;
        public int undosLeft = 5;
        public int movesCount = 0;
    }

    private PuzzleModels() {}
}
