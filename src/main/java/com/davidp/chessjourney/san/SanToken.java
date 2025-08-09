package com.davidp.chessjourney.san;

import com.davidp.chessjourney.model.PieceType;

public final class SanToken {

    public PieceType piece; // null => peón
    public Character disambFile, disambRank;
    public boolean capture;
    public int toRank, toFile;
    public PieceType promotion; // null si no hay
    public boolean castleShort, castleLong;
}