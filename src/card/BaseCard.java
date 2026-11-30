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

	public String getName() { return name; }
	public int getGrade() { return grade; }
	public boolean isNow() { return now; }
	public Image getImage() { return image; }

	public abstract void use(GameManager gm, Player player);
}
