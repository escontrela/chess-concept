package com.davidp.chessjourney.gen;

import com.davidp.chessjourney.core.Board;
import com.davidp.chessjourney.core.Move;
import com.davidp.chessjourney.model.*;
import com.davidp.chessjourney.san.SanToken;

import java.util.ArrayList;
import java.util.List;

public final class MoveGenerator {
    private final Board b;
    public MoveGenerator(Board b) { this.b = b; }

    /** Genera candidatos pseudolegales hacia el destino indicado en la SAN (y filtra por captura/promoción/desambiguación). */
    public List<Move> generateToSquare(SanToken t) {
        ArrayList<Move> out = new ArrayList<>();
        PieceType moving = (t.piece == null) ? PieceType.P : t.piece;

        for (int r = 0; r < 8; r++) for (int f = 0; f < 8; f++) {
            Piece p = b.get(r, f);
            if (p == null || p.c != b.sideToMove || p.t != moving) continue;

            // Desambiguación temprana
            if (t.disambFile != null && f != Squares.fileOf(t.disambFile)) continue;
            if (t.disambRank != null && r != Squares.rankOf(t.disambRank)) continue;

            addIfMatches(p, r, f, t, out);
        }
        return out;
    }

    /** Genera candidatas de enroque según la SAN (corto/largo) y casillas libres básicas. */
    public List<Move> generateCastles(SanToken t) {
        ArrayList<Move> out = new ArrayList<>();
        Color us = b.sideToMove;
        int kingRank = (us == Color.WHITE) ? 0 : 7;
        int kingFile = 4;

        if (t.castleShort) {
            if ((us == Color.WHITE ? b.cr.wK : b.cr.bK)
                && b.get(kingRank, 5) == null && b.get(kingRank, 6) == null) {
                out.add(new Move(kingRank, kingFile, kingRank, 6, false, false, true, false, null));
            }
        } else {
            if ((us == Color.WHITE ? b.cr.wQ : b.cr.bQ)
                && b.get(kingRank, 3) == null && b.get(kingRank, 2) == null && b.get(kingRank, 1) == null) {
                out.add(new Move(kingRank, kingFile, kingRank, 2, false, false, false, true, null));
            }
        }
        return out;
    }

