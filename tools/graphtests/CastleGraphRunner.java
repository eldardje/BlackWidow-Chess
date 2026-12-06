import com.chess.engine.board.*;
import com.chess.engine.player.*;
import com.chess.pgn.FenUtilities;
import java.nio.file.*;
import java.util.*;

/** Reads cases.tsv (id, fen, setup moves, side letter, ks move, qs move); prints traced path and castle outcomes. */
public class CastleGraphRunner {
    static int sq(String s){ return BoardUtils.INSTANCE.getCoordinateAtPosition(s); }
    static String status(Board b, String uci){
        Move m = Move.MoveFactory.createMove(b, sq(uci.substring(0,2)), sq(uci.substring(2,4)));
        if (m == MoveUtils.NULL_MOVE) return "NO_MOVE";
        if (!m.isCastlingMove()) return "NOT_CASTLE";
        return b.currentPlayer().makeMove(m).getMoveStatus().toString();
    }
    public static void main(String[] a) throws Exception {
        for (String line : Files.readAllLines(Paths.get(a[0]))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] f = line.split("\t", -1);
            GraphTrace.clear();
            Board b = FenUtilities.createGameFromFEN(f[1]);
            if (!f[2].isBlank()) for (String mv : f[2].trim().split(" ")) {
                Move m = Move.MoveFactory.createMove(b, sq(mv.substring(0,2)), sq(mv.substring(2,4)));
                MoveTransition t = b.currentPlayer().makeMove(m);
                if (!t.getMoveStatus().isDone()) throw new RuntimeException(f[0]+" setup move failed "+mv);
                b = t.getToBoard();
            }
            String path = GraphTrace.last(f[3]);
            String kingFirst = String.valueOf(b.currentPlayer().getPlayerKing().isFirstMove());
            System.out.println(f[0]+"\t"+path+"\t"+status(b,f[4])+"\t"+status(b,f[5])+"\t"+kingFirst);
        }
    }
}
