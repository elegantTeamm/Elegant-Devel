package game;

import chessPiece.Piece;

// 게임 진행 (턴, 카드 뽑기, 체크/체크메이트 판정)
public class GameManager {
	private Board board = new Board();
	private Player white = new Player(Piece.WHITE);
	private Player black = new Player(Piece.BLACK);
	private int turn = Piece.WHITE;                       // 지금 차례

	private boolean[] skipNext = new boolean[2];          // 화장실 카드: 그 팀의 다음 턴을 무조건 건너뜀
	private boolean[] castaway = new boolean[2];          // 무인도 표류: 건너뜀, 단 체크면 킹만 움직임
	private boolean kingOnly = false;                     // 이번 턴은 킹만 움직일 수 있음
	private boolean noCheckmate = false;                  // 이번 턴(추가 턴)은 체크메이트 불가

	// ===== 꺼내 쓰기 =====
	public Board getBoard() { return board; }
	public int getTurn() { return turn; }
	public boolean isKingOnly() { return kingOnly; }
	public boolean isNoCheckmate() { return noCheckmate; }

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

	// 잠깐만요 화장실 좀: 그 팀의 다음 턴을 무조건 건너뛴다
	public void setSkipNext(int team, boolean skip) {
		skipNext[team] = skip;
	}

	// 무인도 표류: 그 팀의 다음 턴을 건너뛴다 (체크 상태면 킹만 움직임)
	public void setCastaway(int team, boolean on) {
		castaway[team] = on;
	}

	// 턴 넘기기: 효과 턴 줄이기 -> 차례 바꾸기 -> 건너뛸 차례면 처리
	public void nextTurn() {
		for (Piece p : board.getPieces(turn)) {
			p.decreaseTurns();
		}
		board.decreaseWallTurns();

		turn = otherTeam(turn);
		kingOnly = false;
		noCheckmate = false;

		if (skipNext[turn]) {
			skipNext[turn] = false;
			turn = otherTeam(turn);          // 무조건 건너뜀
			noCheckmate = true;              // 카드로 얻은 추가 턴: 체크메이트 불가
		} else if (castaway[turn]) {
			castaway[turn] = false;
			if (isCheck(turn)) {
				kingOnly = true;             // 체크 상태면 건너뛰지 않고 킹만 움직임
			} else {
				turn = otherTeam(turn);      // 아니면 건너뜀
			}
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
		castaway = new boolean[2];
		kingOnly = false;
		noCheckmate = false;
	}
}