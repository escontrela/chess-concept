package com.davidp.chessjourney.san;

import com.davidp.chessjourney.model.PieceType;
import com.davidp.chessjourney.model.Squares;

import java.util.regex.Pattern;

public final class SanParser {
    private static final Pattern P = Pattern.compile(
        "^(O-O(-O)?|([KQRBN])?([a-h])?([1-8])?(x)?([a-h][1-8])(=([QRBN]))?([+#])?)$"
    );

    public static SanToken parse(String san) {
        san = san.trim();
        var m = P.matcher(san);
        if (!m.matches()) throw new IllegalArgumentException("SAN inválida: " + san);

        SanToken t = new SanToken();
        if (san.startsWith("O-O")) {
            t.castleShort = !san.startsWith("O-O-O");
            t.castleLong  =  san.startsWith("O-O-O");
            return t;
        }

        t.piece = switch (String.valueOf(m.group(3))) {
            case "K" -> PieceType.K; case "Q" -> PieceType.Q; case "R" -> PieceType.R;
            case "B" -> PieceType.B; case "N" -> PieceType.N; default -> null; // peón
        };
        t.disambFile = (m.group(4) != null) ? m.group(4).charAt(0) : null;
        t.disambRank = (m.group(5) != null) ? m.group(5).charAt(0) : null;
        t.capture    =  m.group(6) != null;
        String to = m.group(7);
        t.toFile = Squares.fileOf(to.charAt(0));
        t.toRank = Squares.rankOf(to.charAt(1));
        t.promotion = switch (String.valueOf(m.group(9))) {
            case "Q" -> PieceType.Q; case "R" -> PieceType.R; case "B" -> PieceType.B; case "N" -> PieceType.N;
            default -> null;
        };
        return t;
    }
}