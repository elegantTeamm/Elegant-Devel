package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import card.*;
import chessPiece.King;
import chessPiece.Pawn;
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
	private int mateBlockedTeam = -1;                     // 추가 턴에 둔 수로는 이 팀을 체크메이트할 수 없음
	private Random random = new Random();                 // 카드 뽑기용

	// ===== 꺼내 쓰기 =====
	public Board getBoard() { return board; }
	public int getTurn() { return turn; }
	public boolean isKingOnly() { return kingOnly; }
	public boolean isNoCheckmate() { return noCheckmate; }   // 지금이 화장실 카드로 얻은 추가 턴인지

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
		// 방금 끝난 턴이 추가 턴이었으면, 그 수로 상대를 체크메이트할 수 없다
		if (noCheckmate) {
			mateBlockedTeam = otherTeam(turn);
		} else {
			mateBlockedTeam = -1;
		}

		for (Piece p : board.getPieces(turn)) {
			p.decreaseTurns();
		}
		board.decreaseWallTurns(turn);

		turn = otherTeam(turn);
		kingOnly = false;
		noCheckmate = false;

		if (skipNext[turn]) {
			skipNext[turn] = false;
			if (!isCheckmate(turn)) {        // 추가 턴이 되기 전에 이미 체크메이트면 건너뛰지 않고 그대로 끝난다
				turn = otherTeam(turn);      // 무조건 건너뜀
				noCheckmate = true;          // 카드로 얻은 추가 턴: 체크메이트 불가
			}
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
		if (king.hasShield()) {
			return false;   // 방어막이 있으면 공격받아도 잡히지 않음
		}
		for (Piece p : board.getPieces(otherTeam(team))) {
			if (p.isIce()) {
				continue;   // 얼음 걸린 말은 다음 턴에 못 움직이므로 위협이 아님
			}
			boolean[][] moves = getCandidates(p);
			if (moves[king.getRow()][king.getCol()]) {
				return true;
			}
		}
		return false;
	}

	// 말이 갈 수 있는 칸 (범인은 너야면 폰처럼). 체크는 아직 따지지 않음
	private boolean[][] getCandidates(Piece p) {
		if (p.isPawnOnly()) {
			Pawn fake = new Pawn(p.getTeam(), p.getRow(), p.getCol(), null);
			fake.setReverse(p.isReverse());
			fake.setNoForward(p.isNoForward());
			return fake.getMoves(board);
		}
		return p.getMoves(board);
	}

	// 실제로 둘 수 있는 칸: 둔 뒤에 자기 킹이 체크가 되는 칸은 뺀다
	// 상대 킹은 직접 잡을 수 없고, 추가 턴에는 체크메이트가 되는 칸도 뺀다
	public boolean[][] getLegalMoves(Piece p) {
		boolean[][] legal = new boolean[Board.SIZE][Board.SIZE];
		int team = p.getTeam();

		// 얼음, 무인도(킹만 이동)면 움직일 수 없음
		if (p.isIce()) {
			return legal;
		}
		if (kingOnly && team == turn && !(p instanceof King)) {
			return legal;
		}

		boolean[][] moves = getCandidates(p);
		int fromR = p.getRow();
		int fromC = p.getCol();
		for (int r = 0; r < Board.SIZE; r++) {
			for (int c = 0; c < Board.SIZE; c++) {
				if (!moves[r][c]) {
					continue;
				}
				Piece target = board.getPiece(r, c);
				if (target instanceof King) {
					continue;   // 킹은 잡는 말이 아니다. 게임은 체크메이트로만 끝난다
				}
				if (target != null && target.isEnemy(p) && target.hasShield()) {
					// 방어막에 막히면 판은 그대로 (방어막만 사라짐)
					legal[r][c] = !isCheck(team) && !isBlockedMate(team);
					continue;
				}
				// 실제로 둬 보고 체크인지 확인한 뒤 되돌린다
				Piece captured = board.move(p, r, c);
				legal[r][c] = !isCheck(team) && !isBlockedMate(team);
				board.setPiece(p, fromR, fromC);
				board.setPiece(captured, r, c);
			}
		}
		return legal;
	}

	// 추가 턴인 팀이 지금 판 그대로 턴을 끝내면 상대가 체크메이트가 되는지 (추가 턴에는 금지)
	private boolean isBlockedMate(int team) {
		if (!noCheckmate || team != turn) {
			return false;
		}
		int enemy = otherTeam(team);
		return isCheck(enemy) && !hasLegalMove(enemy);
	}

	// 그 팀에 둘 수 있는 수가 하나라도 있는지
	public boolean hasLegalMove(int team) {
		for (Piece p : board.getPieces(team)) {
			boolean[][] legal = getLegalMoves(p);
			for (int r = 0; r < Board.SIZE; r++) {
				for (int c = 0; c < Board.SIZE; c++) {
					if (legal[r][c]) {
						return true;
					}
				}
			}
		}
		return false;
	}

	// 체크메이트: 체크인데 둘 수가 없음 (추가 턴에 둔 수로는 불가)
	public boolean isCheckmate(int team) {
		if (team == mateBlockedTeam) {
			return false;
		}
		return isCheck(team) && !hasLegalMove(team);
	}

	// 무승부: 체크가 아닌데 둘 수가 없음(스테일메이트), 또는 양쪽 다 킹만 남음
	public boolean isDraw(int team) {
		if (board.getPieces(Piece.WHITE).size() == 1 && board.getPieces(Piece.BLACK).size() == 1
				&& board.findKing(Piece.WHITE) != null && board.findKing(Piece.BLACK) != null) {
			return true;
		}
		if (noCheckmate) {
			return false;   // 추가 턴에 둘 수가 없는 것은 무승부가 아니라 그냥 턴을 넘긴다
		}
		return !isCheck(team) && !hasLegalMove(team);
	}

	// ===== 카드 뽑기 =====
	// 이로운 80% (일반 65 / 희귀 25 / 전설 8 / 레전더리 2), 해로운 20% (위험 65 / 치명 25 / 절망 8 → 비율대로 정규화)
	public Card pickCard() {
		
		int grade;
		if (random.nextDouble() < 0.8) {
			grade = pickWeighted(new int[] { Card.NORMAL, Card.RARE, Card.EPIC, Card.LEGENDARY }, new double[] { 65, 25, 8, 2 });
		} else {
			grade = pickWeighted(new int[] { Card.DANGER, Card.FATAL, Card.DESPAIR }, new double[] { 65, 25, 8 });
		}
		List<Card> same = new ArrayList<>();
		for (Card c : allCards()) if (c.getGrade() == grade) same.add(c);
		return same.get(random.nextInt(same.size()));
	}

	private int pickWeighted(int[] values, double[] weights) {
		double sum = 0;
		for (double w : weights) sum += w;
		double x = random.nextDouble() * sum;
		for (int i = 0; i < values.length; i++) {
			x -= weights[i];
			if (x < 0) return values[i];
		}
		return values[values.length - 1];
	}

	public static List<Card> allCards() {
		List<Card> list = new ArrayList<>();
		list.add(new SneakStepCard());  list.add(new IceCard());       list.add(new MarchCard());
		list.add(new PawnReviveCard()); list.add(new PromotionCard()); list.add(new WallCard());
		list.add(new DemoteCard());     list.add(new SkipTurnCard());  list.add(new SacrificeCard());
		list.add(new ShieldCard());     list.add(new EarthquakeCard()); list.add(new HolePocketCard());
		list.add(new PawnRunawayCard()); list.add(new CastawayCard()); list.add(new BurnoutCard());
		list.add(new BetrayalCard());   list.add(new FallenQueenCard());
		return list;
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
		mateBlockedTeam = -1;
	}
}