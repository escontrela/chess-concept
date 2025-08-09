package com.davidp.chessjourney.gen;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.model.*;

public final class AttackMap {
    private final Board b;
    public AttackMap(Board b) { this.b = b; }

    /** ¿Está (rank,file) atacada por piezas de color attackerColor? */
    public boolean isSquareAttacked(int rank, int file, Color attackerColor) {
        // Peones
        int dir = attackerColor == Color.WHITE ? +1 : -1;
        int pr = rank - dir;
        if (Squares.onBoard(pr, file - 1)) {
            Piece p = b.get(pr, file - 1);
            if (p != null && p.c == attackerColor && p.t == PieceType.P) return true;
        }
        if (Squares.onBoard(pr, file + 1)) {
            Piece p = b.get(pr, file + 1);
            if (p != null && p.c == attackerColor && p.t == PieceType.P) return true;
        }

        // Caballos
        int[][] n = {{2,1},{2,-1},{-2,1},{-2,-1},{1,2},{1,-2},{-1,2},{-1,-2}};
        for (int[] v : n) {
            int r = rank + v[0], f = file + v[1];
            if (Squares.onBoard(r, f)) {
                Piece p = b.get(r, f);
                if (p != null && p.c == attackerColor && p.t == PieceType.N) return true;
            }
        }

        // Rey
        for (int dr = -1; dr <= 1; dr++) for (int df = -1; df <= 1; df++) {
            if (dr == 0 && df == 0) continue;
            int r = rank + dr, f = file + df;
            if (Squares.onBoard(r, f)) {
                Piece p = b.get(r, f);
                if (p != null && p.c == attackerColor && p.t == PieceType.K) return true;
            }
        }

        // Deslizantes: alfiles/torres/damas
        if (rayAttack(rank, file, attackerColor,
                new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}}, PieceType.B)) return true;
        if (rayAttack(rank, file, attackerColor,
                new int[][]{{1,0},{-1,0},{0,1},{0,-1}}, PieceType.R)) return true;

        return false;
    }

    private boolean rayAttack(int rank, int file, Color c, int[][] rays, PieceType type) {
        for (int[] v : rays) {
            int r = rank + v[0], f = file + v[1];
            while (Squares.onBoard(r, f)) {
                Piece p = b.get(r, f);
                if (p != null) {
                    if (p.c == c && (p.t == type || p.t == PieceType.Q)) return true;
                    break;
                }
                r += v[0]; f += v[1];
            }
        }
        return false;
    }
}