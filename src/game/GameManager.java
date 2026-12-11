package game;

import chessPiece.Piece;

// 게임 진행 (턴, 카드 뽑기, 체크/체크메이트 판정)
public class GameManager {
	private Board board = new Board();
	private Player white = new Player(Piece.WHITE);
	private Player black = new Player(Piece.BLACK);
	private int turn = Piece.WHITE;                       // 지금 차례
	private boolean[] skipNext = new boolean[2];          // skipNext[팀]이 true면 그 팀의 다음 턴을 건너뜀

	// ===== 꺼내 쓰기 =====
	public Board getBoard() { return board; }
	public int getTurn() { return turn; }

	public Player getPlayer(int team) {
		if (team == Piece.WHITE) {
			return white;
		}
		return black;
	}

	public Player getCurrentPlayer() {
		return getPlayer(turn);
	}

	// 상대 플레이어
	public Player getOpponent(Player player) {
		return getPlayer(otherTeam(player.getTeam()));
	}

	private int otherTeam(int team) {
		if (team == Piece.WHITE) {
			return Piece.BLACK;
		}
		return Piece.WHITE;
	}

	// ===== 턴 =====

	// 무인도 표류, 잠깐만요 화장실 좀: 그 팀의 다음 턴을 건너뛴다
	public void setSkipNext(int team, boolean skip) {
		skipNext[team] = skip;
	}

	// 턴 넘기기: 효과 턴 줄이기 -> 차례 바꾸기 -> 건너뛸 차례면 한 번 더 바꾸기
	public void nextTurn() {
		for (Piece p : board.getPieces(turn)) {
			p.decreaseTurns();
		}
		board.decreaseWallTurns();

		turn = otherTeam(turn);

		if (skipNext[turn]) {
			skipNext[turn] = false;
			turn = otherTeam(turn);
		}
	}

	// ===== 체크 =====

	// team의 킹이 지금 공격받고 있는지
	public boolean isCheck(int team) {
		Piece king = board.findKing(team);
		if (king == null) {
			return false;
		}
		for (Piece p : board.getPieces(otherTeam(team))) {
			boolean[][] moves = p.getMoves(board);
			if (moves[king.getRow()][king.getCol()]) {
				return true;
			}
		}
		return false;
	}

	// ===== 새 게임 =====
	public void reset() {
		board.clear();
		white.clear();
		black.clear();
		turn = Piece.WHITE;
		skipNext = new boolean[2];
	}
}