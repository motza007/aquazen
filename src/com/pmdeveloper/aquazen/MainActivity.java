package com.pmdeveloper.aquazen;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.pmdeveloper.aquazen.PuzzleModels.GameState;

public class MainActivity extends Activity {

    private AquaTheme theme;
    private boolean isThai;
    private GameState gameState;
    private int selectedIdx = -1;
    private int hintFrom = -1;
    private int hintTo = -1;
    private int completedInSession = 0;

    private final AquaSoundEngine sound = new AquaSoundEngine();
    private AdMobGameAdManager adManager;
    private ProEntitlementManager proManager;

    private AquaBoardView boardView;
    private TextView levelHeader;
    private TextView statusPill;
    private TextView movesPill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        adManager = new AdMobGameAdManager(this);
        proManager = new ProEntitlementManager(this, (isPro, price, msg) -> {
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            refreshHud();
        });
        adManager.initAndRequestConsent(this);

        gameState = PuzzleEngine.createLevel(AppLang.getSavedLevel(this));
        rebuildUi();
    }

    private void rebuildUi() {
        isThai = AppLang.isThai(this);
        boolean dark = AppLang.isDark(this);
        theme = new AquaTheme(dark);

        Window w = getWindow();
        w.setStatusBarColor(theme.surfaceBg);
        w.setNavigationBarColor(theme.surfaceBg);
        View decor = w.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (dark) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }
        decor.setSystemUiVisibility(flags);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.surfaceBg);
        int pad = AquaTheme.dp(this, 14f);
        root.setPadding(pad, AquaTheme.dp(this, 12f), pad, AquaTheme.dp(this, 12f));

        root.addView(buildTopBar());
        root.addView(buildBoardCard(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(buildGameDock());

        setContentView(root);
        syncBoard();
        refreshHud();
    }

    private LinearLayout buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AquaTheme.dp(this, 8f);
        bar.setLayoutParams(lp);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_app_logo_3d);
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(AquaTheme.dp(this, 36f), AquaTheme.dp(this, 36f));
        lLp.rightMargin = AquaTheme.dp(this, 9f);
        bar.addView(logo, lLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText("AquaZen");
        title.setTextColor(theme.ink);
        title.setTextSize(18f);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        titleCol.addView(title);

        levelHeader = new TextView(this);
        levelHeader.setTextColor(theme.muted);
        levelHeader.setTextSize(12f);
        titleCol.addView(levelHeader);
        bar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        statusPill = new TextView(this);
        statusPill.setTextColor(theme.ink);
        statusPill.setTextSize(11.5f);
        statusPill.setBackground(theme.pillDrawable(this, false));
        statusPill.setPadding(AquaTheme.dp(this, 10f), AquaTheme.dp(this, 5f), AquaTheme.dp(this, 10f), AquaTheme.dp(this, 5f));
        statusPill.setOnClickListener(v -> showRemoveAdsDialog());
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.rightMargin = AquaTheme.dp(this, 8f);
        bar.addView(statusPill, sLp);

        FrameLayout menuBtn = new FrameLayout(this);
        menuBtn.setBackground(theme.pillDrawable(this, false));
        int sz = AquaTheme.dp(this, 42f);
        ImageView mIc = new ImageView(this);
        mIc.setImageResource(R.drawable.ic_menu);
        mIc.setColorFilter(theme.ink);
        menuBtn.addView(mIc, new FrameLayout.LayoutParams(AquaTheme.dp(this, 22f), AquaTheme.dp(this, 22f), Gravity.CENTER));
        menuBtn.setOnClickListener(this::openOverflowMenu);
        bar.addView(menuBtn, new LinearLayout.LayoutParams(sz, sz));
        return bar;
    }

    private LinearLayout buildBoardCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(theme.cardDrawable(this, 20f));
        int p = AquaTheme.dp(this, 10f);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lp.bottomMargin = AquaTheme.dp(this, 10f);
        card.setLayoutParams(lp);

        movesPill = new TextView(this);
        movesPill.setTextColor(theme.muted);
        movesPill.setTextSize(12.5f);
        movesPill.setGravity(Gravity.CENTER);
        card.addView(movesPill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        boardView = new AquaBoardView(this, theme.dark);
        card.addView(boardView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return card;
    }

    private LinearLayout buildGameDock() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout undoBtn = theme.buildSatinButton(this, R.drawable.ic_undo,
                AppLang.t(isThai, "ย้อน (" + gameState.undosLeft + ")", "Undo (" + gameState.undosLeft + ")"), false);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = AquaTheme.dp(this, 5f);
        undoBtn.setOnClickListener(v -> onUndoClicked());
        row.addView(undoBtn, lp1);

        LinearLayout hintBtn = theme.buildSatinButton(this, R.drawable.ic_quiz,
                AppLang.t(isThai, "คำใบ้", "Hint"), false);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f);
        lp2.rightMargin = AquaTheme.dp(this, 5f);
        hintBtn.setOnClickListener(v -> onHintClicked());
        row.addView(hintBtn, lp2);

        LinearLayout vialBtn = theme.buildSatinButton(this, R.drawable.ic_plus,
                AppLang.t(isThai, "+หลอด", "+Vial"), true);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        lp3.rightMargin = AquaTheme.dp(this, 5f);
        vialBtn.setOnClickListener(v -> onAddExtraVialClicked());
        row.addView(vialBtn, lp3);

        LinearLayout resetBtn = theme.buildSatinButton(this, R.drawable.ic_timer,
                AppLang.t(isThai, "เริ่มใหม่", "Reset"), false);
        LinearLayout.LayoutParams lp4 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.95f);
        resetBtn.setOnClickListener(v -> {
            selectedIdx = -1;
            hintFrom = hintTo = -1;
            gameState = PuzzleEngine.createLevel(gameState.level);
            rebuildUi();
        });
        row.addView(resetBtn, lp4);

        return row;
    }

    private void onTubeTapped(int idx) {
        hintFrom = hintTo = -1;
        if (selectedIdx == -1) {
            if (!gameState.tubes.get(idx).isEmpty()) {
                selectedIdx = idx;
                syncBoard();
            }
            return;
        }
        if (selectedIdx == idx) {
            selectedIdx = -1;
            syncBoard();
            return;
        }
        int moved = PuzzleEngine.pour(gameState, selectedIdx, idx);
        if (moved > 0) {
            sound.playPourTone(gameState.movesCount);
            selectedIdx = -1;
            syncBoard();
            refreshHud();
            if (PuzzleEngine.isLevelWon(gameState)) {
                onLevelWon();
            }
        } else {
            selectedIdx = gameState.tubes.get(idx).isEmpty() ? -1 : idx;
            syncBoard();
        }
    }

    private void onUndoClicked() {
        if (PuzzleEngine.undo(gameState)) {
            selectedIdx = -1;
            rebuildUi();
            return;
        }
        if (gameState.undosLeft <= 0) {
            adManager.showRewarded(this, new AdMobGameAdManager.RewardCallback() {
                @Override
                public void onRewardGranted() {
                    gameState.undosLeft += 5;
                    rebuildUi();
                }

                @Override
                public void onAdUnavailable() {
                    Toast.makeText(MainActivity.this,
                            AppLang.t(isThai, "โฆษณากำลังโหลด โปรดลองอีกครั้ง", "Booster ad loading"),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void onHintClicked() {
        int[] move = PuzzleEngine.findHintMove(gameState);
        if (move == null) {
            Toast.makeText(this, AppLang.t(isThai, "ลองเพิ่มหลอดหรือเริ่มด่านใหม่", "Try +Vial or Reset"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (proManager.isPro()) {
            hintFrom = move[0];
            hintTo = move[1];
            syncBoard();
            return;
        }
        adManager.showRewarded(this, new AdMobGameAdManager.RewardCallback() {
            @Override
            public void onRewardGranted() {
                hintFrom = move[0];
                hintTo = move[1];
                syncBoard();
            }

            @Override
            public void onAdUnavailable() {
                // Cozy fallback: still give hint gently if network offline (airplane mode promise!)
                hintFrom = move[0];
                hintTo = move[1];
                syncBoard();
            }
        });
    }

    private void onAddExtraVialClicked() {
        if (gameState.extraTubeUsed) {
            Toast.makeText(this, AppLang.t(isThai, "ใช้หลอดเสริมในด่านนี้แล้ว", "Extra vial already added"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (proManager.isPro()) {
            PuzzleEngine.addExtraTube(gameState);
            syncBoard();
            return;
        }
        adManager.showRewarded(this, new AdMobGameAdManager.RewardCallback() {
            @Override
            public void onRewardGranted() {
                PuzzleEngine.addExtraTube(gameState);
                syncBoard();
            }

            @Override
            public void onAdUnavailable() {
                Toast.makeText(MainActivity.this,
                        AppLang.t(isThai, "โฆษณากำลังโหลด โปรดรอสักครู่หรือปลดล็อก Pro",
                                "Rewarded ad still loading, retry shortly or unlock Ad-Free"),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onLevelWon() {
        sound.playWinChime();
        completedInSession++;
        int completedLvl = gameState.level;
        int nextLvl = completedLvl + 1;
        AppLang.saveLevel(this, nextLvl);

        Runnable advance = () -> {
            selectedIdx = -1;
            hintFrom = hintTo = -1;
            gameState = PuzzleEngine.createLevel(nextLvl);
            rebuildUi();
        };

        new AlertDialog.Builder(this)
                .setCancelable(false)
                .setTitle(AppLang.t(isThai, "ผ่านด่านที่ " + completedLvl + " แล้ว!", "Level " + completedLvl + " Complete!"))
                .setMessage(AppLang.t(isThai,
                        "เรียงครบทุกสีใน " + gameState.movesCount + " ตา • พร้อมลุยด่านที่ " + nextLvl,
                        "Sorted cleanly in " + gameState.movesCount + " moves • Ready for Level " + nextLvl))
                .setPositiveButton(AppLang.t(isThai, "ด่านถัดไป", "Next Level"), (d, w) -> {
                    if (!proManager.isPro() && completedInSession > 0 && completedInSession % 5 == 0) {
                        adManager.showCappedInterstitial(this, advance);
                    } else {
                        advance.run();
                    }
                })
                .show();
    }

    private void openOverflowMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, 1, 0, AppLang.t(isThai, "เลือกชุดสีแก้ว (4 ธีม)", "Bottle Color Palettes"));
        popup.getMenu().add(0, 2, 1, sound.isMuted()
                ? AppLang.t(isThai, "เปิดเสียงน้ำ ASMR", "Unmute Water SFX")
                : AppLang.t(isThai, "ปิดเสียงเอฟเฟกต์", "Mute Water SFX"));
        popup.getMenu().add(0, 3, 2, AppLang.t(isThai, "เปลี่ยนภาษา: ไทย / EN", "Language: EN / ไทย"));
        popup.getMenu().add(0, 4, 3, AppLang.t(isThai, "สลับธีม: สว่าง / มืด", "Toggle Light / Dark"));
        popup.getMenu().add(0, 5, 4, AppLang.t(isThai, "ลบโฆษณา + ปลดล็อกทุกธีม (" + proManager.getPriceLabel(true) + ")",
                "Remove Ads + Palettes (" + proManager.getPriceLabel(false) + ")"));
        popup.getMenu().add(0, 6, 5, AppLang.t(isThai, "กู้คืนการซื้อ (Restore)", "Restore Purchase"));

        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: openPalettePicker(); return true;
                case 2: sound.setMuted(!sound.isMuted()); return true;
                case 3: AppLang.toggleLang(this); rebuildUi(); return true;
                case 4: AppLang.toggleDark(this); rebuildUi(); return true;
                case 5: showRemoveAdsDialog(); return true;
                case 6: proManager.restorePurchases(true); return true;
                default: return false;
            }
        });
        popup.show();
    }

    private void openPalettePicker() {
        new AlertDialog.Builder(this)
                .setTitle(AppLang.t(isThai, "เลือกโทนสีขวดน้ำ", "Cozy Vial Palettes"))
                .setItems(AquaTheme.PALETTE_NAMES, (d, idx) -> {
                    if (idx > 0 && !proManager.isPro()) {
                        showRemoveAdsDialog();
                        return;
                    }
                    AppLang.savePalette(this, idx);
                    syncBoard();
                })
                .show();
    }

    private void showRemoveAdsDialog() {
        if (proManager.isPro()) {
            Toast.makeText(this, AppLang.t(isThai, "ปลดล็อกไร้โฆษณาแล้ว", "Ad-Free unlocked"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String price = proManager.getPriceLabel(isThai);
        new AlertDialog.Builder(this)
                .setTitle(AppLang.t(isThai, "ลบโฆษณา + ปลดล็อกทุกธีม", "Remove Ads + All Palettes"))
                .setMessage(AppLang.t(isThai,
                        "ปิดโฆษณาคั่นด่านถาวร พร้อมใช้ทุกชุดสีขวดแก้ว จ่ายครั้งเดียวเพียง " + price,
                        "Remove all between-level ads forever and unlock all 4 cozy glass palettes for " + price))
                .setNegativeButton(AppLang.t(isThai, "ปิด", "Close"), null)
                .setPositiveButton(AppLang.t(isThai, "ปลดล็อก " + price, "Unlock " + price),
                        (d, w) -> proManager.launchPurchaseFlow(this, isThai))
                .show();
    }

    private void syncBoard() {
        if (boardView == null) return;
        boardView.bind(gameState, selectedIdx, hintFrom, hintTo, AppLang.getPalette(this), this::onTubeTapped);
    }

    private void refreshHud() {
        if (levelHeader != null) {
            levelHeader.setText(AppLang.t(isThai,
                    "ด่านที่ " + gameState.level + " • 100% ออฟไลน์",
                    "Level " + gameState.level + " • 100% Offline"));
        }
        if (movesPill != null) {
            movesPill.setText(AppLang.t(isThai,
                    "เดินไปแล้ว " + gameState.movesCount + " ตา",
                    "Moves: " + gameState.movesCount));
        }
        if (statusPill != null) {
            statusPill.setText(proManager.isPro() ? "PRO" : AppLang.t(isThai, "ไร้โฆษณา " + proManager.getPriceLabel(true),
                    "Ad-Free " + proManager.getPriceLabel(false)));
        }
    }

    @Override
    protected void onDestroy() {
        if (proManager != null) proManager.destroy();
        super.onDestroy();
    }
}