    private void addIfMatches(Piece p, int r, int f, SanToken t, List<Move> out) {
        int tr = t.toRank, tf = t.toFile;
        switch (p.t) {
            case P -> handlePawn(p, r, f, t, out);
            case N -> addKnight(p, r, f, tr, tf, t, out);
            case B -> addSlider(p, r, f, tr, tf, t, out, new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}});
            case R -> addSlider(p, r, f, tr, tf, t, out, new int[][]{{1,0},{-1,0},{0,1},{0,-1}});
            case Q -> addSlider(p, r, f, tr, tf, t, out,
                                new int[][]{{1,1},{1,-1},{-1,1},{-1,-1},{1,0},{-1,0},{0,1},{0,-1}});
            case K -> addKing(p, r, f, tr, tf, t, out);
        }
    }

    private void addKnight(Piece p, int r, int f, int tr, int tf, SanToken t, List<Move> out) {
        int[][] d = {{2,1},{2,-1},{-2,1},{-2,-1},{1,2},{1,-2},{-1,2},{-1,-2}};
        for (int[] v : d) {
            int nr = r + v[0], nf = f + v[1];
            if (!Squares.onBoard(nr, nf)) continue;
            if (nr == tr && nf == tf) {
                Piece dst = b.get(nr, nf);
                boolean cap = dst != null && dst.c != p.c;
                if (t.capture && !cap) continue;
                if (!t.capture && cap) continue;
                out.add(new Move(r, f, nr, nf, cap, false, false, false, null));
                return;
            }
        }
    }

    private void addSlider(Piece p, int r, int f, int tr, int tf, SanToken t, List<Move> out, int[][] rays) {
        for (int[] v : rays) {
            int nr = r + v[0], nf = f + v[1];
            while (Squares.onBoard(nr, nf)) {
                Piece block = b.get(nr, nf);
                if (nr == tr && nf == tf) {
                    boolean cap = block != null && block.c != p.c;
                    if (t.capture && !cap) break;
                    if (!t.capture && cap) break;
                    out.add(new Move(r, f, nr, nf, cap, false, false, false, null));
                    break;
                }
                if (block != null) break;
                nr += v[0]; nf += v[1];
            }
        }
    }

    private void addKing(Piece p, int r, int f, int tr, int tf, SanToken t, List<Move> out) {
        for (int dr = -1; dr <= 1; dr++) for (int df = -1; df <= 1; df++) {
            if (dr == 0 && df == 0) continue;
            int nr = r + dr, nf = f + df;
            if (!Squares.onBoard(nr, nf)) continue;
            if (nr == tr && nf == tf) {
                Piece dst = b.get(nr, nf);
                boolean cap = dst != null && dst.c != p.c;
                if (t.capture && !cap) return;
                if (!t.capture && cap) return;
                out.add(new Move(r, f, nr, nf, cap, false, false, false, null));
                return;
            }
        }
    }

    private void handlePawn(Piece p, int r, int f, SanToken t, List<Move> out) {
        int dir = (p.c == Color.WHITE) ? +1 : -1;
        int startRank = (p.c == Color.WHITE) ? 1 : 6;
        int promoRank = (p.c == Color.WHITE) ? 7 : 0;

        int tr = t.toRank, tf = t.toFile;

        // Captura diagonal (incluye en-passant)
        if (tr == r + dir && Math.abs(tf - f) == 1) {
            Piece dst = b.get(tr, tf);
            boolean cap = dst != null && dst.c != p.c;
            boolean ep = (dst == null && b.epRank != null && b.epFile != null
                          && tr == b.epRank && tf == b.epFile);
            if (t.capture && (cap || ep)) {
                // promoción si procede
                var promo = (tr == promoRank) ? t.promotion : null;
                out.add(new Move(r, f, tr, tf, true, ep, false, false, promo));
            }
            return;
        }

        // Avance 1
        if (!t.capture && tf == f && tr == r + dir && b.get(tr, tf) == null) {
            var promo = (tr == promoRank) ? t.promotion : null;
            out.add(new Move(r, f, tr, tf, false, false, false, false, promo));
            return;
        }

        // Avance 2 desde inicial
        if (!t.capture && tf == f && r == startRank && tr == r + 2*dir
            && b.get(r + dir, f) == null && b.get(tr, tf) == null) {
            out.add(new Move(r, f, tr, tf, false, false, false, false, null));
        }
    }

    /** Aplica el movimiento al tablero y actualiza estado (EP, enroques, relojes, turno). */
    public void apply(Move m) {
        Piece moving = b.get(m.fromRank, m.fromFile);

        // Captura en-passant
        if (m.enPassant) {
            int capRank = moving.c == Color.WHITE ? m.toRank - 1 : m.toRank + 1;
            b.set(capRank, m.toFile, null);
        }

        // Mover pieza
        b.set(m.toRank, m.toFile, moving);
        b.set(m.fromRank, m.fromFile, null);

        // Promoción
        if (m.promotion != null) {
            b.set(m.toRank, m.toFile, new Piece(m.promotion, moving.c));
        }

        // Enroques: mover la torre
        if (m.castleShort) {
            int r = m.toRank;
            b.set(r, 5, b.get(r, 7)); b.set(r, 7, null);
        } else if (m.castleLong) {
            int r = m.toRank;
            b.set(r, 3, b.get(r, 0)); b.set(r, 0, null);
        }

        // Derechos de enroque
        updateCastlingRights(m, moving);

        // EP target tras doble paso
        if (moving.t == PieceType.P && Math.abs(m.toRank - m.fromRank) == 2) {
            b.epRank = (m.fromRank + m.toRank) / 2;
            b.epFile = m.fromFile;
        } else {
            b.epRank = b.epFile = null;
        }

        // Relojes y turno
        if (moving.t == PieceType.P || m.capture) b.halfmoveClock = 0;
        else b.halfmoveClock++;
        if (b.sideToMove == Color.BLACK) b.fullmoveNumber++;
        b.sideToMove = b.sideToMove.opposite();
    }

    private void updateCastlingRights(Move m, Piece moving) {
        // Si mueve el rey, pierde ambos derechos
        if (moving.t == PieceType.K) {
            if (moving.c == Color.WHITE) { b.cr.wK = false; b.cr.wQ = false; }
            else { b.cr.bK = false; b.cr.bQ = false; }
        }
        // Si mueve una torre desde su casilla original
        if (moving.t == PieceType.R) {
            if (moving.c == Color.WHITE) {
                if (m.fromRank == 0 && m.fromFile == 0) b.cr.wQ = false;
                if (m.fromRank == 0 && m.fromFile == 7) b.cr.wK = false;
            } else {
                if (m.fromRank == 7 && m.fromFile == 0) b.cr.bQ = false;
                if (m.fromRank == 7 && m.fromFile == 7) b.cr.bK = false;
            }
        }
        // Si se captura una torre en su casilla original
        if (m.capture) {
            if (m.toRank == 0 && m.toFile == 0) b.cr.wQ = false;
            if (m.toRank == 0 && m.toFile == 7) b.cr.wK = false;
            if (m.toRank == 7 && m.toFile == 0) b.cr.bQ = false;
            if (m.toRank == 7 && m.toFile == 7) b.cr.bK = false;
        }
    }
}