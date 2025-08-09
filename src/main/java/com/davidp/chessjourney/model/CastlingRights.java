package com.davidp.chessjourney.model;

public final class CastlingRights {
    public boolean wK, wQ, bK, bQ;

    public CastlingRights copy() {
        CastlingRights c = new CastlingRights();
        c.wK = wK;
        c.wQ = wQ;
        c.bK = bK;
        c.bQ = bQ;
        return c;
    }
}