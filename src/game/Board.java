package game;

import java.util.ArrayList;
import java.util.List;

import chessPiece.King;
import chessPiece.Piece;

// 체스판 데이터 (말 위치, 카드 칸, 성벽)
// 판의 "상태"만 들고 있다. 규칙 판단(체크, 보호막, 카드 발동 등)은 GameManager 가 한다.
// 행(row) 0 = 맨 위(흑 쪽), 15 = 맨 아래(백 쪽). 열(col) 0 = 왼쪽.
public class Board {
	public static final int SIZE = Piece.BOARD_SIZE; // 16

	private Piece[][] map = new Piece[SIZE][SIZE];       // 빈 칸은 null
	private boolean[][] cardCell = new boolean[SIZE][SIZE]; // 아직 안 밟은 숨은 발판
	private int[][] wallTurns = new int[SIZE][SIZE];     // 성벽 남은 턴 (0 = 성벽 없음)
	private int[][] wallEnemy = new int[SIZE][SIZE];     // 성벽이 막는 상대 팀 (이 팀의 턴이 끝날 때만 줄어든다)

	// ===== 범위 =====

	public static boolean inBoard(int r, int c) {
		return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
	}

	// ===== 말 =====

	// 그 칸의 말. 비었거나 판 밖이면 null
	public Piece getPiece(int r, int c) {
		if (!inBoard(r, c)) return null;
		return map[r][c];
	}

	public boolean isEmpty(int r, int c) {
		return inBoard(r, c) && map[r][c] == null;
	}

	// 말을 그 칸에 놓는다 (시작 배치, 폰 부활 등). 말의 위치도 같이 바꾼다.
	public void setPiece(Piece p, int r, int c) {
		map[r][c] = p;
		if (p != null) p.setPosition(r, c);
	}

	// 그 칸의 말을 판에서 뺀다 (카드 효과로 제거 등). 빠진 말을 돌려준다.
	public Piece removePiece(int r, int c) {
		if (!inBoard(r, c)) return null;
		Piece p = map[r][c];
		map[r][c] = null;
		return p;
	}

	// 말을 (r, c)로 옮긴다. 상대 말이 있었으면 잡고, 잡힌 말을 돌려준다 (없으면 null).
	// 이동 가능 여부(getMoves), 보호막 처리는 부르기 전에 GameManager 가 확인한다.
	public Piece move(Piece p, int r, int c) {
		Piece captured = map[r][c];
		map[p.getRow()][p.getCol()] = null;
		map[r][c] = p;
		p.setPosition(r, c);
		return captured;
	}

	// 그 팀의 판 위 말 전부
	public List<Piece> getPieces(int team) {
		List<Piece> list = new ArrayList<>();
		for (int r = 0; r < SIZE; r++)
			for (int c = 0; c < SIZE; c++)
				if (map[r][c] != null && map[r][c].getTeam() == team)
					list.add(map[r][c]);
		return list;
	}

	// 그 팀의 킹. 없으면 null (카드로 사라진 경우)
	public Piece findKing(int team) {
		for (Piece p : getPieces(team))
			if (p instanceof King) return p;
		return null;
	}

	// ===== 카드 칸 (숨은 발판) =====

	public void setCardCell(int r, int c, boolean on) {
		cardCell[r][c] = on;
	}

	// 아직 안 밟은 카드 칸인지
	public boolean isCardCell(int r, int c) {
		return inBoard(r, c) && cardCell[r][c];
	}

	// 카드 칸을 밟았을 때 호출: 사용한 칸으로 바꾼다. 카드 칸이었으면 true
	public boolean useCardCell(int r, int c) {
		if (!isCardCell(r, c)) return false;
		cardCell[r][c] = false;
		return true;
	}

	// ===== 성벽 =====

	// 성벽 카드: 그 칸을 turns 턴 동안 막는다
	// enemyTeam: 성벽을 세운 사람의 상대 팀. 이 팀의 턴을 turns 번 막는다
	public void setWall(int r, int c, int turns, int enemyTeam) {
		wallTurns[r][c] = turns;
		wallEnemy[r][c] = enemyTeam;
	}

	// 성벽이 있는 칸인지. 말은 들어가거나 지나갈 수 없다 (나이트는 넘어갈 수 있음)
	public boolean isWall(int r, int c) {
		return inBoard(r, c) && wallTurns[r][c] > 0;
	}

	public int getWallTurns(int r, int c) {
		return inBoard(r, c) ? wallTurns[r][c] : 0;
	}

	// 턴이 끝날 때 GameManager 가 호출: 방금 턴을 끝낸 팀을 막던 성벽만 남은 턴을 1 줄인다
	public void decreaseWallTurns(int endedTeam) {
		for (int r = 0; r < SIZE; r++)
			for (int c = 0; c < SIZE; c++)
				if (wallTurns[r][c] > 0 && wallEnemy[r][c] == endedTeam) wallTurns[r][c]--;
	}

	// ===== 초기화 =====

	// 판을 전부 비운다 (다시 시작)
	public void clear() {
		map = new Piece[SIZE][SIZE];
		cardCell = new boolean[SIZE][SIZE];
		wallTurns = new int[SIZE][SIZE];
		wallEnemy = new int[SIZE][SIZE];
	}
}
