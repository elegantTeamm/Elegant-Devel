package card;

import java.awt.Image;

import game.GameManager;
import game.Player;

public interface Card {
	// 등급 상수
	int NORMAL = 0;      // 일반
	int RARE = 1;        // 희귀
	int EPIC = 2;        // 전설
	int LEGENDARY = 3;   // 레전더리
	int DANGER = 4;      // 위험
	int FATAL = 5;       // 치명
	int DESPAIR = 6;     // 절망

	String getName();
	int getGrade();
	boolean isNow();     // true = 즉시 발동, false = 보관
	Image getImage();
	void use(GameManager gm, Player player);
}
