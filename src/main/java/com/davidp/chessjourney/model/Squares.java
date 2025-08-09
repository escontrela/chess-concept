package com.davidp.chessjourney.model;

public final class Squares {
    public static int fileOf(char f) {
        return f - 'a';
    }

    public static int rankOf(char r) {
        return r - '1';
    }

    public static String toAlg(int rank, int file) {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }

    public static boolean onBoard(int r, int f) {
        return r >= 0 && r < 8 && f >= 0 && f < 8;
    }
}