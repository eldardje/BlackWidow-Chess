package stepdefinitions;

import static org.junit.jupiter.api.Assertions.*;

import com.chess.engine.Alliance;
import com.chess.engine.board.Board;
import com.chess.engine.board.BoardUtils;
import com.chess.engine.board.Move;
import com.chess.engine.board.MoveTransition;
import com.chess.engine.pieces.King;
import com.chess.engine.pieces.Piece;
import io.cucumber.java.en.*;

public class KingMoveSteps {

    private Board.Builder builder;
    private Board board;
    private MoveTransition transition;

    @Given("a board with only a white king on {string} and a black king on {string}")
    public void a_board_with_only_a_white_king_and_a_black_king(String whiteSquare, String blackSquare) {
        builder = new Board.Builder();
        builder.setPiece(new King(Alliance.WHITE, toTile(whiteSquare), false, false));
        builder.setPiece(new King(Alliance.BLACK, toTile(blackSquare), false, false));
    }

    @Given("it is White's turn")
    public void it_is_whites_turn() {
        builder.setMoveMaker(Alliance.WHITE);
        board = builder.build();
    }

    @When("White moves the king from {string} to {string}")
    public void white_moves_the_king_from_to(String from, String to) {
        Move move = Move.MoveFactory.createMove(board, toTile(from), toTile(to));
        transition = board.currentPlayer().makeMove(move);
    }

    @Then("the king move should be accepted")
    public void the_king_move_should_be_accepted() {
        assertTrue(transition.getMoveStatus().isDone(),
                "Expected the king move to be legal, but status was " + transition.getMoveStatus());
    }

    @Then("the king move should be rejected")
    public void the_king_move_should_be_rejected() {
        assertFalse(transition.getMoveStatus().isDone(),
                "Expected the king move to be illegal, but the game accepted it");
    }

    @Then("the white king should be on {string}")
    public void the_white_king_should_be_on(String square) {
        assertWhiteKingOn(transition.getToBoard(), square);
    }

    @Then("the white king should still be on {string}")
    public void the_white_king_should_still_be_on(String square) {
        assertWhiteKingOn(transition.getToBoard(), square);
    }

    @Then("the turn should pass to Black")
    public void the_turn_should_pass_to_black() {
        assertEquals(Alliance.BLACK, transition.getToBoard().currentPlayer().getAlliance());
    }

    @Then("the turn should stay with White")
    public void the_turn_should_stay_with_white() {
        assertEquals(Alliance.WHITE, transition.getToBoard().currentPlayer().getAlliance());
    }

    private int toTile(String square) {
        return BoardUtils.INSTANCE.getCoordinateAtPosition(square);
    }

    private void assertWhiteKingOn(Board b, String square) {
        Piece piece = b.getPiece(toTile(square));
        assertNotNull(piece, "No piece found on " + square);
        assertEquals(Piece.PieceType.KING, piece.getPieceType(), "Piece on " + square + " is not a king");
        assertEquals(Alliance.WHITE, piece.getPieceAllegiance(), "King on " + square + " is not white");
    }
}
