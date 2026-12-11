package card;

import java.awt.Image;

import game.GameManager;
import game.Player;

public abstract class BaseCard implements Card {
	protected String name;
	protected int grade;
	protected boolean now;
	protected Image image;

	protected BaseCard(String name, int grade, boolean now) {
		this.name = name;
		this.grade = grade;
		this.now = now;
	}
	
	@Override
	public boolean isTwoStep() {
		return false;
	}

	@Override
	public boolean canTarget2(GameManager gm, Player player, int r1, int c1, int r2, int c2) {
		return false;
	}

	@Override
	public void useOn2(GameManager gm, Player player, int r1, int c1, int r2, int c2) {
	}

	@Override
	public boolean isOpponentPick() {
		return false;
	}
	
	public String getName() { return name; }
	public int getGrade() { return grade; }
	public boolean isNow() { return now; }
	public Image getImage() { return image; }
	public boolean isReady() { return true; }   // 구현 안 된 카드는 false로 덮어씀

	// 대상이 필요 없는 카드: use(gm, player)로 바로 발동
	public void use(GameManager gm, Player player) { }

	// 대상이 필요한 카드는 아래 세 개를 덮어쓴다 (기본값: 대상 없음)
	public int getTargetType() { return TARGET_NONE; }

	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		return false;
	}

	public void useOn(GameManager gm, Player player, int r, int c) { }
}