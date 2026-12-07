import com.pmdeveloper.aquazen.PuzzleEngine;
import com.pmdeveloper.aquazen.PuzzleModels;
import com.pmdeveloper.aquazen.PuzzleModels.GameState;
import com.pmdeveloper.aquazen.PuzzleModels.Tube;

public class HostAquaPuzzleTest {

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
    }

    public static void main(String[] args) {
        // 1. Seeded level generation produces mixed non-won starting board + valid hint
        GameState lv1 = PuzzleEngine.createLevel(1);
        check(!PuzzleEngine.isLevelWon(lv1), "level 1 must not start pre-won");
        check(PuzzleEngine.findHintMove(lv1) != null, "level 1 has valid opening hint");

        GameState lv24 = PuzzleEngine.createLevel(24);
        check(lv24.tubes.size() == PuzzleEngine.colorCountForLevel(24) + 2, "lv24 tube count matches colors + 2 empty");

        // 2. Pour rules & contiguous run transfer + undo restoration
        GameState custom = new GameState();
        Tube t0 = new Tube();
        t0.layers.add(1);
        t0.layers.add(0);
        t0.layers.add(0);
        Tube t1 = new Tube();
        t1.layers.add(0);
        Tube t2 = new Tube();
        custom.tubes.add(t0);
        custom.tubes.add(t1);
        custom.tubes.add(t2);

        int moved = PuzzleEngine.pour(custom, 0, 1);
        check(moved == 2, "pours contiguous top run of 2 matching droplets");
        check(t0.layers.size() == 1 && t1.layers.size() == 3, "counts updated after pour");
        check(PuzzleEngine.undo(custom), "undo succeeds");
        check(t0.layers.size() == 3 && t1.layers.size() == 1, "undo restores exact state");

        // 3. Extra vial once per level & win check
        check(PuzzleEngine.addExtraTube(custom), "first extra vial succeeds");
        check(!PuzzleEngine.addExtraTube(custom), "second extra vial rejected");

        GameState wonBoard = new GameState();
        Tube w1 = new Tube();
        for (int i = 0; i < PuzzleModels.TUBE_CAPACITY; i++) w1.layers.add(2);
        wonBoard.tubes.add(w1);
        wonBoard.tubes.add(new Tube());
        check(PuzzleEngine.isLevelWon(wonBoard), "uniform full + empty wins");

        System.out.println("HostAquaPuzzleTest: ALL 4 TESTS PASSED");
    }
}
