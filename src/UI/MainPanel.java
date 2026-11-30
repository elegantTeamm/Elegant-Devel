package UI;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MainPanel extends JPanel {
	GameFrame win;

	// 체스판 위치/크기 (board.png 680x680을 0.9배로 축소해서 사용)
	static final int BOARD_X = 30;        // 체스판 이미지 x 위치 (왼쪽)
	static final int BOARD_Y = 40;        // 체스판 이미지 y 위치
	static final int BOARD_SIZE = 612;    // 체스판 이미지 전체 크기 (테두리 포함)
	static final int BOARD_BORDER = 18;   // 이미지 테두리 두께 (원본 20px * 0.9)
	static final int CELL_SIZE = 36;      // 칸 하나 크기 (원본 40px * 0.9)

	// 플레이어 패널 위치/크기 (체스판 오른쪽, 위: 백 / 아래: 흑)
	static final int PANEL_X = 670;
	static final int PANEL_W = 380;
	static final int PANEL_H = 220;
	static final int WHITE_PANEL_Y = 70;
	static final int BLACK_PANEL_Y = 370;

	JLabel boardImage;   //체스판 이미지 (한 장으로 크게)
	JPanel board;        //이미지 위에 겹쳐지는 16x16 투명 칸
	JPanel[][] chess=new JPanel[16][16];

	
	JLabel[][] effectLabel = new JLabel[16][16];  //효과
	JLabel[][] pieceLabel = new JLabel[16][16];    //체스 말


	ImageIcon backgroundWhite;   //백 턴 배경
	ImageIcon backgroundBlack;   //흑 턴 배경
	ImageIcon nowBackground;     //현재 턴 배경


	JPanel PlayerWhite;    //백 플레이어 패널
	JPanel PlayerBlack;    //흑 플레이어 패널
	//카드보관함
	JLabel[] whiteCards = new JLabel[4];
	JLabel[] blackCards = new JLabel[4];
	//말 보관함
	JLabel[] whiteStorage = new JLabel[5];
	JLabel[] blackStorage = new JLabel[5];

	public MainPanel(GameFrame win) {

		this.win = win;
		setLayout(null);

		backgroundWhite = new ImageIcon("images/whiteback.png");
		backgroundBlack = new ImageIcon("images/blackback.png");
		nowBackground=backgroundWhite; // 현재 턴의 배경을 저장

		initPlayerPanel();
		initBoard();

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


	void initPlayerPanel() {
		 PlayerWhite = new JPanel();
		 PlayerBlack = new JPanel(); 
		  
		 PlayerWhite.setLayout(null); 
		 PlayerBlack.setLayout(null);
		  
		PlayerWhite.setBounds(PANEL_X, WHITE_PANEL_Y, PANEL_W, PANEL_H);
		PlayerBlack.setBounds(PANEL_X, BLACK_PANEL_Y, PANEL_W, PANEL_H);

		//player패널 상태 함수
		PlayerPanelsetting(PlayerWhite, whiteCards, whiteStorage);
		PlayerPanelsetting(PlayerBlack, blackCards, blackStorage);

		add(PlayerWhite);
		add(PlayerBlack);
	}

	

	//player패널에 카드,보관 말 저장
	void PlayerPanelsetting(JPanel playerPanel, JLabel card[], JLabel pieceStorage[]) {

		// 카드 보관함 4칸
		for(int i=0; i<card.length; i++) {
			 card[i] = new JLabel();  
			card[i].setBounds(110 + i * 64, 52, 56, 72);
			playerPanel.add(card[i]);
		}

		// 말 보관함 5칸
		for (int j = 0; j < pieceStorage.length; j++) {
			pieceStorage[j] = new JLabel();
			pieceStorage[j].setBounds(110 + j * 52, 144, 46, 46);
			playerPanel.add(pieceStorage[j]);
		}
	}


	//체스판 모양
	void initBoard() {
		// 1) 16x16 투명 칸 (말/효과 표시용) - 이미지 테두리 안쪽에 맞춤
		board = new JPanel();
		board.setLayout(new GridLayout(16,16));
		board.setOpaque(false);
		board.setBounds(BOARD_X + BOARD_BORDER, BOARD_Y + BOARD_BORDER, CELL_SIZE * 16, CELL_SIZE * 16);

		for(int i=0; i<16; i++) {
			for(int j=0; j<16; j++) {
				chess[i][j]= new JPanel();
				chess[i][j].setLayout(null);
				chess[i][j].setOpaque(false);

				pieceLabel[i][j] =  new JLabel();
				effectLabel[i][j] = new JLabel();

				pieceLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);
				effectLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);

				chess[i][j].add(pieceLabel[i][j]);
				chess[i][j].add(effectLabel[i][j]);

				board.add(chess[i][j]);
			}
		}

		// 2) 체스판 이미지 한 장 (크기에 맞게 축소)
		Image img = new ImageIcon("images/board.png").getImage()
				.getScaledInstance(BOARD_SIZE, BOARD_SIZE, Image.SCALE_SMOOTH);
		boardImage = new JLabel(new ImageIcon(img));
		boardImage.setBounds(BOARD_X, BOARD_Y, BOARD_SIZE, BOARD_SIZE);

		add(board);
		add(boardImage);
	}


	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(nowBackground.getImage(),0,0, getWidth(),getHeight(),this);
	}
}
