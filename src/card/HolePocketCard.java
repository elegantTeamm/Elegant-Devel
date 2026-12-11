package card;

import java.util.List;
import java.util.Random;

import game.GameManager;
import game.Player;

// 구멍 난 주머니: 자신의 카드 하나를 무작위로 버린다
public class HolePocketCard extends BaseCard {

	public HolePocketCard() {
		super("구멍 난 주머니", DANGER, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		List<Card> hand = player.getHand();
		// 버릴 카드가 없으면 아무 일도 없음
		if (hand.size() == 0) {
			return;
		}
		Random random = new Random();
		int index = random.nextInt(hand.size());   // 0 ~ (카드 수-1)
		Card removed = hand.get(index);
		player.removeCard(removed);
	}
}