package com.davidp.chessjourney;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.core.Move;
import com.davidp.chessjourney.io.Fen;
import com.davidp.chessjourney.model.Squares;
import com.davidp.chessjourney.san.SanResolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SanResolverTest {

    @Test
    void opening_e4_c5_Nf3_ok() {
        Board b = Fen.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        SanResolver r = new SanResolver(b);

        Move m1 = r.sanToMove("e4");
        assertEquals("e2", Squares.toAlg(m1.fromRank, m1.fromFile));
        assertEquals("e4", Squares.toAlg(m1.toRank, m1.toFile));

        Move m2 = r.sanToMove("c5");
        assertEquals("c7", Squares.toAlg(m2.fromRank, m2.fromFile));
        assertEquals("c5", Squares.toAlg(m2.toRank, m2.toFile));

        Move m3 = r.sanToMove("Nf3");
        assertEquals("g1", Squares.toAlg(m3.fromRank, m3.fromFile));
        assertEquals("f3", Squares.toAlg(m3.toRank, m3.toFile));
    }

    @Test
    void enPassant_and_promotion_minimal() {
        // Posición con target de en-passant en e6
        Board b = Fen.parse("8/4p3/8/3Pp3/8/8/4P3/4K3 w - e6 0 1");
        SanResolver r = new SanResolver(b);

        Move ep = r.sanToMove("dxe6"); // en-passant
        assertEquals("d5", Squares.toAlg(ep.fromRank, ep.fromFile));
        assertEquals("e6", Squares.toAlg(ep.toRank, ep.toFile));

        r.sanToMove("e4");   // blanca mueve peón
        r.sanToMove("Kd7");  // negra cualquier jugada legal
        Move promo = r.sanToMove("e8=Q");
        assertEquals("e7", Squares.toAlg(promo.fromRank, promo.fromFile));
        assertEquals("e8", Squares.toAlg(promo.toRank, promo.toFile));
        assertNotNull(promo.promotion);
    }

    @Test
    void castles_basic() {
        Board b = Fen.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        SanResolver r = new SanResolver(b);

        Move cs = r.sanToMove("O-O");
        assertEquals("e1", Squares.toAlg(cs.fromRank, cs.fromFile));
        assertEquals("g1", Squares.toAlg(cs.toRank, cs.toFile));

        Move cl = r.sanToMove("O-O-O");
        assertEquals("e8", Squares.toAlg(cl.fromRank, cl.fromFile));
        assertEquals("c8", Squares.toAlg(cl.toRank, cl.toFile));
    }

    @Test
    public void disambiguation() {
        Board b = Fen.parse("1k6/ppp5/8/8/2b5/3N1N2/2PP4/5K2 w - - 1 1");
        SanResolver r = new SanResolver(b);

        Move m1 = r.sanToMove("Ne5");
        assertEquals("f3", Squares.toAlg(m1.fromRank, m1.fromFile));
        assertEquals("e5", Squares.toAlg(m1.toRank, m1.toFile));

    }
}