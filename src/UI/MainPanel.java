package UI;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MainPanel extends JPanel {
	GameFrame win;
	
	JPanel board;
	JPanel[][] chess=new JPanel[16][16];
	
	
	JLabel[][] floorLabel = new JLabel[16][16];   //바닥
	JLabel[][] effectLabel = new JLabel[16][16];  //효과
	JLabel[][] pieceLabel = new JLabel[16][16];    //체스 말
	
	
	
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
	
		void initBoard() { 
			board = new JPanel();
			board.setLayout(new GridLayout(16,16));
			board.setBounds(20,20,20,20);
			
			for(int i=0; i<16; i++) {
				for(int j=0; j<16; j++) {
					chess[i][j]= new JPanel();
					chess[i][j].setLayout(null);
					}
				}
			//바닥 색
			//if((i+j)%2==0
		}
		
		
		public void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(nowBackground.getImage(),0,0, getWidth(),getHeight(),this);
		}
}