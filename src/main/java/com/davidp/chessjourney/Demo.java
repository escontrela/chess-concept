package com.davidp.chessjourney;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.core.Move;
import com.davidp.chessjourney.io.Fen;
import com.davidp.chessjourney.model.Squares;
import com.davidp.chessjourney.san.SanResolver;

public class Demo {
    public static void main(String[] args) {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Board b = Fen.parse(fen);
        SanResolver r = new SanResolver(b);

        Move m1 = r.sanToMove("e4"); // e2->e4
        System.out.println("e4: " + Squares.toAlg(m1.fromRank, m1.fromFile) + " -> " +
                                   Squares.toAlg(m1.toRank, m1.toFile));

        Move m2 = r.sanToMove("c5"); // c7->c5
        System.out.println("c5: " + Squares.toAlg(m2.fromRank, m2.fromFile) + " -> " +
                                   Squares.toAlg(m2.toRank, m2.toFile));

        Move m3 = r.sanToMove("Nf3"); // g1->f3
        System.out.println("Nf3: " + Squares.toAlg(m3.fromRank, m3.fromFile) + " -> " +
                                    Squares.toAlg(m3.toRank, m3.toFile));
    }
}