package com.davidp.chessjourney.san;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.core.Move;
import com.davidp.chessjourney.gen.MoveGenerator;
import com.davidp.chessjourney.rules.Legality;

import java.util.List;
import java.util.stream.Collectors;

public final class SanResolver {
    private final Board b;
    private final MoveGenerator gen;
    private final Legality leg;

    public SanResolver(Board b) {
        this.b = b;
        this.gen = new MoveGenerator(b);
        this.leg = new Legality(b);
    }

    public Move sanToMove(String san) {
        SanToken t = SanParser.parse(san);
        List<Move> cand = (t.castleShort || t.castleLong)
                ? gen.generateCastles(t)
                : gen.generateToSquare(t);

        // Comprobar legalidad (rey no queda en jaque, etc.)
        cand = cand.stream().filter(leg::isLegal).collect(Collectors.toList());

        if (cand.size() != 1)
            throw new IllegalStateException("Ambigua o ilegal: " + san + " (" + cand.size() + " candidatos)");

        Move chosen = cand.get(0);
        gen.apply(chosen); // avanza el estado del tablero
        return chosen;
    }
}