package com.meisam.royalmatchsort.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public final class SaveManager {
    private static final String FILE = "royal_match_sort_save";
    private static final long LIFE_INTERVAL_MS = 30L * 60L * 1000L;
    private final Preferences prefs;

    public int coins;
    public int lives;
    public int unlockedLevel;
    public int shuffleCount;
    public int undoCount;
    private long lastLifeTime;

    public SaveManager() {
        prefs = Gdx.app.getPreferences(FILE);
        coins = prefs.getInteger("coins", 500);
        lives = prefs.getInteger("lives", 5);
        unlockedLevel = prefs.getInteger("unlockedLevel", 1);
        shuffleCount = prefs.getInteger("shuffleCount", 2);
        undoCount = prefs.getInteger("undoCount", 2);
        lastLifeTime = prefs.getLong("lastLifeTime", System.currentTimeMillis());
        restoreLives();
    }

    public void restoreLives() {
        long now = System.currentTimeMillis();
        if (lives >= 5) {
            lives = 5;
            lastLifeTime = now;
            save();
            return;
        }
        long elapsed = Math.max(0L, now - lastLifeTime);
        int recovered = (int) (elapsed / LIFE_INTERVAL_MS);
        if (recovered > 0) {
            lives = Math.min(5, lives + recovered);
            lastLifeTime += recovered * LIFE_INTERVAL_MS;
            if (lives == 5) lastLifeTime = now;
            save();
        }
    }

    public long millisToNextLife() {
        if (lives >= 5) return 0L;
        long remaining = LIFE_INTERVAL_MS - (System.currentTimeMillis() - lastLifeTime);
        return Math.max(0L, remaining);
    }

    public boolean spendCoins(int amount) {
        if (amount < 0 || coins < amount) return false;
        coins -= amount;
        save();
        return true;
    }

    public void addCoins(int amount) {
        if (amount <= 0) return;
        coins = Math.min(2_000_000_000, coins + amount);
        save();
    }

    public boolean useLife() {
        restoreLives();
        if (lives <= 0) return false;
        lives--;
        if (lives == 4) lastLifeTime = System.currentTimeMillis();
        save();
        return true;
    }

    public void addLife() {
        restoreLives();
        if (lives < 5) {
            lives++;
            if (lives == 5) lastLifeTime = System.currentTimeMillis();
            save();
        }
    }

    public void completeLevel(int level, int reward) {
        if (level >= unlockedLevel) unlockedLevel = level + 1;
        addCoins(reward);
        save();
    }

    public void save() {
        prefs.putInteger("coins", Math.max(0, coins));
        prefs.putInteger("lives", Math.max(0, Math.min(5, lives)));
        prefs.putInteger("unlockedLevel", Math.max(1, unlockedLevel));
        prefs.putInteger("shuffleCount", Math.max(0, shuffleCount));
        prefs.putInteger("undoCount", Math.max(0, undoCount));
        prefs.putLong("lastLifeTime", lastLifeTime);
        prefs.flush();
    }
}
