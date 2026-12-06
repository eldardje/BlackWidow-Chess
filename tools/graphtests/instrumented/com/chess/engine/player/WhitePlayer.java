package com.chess.engine.player;

import com.chess.engine.Alliance;
import com.chess.engine.board.Board;
import com.chess.engine.board.BoardUtils;
import com.chess.engine.board.Move;
import com.chess.engine.board.Move.KingSideCastleMove;
import com.chess.engine.board.Move.QueenSideCastleMove;
import com.chess.engine.pieces.King;
import com.chess.engine.pieces.Piece;
import com.chess.engine.pieces.Rook;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static com.chess.engine.pieces.Piece.PieceType.ROOK;

public final class WhitePlayer extends Player {

    public WhitePlayer(final Board board,
                       final King playerKing,
                       final Collection<Move> whiteStandardLegals,
                       final Collection<Move> blackStandardLegals) {
        super(board, playerKing, whiteStandardLegals, blackStandardLegals);
    }

    @Override
    protected Collection<Move> calculateKingCastles(final Collection<Move> playerLegals,
                                                    final Collection<Move> opponentLegals) {
        GraphTrace.start("W");
        GraphTrace.hit(1);
        if(!hasCastlingRights()) {
            GraphTrace.hit(2); GraphTrace.end();
            return Collections.emptyList();
        }
        final List<Move> kingCastles = new ArrayList<>();
        GraphTrace.hit(3);
        if(this.playerKing.isFirstMove() && this.playerKing.getPiecePosition() == 60 && !this.isInCheck()) {
            GraphTrace.hit(4);
            if(this.board.getPiece(61) == null && this.board.getPiece(62) == null) {
                final Piece kingSideRook = this.board.getPiece(63);
                GraphTrace.hit(5);
                if(kingSideRook != null && kingSideRook.isFirstMove()) {
                    GraphTrace.hit(6);
                    if(BoardUtils.calculateAttacksOnTile(61, opponentLegals).isEmpty() &&
                       BoardUtils.calculateAttacksOnTile(62, opponentLegals).isEmpty() &&
                       kingSideRook.getPieceType() == ROOK) {
                        GraphTrace.hit(7);
                        if(!BoardUtils.isKingPawnTrap(this.board, this.playerKing, 52)) {
                            GraphTrace.hit(8);
                            kingCastles.add(new KingSideCastleMove(this.board, this.playerKing, 62, (Rook) kingSideRook, 61));
                        }
                    }
                }
            }
            GraphTrace.hit(9);
            if(this.board.getPiece(59) == null && this.board.getPiece(58) == null &&
               this.board.getPiece(57) == null) {
                final Piece queenSideRook = this.board.getPiece(56);
                GraphTrace.hit(10);
                if(queenSideRook != null && queenSideRook.isFirstMove()) {
                    GraphTrace.hit(11);
                    if(BoardUtils.calculateAttacksOnTile(58, opponentLegals).isEmpty() &&
                       BoardUtils.calculateAttacksOnTile(59, opponentLegals).isEmpty() && queenSideRook.getPieceType() == ROOK) {
                        GraphTrace.hit(12);
                        if(!BoardUtils.isKingPawnTrap(this.board, this.playerKing, 52)) {
                            GraphTrace.hit(13);
                            kingCastles.add(new QueenSideCastleMove(this.board, this.playerKing, 58, (Rook) queenSideRook, 59));
                        }
                    }
                }
            }
        }
        GraphTrace.hit(14); GraphTrace.end();
        return Collections.unmodifiableList(kingCastles);
    }

    @Override
    public BlackPlayer getOpponent() {
        return this.board.blackPlayer();
    }

    @Override
    public int[] getActivePieces() {
        return this.board.getWhitePieceCoordinates();
    }

    @Override
    public Alliance getAlliance() {
        return Alliance.WHITE;
    }

    @Override
    public String toString() {
        return Alliance.WHITE.toString();
    }

}
