package com.meisam.royalmatchsort.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class TileBoard {
    public static final int COLUMNS = 6;
    public static final int ROWS = 6;
    public static final int TRAY_CAPACITY = 7;

    public static final class Tile {
        public int kind;
        public boolean present = true;
        public int iceHits;

        Tile(int kind, int iceHits) {
            this.kind = kind;
            this.iceHits = iceHits;
        }
    }

    public final Tile[] tiles = new Tile[COLUMNS * ROWS];
    public final List<Integer> tray = new ArrayList<>();
    private final List<Integer> trayIndices = new ArrayList<>();
    public boolean won;
    public boolean lost;

    public TileBoard(int level) {
        List<Integer> kinds = new ArrayList<>();
        for (int kind = 0; kind < 6; kind++) {
            for (int i = 0; i < 6; i++) kinds.add(kind);
        }
        Collections.shuffle(kinds, new Random(9001L + level * 7919L));
        for (int i = 0; i < tiles.length; i++) {
            int ice = (level >= 5 && i % 11 == 0) ? 1 : 0;
            if (level >= 13 && i % 13 == 0) ice = 2;
            tiles[i] = new Tile(kinds.get(i), ice);
        }
    }

    public boolean select(int index) {
        if (index < 0 || index >= tiles.length || won || lost) return false;
        Tile tile = tiles[index];
        if (!tile.present) return false;

        if (tile.iceHits > 0) {
            tile.iceHits--;
            return true;
        }

        if (tray.size() >= TRAY_CAPACITY) {
            lost = true;
            return false;
        }

        tile.present = false;
        tray.add(tile.kind);
        trayIndices.add(index);
        resolveMatches();
        if (remainingTiles() == 0) won = true;
        if (!won && tray.size() >= TRAY_CAPACITY) lost = true;
        return true;
    }

    private void resolveMatches() {
        for (int kind = 0; kind < 6; kind++) {
            int count = 0;
            for (int value : tray) if (value == kind) count++;
            if (count >= 3) {
                int removed = 0;
                for (int i = tray.size() - 1; i >= 0 && removed < 3; i--) {
                    if (tray.get(i) == kind) {
                        tray.remove(i);
                        trayIndices.remove(i);
                        removed++;
                    }
                }
            }
        }
    }

    public int remainingTiles() {
        int count = 0;
        for (Tile tile : tiles) if (tile.present) count++;
        return count;
    }

    public void shuffleRemaining(long seed) {
        List<Integer> values = new ArrayList<>();
        for (Tile tile : tiles) if (tile.present) values.add(tile.kind);
        Collections.shuffle(values, new Random(seed));
        int cursor = 0;
        for (Tile tile : tiles) if (tile.present) tile.kind = values.get(cursor++);
    }

    public boolean undoLast() {
        if (tray.isEmpty() || won || lost) return false;
        tray.remove(tray.size() - 1);
        int originalIndex = trayIndices.remove(trayIndices.size() - 1);
        tiles[originalIndex].present = true;
        return true;
    }
}
