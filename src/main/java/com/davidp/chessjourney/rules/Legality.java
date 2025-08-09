package com.davidp.chessjourney.rules;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.core.Move;
import com.davidp.chessjourney.gen.AttackMap;
import com.davidp.chessjourney.gen.MoveGenerator;
import com.davidp.chessjourney.model.*;

public final class Legality {
    private final Board b;
    public Legality(Board b) { this.b = b; }

    /** Comprueba que el movimiento no deja a tu rey en jaque y que el enroque no pasa por casillas atacadas. */
    public boolean isLegal(Move m) {
        // Simula en copia
        Board before = b;
        Board copy = b.copy();
        new MoveGenerator(copy).apply(m);

        // Localiza el rey del lado que movió (us en 'before')
        Color us = before.sideToMove;
        int kr = -1, kf = -1;
        for (int r = 0; r < 8; r++) for (int f = 0; f < 8; f++) {
            Piece p = copy.get(r, f);
            if (p != null && p.c == us && p.t == PieceType.K) { kr = r; kf = f; }
        }
        if (kr == -1) return false;

        AttackMap atk = new AttackMap(copy);
        boolean kingSafe = !atk.isSquareAttacked(kr, kf, us.opposite());
        if (!kingSafe) return false;

        // Extra para enroque: el rey no puede estar en jaque ni atravesar casillas atacadas
        if (m.castleShort || m.castleLong) {
            AttackMap atkBefore = new AttackMap(before);
            int r = (us == Color.WHITE) ? 0 : 7;
            int[] files = m.castleShort ? new int[]{4,5,6} : new int[]{4,3,2};
            for (int f : files) {
                if (atkBefore.isSquareAttacked(r, f, us.opposite())) return false;
            }
        }
        return true;
    }
}