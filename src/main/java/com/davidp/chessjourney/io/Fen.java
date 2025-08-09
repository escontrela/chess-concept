package com.davidp.chessjourney.io;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.model.*;

public final class Fen {
    public static Board parse(String fen) {
        Board b = new Board();
        String[] parts = fen.trim().split("\\s+");
        String[] ranks = parts[0].split("/");
        for (int row = 0; row < 8; row++) {
            int rank = 7 - row;
            int file = 0;
            for (char ch : ranks[row].toCharArray()) {
                if (Character.isDigit(ch)) {
                    file += ch - '0';
                    continue;
                }
                Color c = Character.isUpperCase(ch) ? Color.WHITE : Color.BLACK;
                PieceType t = switch (Character.toLowerCase(ch)) {
                    case 'p' -> PieceType.P;
                    case 'n' -> PieceType.N;
                    case 'b' -> PieceType.B;
                    case 'r' -> PieceType.R;
                    case 'q' -> PieceType.Q;
                    case 'k' -> PieceType.K;
                    default -> throw new IllegalArgumentException();
                };
                b.set(rank, file++, new Piece(t, c));
            }
        }
        b.sideToMove = parts[1].equals("w") ? Color.WHITE : Color.BLACK;
        String cr = parts[2];
        b.cr.wK = cr.contains("K");
        b.cr.wQ = cr.contains("Q");
        b.cr.bK = cr.contains("k");
        b.cr.bQ = cr.contains("q");
        if (!parts[3].equals("-")) {
            b.epFile = Squares.fileOf(parts[3].charAt(0));
            b.epRank = Squares.rankOf(parts[3].charAt(1));
        }
        b.halfmoveClock = parts.length > 4 ? Integer.parseInt(parts[4]) : 0;
        b.fullmoveNumber = parts.length > 5 ? Integer.parseInt(parts[5]) : 1;
        return b;
    }
}