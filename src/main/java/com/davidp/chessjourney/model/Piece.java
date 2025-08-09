package com.davidp.chessjourney.model;

public final class Piece {
    public final PieceType t;
    public final Color c;

    public Piece(PieceType t, Color c) {
        this.t = t;
        this.c = c;
    }
}