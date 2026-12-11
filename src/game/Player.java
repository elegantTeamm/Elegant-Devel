package game;

import java.util.ArrayList;
import java.util.List;

import card.Card;
import chessPiece.Piece;

// 플레이어 (보관 카드, 잡은 말)
public class Player {
	public static final int MAX_HAND = 4;     // 보관 카드 최대 4장

	private int team;                          // Piece.WHITE 또는 Piece.BLACK
	private List<Card> hand = new ArrayList<>();       // 보관 카드
	private List<Piece> captured = new ArrayList<>();  // 내가 잡은 말

	public Player(int team) {
		this.team = team;
	}

	public int getTeam() { return team; }

	// ===== 보관 카드 =====
	public List<Card> getHand() { return hand; }

	public boolean isHandFull() {
		return hand.size() >= MAX_HAND;
	}

	// 보관함에 넣는다. 가득 차 있으면 넣지 않고 false
	public boolean addCard(Card card) {
		if (isHandFull()) {
			return false;
		}
		hand.add(card);
		return true;
	}

	public void removeCard(Card card) {
		hand.remove(card);
	}

	// ===== 잡은 말 =====
	public List<Piece> getCaptured() { return captured; }

	public void addCaptured(Piece p) {
		captured.add(p);
	}

	// 새 게임
	public void clear() {
		hand.clear();
		captured.clear();
	}
}