package chessPiece;

import java.awt.Image;

import game.Board;

// 모든 체스 말의 부모 클래스.
public abstract class Piece {
	public static final int BOARD_SIZE = 16;

	// 팀 상수
	public static final int WHITE = 0;   // 백
	public static final int BLACK = 1;   // 흑

	protected int team;              // WHITE 또는 BLACK
	protected int row, col;         // 판 위치
	protected Image image;          // 말 이미지

	// 카드 효과 상태
	protected int iceTurns;         // 얼음! 남은 턴 (0이면 해제)
	protected int pawnOnlyTurns;    // 범인은 너야 남은 턴 (0이면 해제)
	protected boolean noForward;    // 총파업 (true = 전진 불가)
	protected boolean hasShield;    // 천사의 가호 (true = 공격 1회 막음)
	protected boolean isReverse;    // 마리오네트 (true = 이동 방향 반대)
	protected boolean isPuppet = false;   // 마리오네트로 넘어온 폰 (아이콘 표시용)

	protected Piece(int team, int row, int col, Image image) {
		this.team = team;
		this.row = row;
		this.col = col;
		this.image = image;
	}

	// 갈 수 있는 칸만 true인 boolean[16][16]을 돌려준다.
	public abstract boolean[][] getMoves(Board board);

	// ===== 위치 =====
	public void setPosition(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public int getRow() { return row; }
	public int getCol() { return col; }

	// ===== 팀 =====
	public int getTeam() { return team; }
	public void setTeam(int team) { this.team = team; }   // 마리오네트로 소속이 바뀔 때

	public boolean isEnemy(Piece other) {
		return other != null && other.team != this.team;
	}

	// ===== 이미지 =====
	public Image getImage() { return image; }
	public void setImage(Image image) { this.image = image; }

	// ===== 얼음! =====
	public boolean isIce() { return iceTurns > 0; }
	public void setIceTurns(int turns) { this.iceTurns = turns; }

	// ===== 범인은 너야 =====
	public boolean isPawnOnly() { return pawnOnlyTurns > 0; }
	public void setPawnOnlyTurns(int turns) { this.pawnOnlyTurns = turns; }

	// ===== 총파업 =====
	public boolean isNoForward() { return noForward; }
	public void setNoForward(boolean noForward) { this.noForward = noForward; }

	// ===== 천사의 가호 =====
	public boolean hasShield() { return hasShield; }
	public void setShield(boolean hasShield) { this.hasShield = hasShield; }

	// ===== 마리오네트 =====
	public boolean isReverse() { return isReverse; }
	public void setReverse(boolean isReverse) { this.isReverse = isReverse; }
	public boolean isPuppet() { return isPuppet; }
	public void setPuppet(boolean puppet) { this.isPuppet = puppet; }

	/* 턴이 끝날 때 호출: 남은 턴이 있는 효과를 1씩 줄인다. */
	public void decreaseTurns() {
		if (iceTurns > 0) iceTurns--;
		if (pawnOnlyTurns > 0) pawnOnlyTurns--;
	}

	/* 판 범위 안인지 확인 (자식 클래스의 getMoves에서 사용) */
	protected static boolean inBoard(int r, int c) {
		return r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE;
	}
}
