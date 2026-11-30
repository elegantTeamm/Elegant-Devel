package UI;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.*;
import javax.swing.*;

public class MainPanel extends JPanel {
	GameFrame win;
	
	JPanel board;
	JPanel[][] chess=new JPanel[16][16];
	
	ImageIcon nowBackground;
	
	
	JPanel PlayerWhite;
	JPanel PlayerBlack;
	//카드보관함
	JLabel[] whiteCards = new JLabel[4];  
	JLabel[] blackCards = new JLabel[4];
	//말 보관함
	JLabel[] whiteStorage = new JLabel[5];  
	JLabel[] blackStorage = new JLabel[5];
	
	public MainPanel(GameFrame win) {
		
		
		this.win = win;
		setLayout(null);
		
		ImageIcon backgroundWhite = new ImageIcon("images/blackback.png");
		ImageIcon backgroundBlack = new ImageIcon("images/whiteback.png");
		nowBackground=backgroundWhite; // 현재 턴의 배경을 저장
		
		initPlayerPanel();

		setFocusable(true);
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (e.getKeyChar() == ' ') {
					win.change("start");
				}
			}
			//if(체스판 들어오면 지우기)
		});
	}
	void initPlayerPanel() {}
	
		void initBoard() { }
		
		
		public void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(nowBackground.getImage(),0,0, getWidth(),getHeight(),this);
		}
}