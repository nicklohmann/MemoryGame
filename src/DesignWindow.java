/*
 * Author: Nick Lohmann
 * Date: 12/2/26
 * Memory Game Project
 */

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class DesignWindow implements Runnable{
	JFrame jFrame;
	FlowLayout flowLayout;
	JButton jBtnStartGame, jBtnStopGame, jBtnCheckAnswer;
	JLabel jLblN1, jLblN2, jLblN3, jLblN4, jLblResult;
	JTextField jTxtUserInput;
	JPanel jPnlNumbers, jPnlInput, jPnlCheck, jPnlStartStop;
	Thread t;

	Game game; 
	GameInvoker invoker;
	Command startCommand, stopCommand, incrementCommand, decrementCommand;

	DesignWindow(){

		game = new Game();
		invoker = new GameInvoker();
		startCommand = new StartGameCommand(game);
		stopCommand = new StopGameCommand(game);
		incrementCommand = new IncrementScoreCommand(game);
		decrementCommand = new DecrementScoreCommand(game);

		t = new Thread(this, "Memory Game");
		jFrame = new JFrame("Memory Game");
		flowLayout = new FlowLayout();
		jFrame.setLayout(new GridLayout(5, 1));
		jPnlNumbers = new JPanel(flowLayout);
		jPnlInput = new JPanel(flowLayout);
		jPnlCheck = new JPanel(flowLayout);
		jPnlStartStop = new JPanel(flowLayout);

		jLblN1 = new JLabel("N1");
		jLblN1.setFont(new Font("Dialog", Font.BOLD, 30));
		jLblN2 = new JLabel("N2");
		jLblN2.setFont(new Font("Dialog", Font.BOLD, 30));

		jLblN3 = new JLabel("N3");
		jLblN3.setFont(new Font("Dialog", Font.BOLD, 30));

		jLblN4 = new JLabel("N4");
		jLblN4.setFont(new Font("Dialog", Font.BOLD, 30));

		jPnlNumbers.add(jLblN1);
		jPnlNumbers.add(jLblN2);
		jPnlNumbers.add(jLblN3);
		jPnlNumbers.add(jLblN4);
		jFrame.add(jPnlNumbers);

		jTxtUserInput = new JTextField();
		jTxtUserInput.setFont(new Font("Dialog", Font.BOLD, 30));
		jTxtUserInput.setColumns(15);
		jPnlInput.add(jTxtUserInput);
		jFrame.add(jPnlInput);

		jBtnStartGame = new JButton("Start Game");
		jBtnStartGame.setFont(new Font("Dialog", Font.BOLD, 30));
		jBtnStartGame.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (game.isStarted()) {
					jLblResult.setText("Game is already started!");
					return;
				}
				invoker.setCommand(startCommand);
				invoker.pressButton();
				jTxtUserInput.setText("");
				jLblResult.setText("Game is Started");

				t = new Thread(DesignWindow.this, "Memory Game");
				t.start();
			}
		});

		jBtnStopGame = new JButton("Stop Game");
		jBtnStopGame.setFont(new Font("Dialog", Font.BOLD, 30));
		jBtnStopGame.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (!game.isStarted()) {
					jLblResult.setText("Game is not started yet!");
					return;
				}
				stopGame("Game Stopped. " + game.getResultText());
			}
		});

		jBtnCheckAnswer = new JButton("Check Answer");
		jBtnCheckAnswer.setFont(new Font("Dialog", Font.BOLD, 30));
		jBtnCheckAnswer.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (!game.isStarted()) {
					jLblResult.setText("Click Start Game first!");
					return;
				}
				String input = jTxtUserInput.getText();
				if (!game.isValidFormat(input)) {
					jLblResult.setText("Enter 4 numbers like 1,2,3,4");
					return;
				}
				if (game.isAnswered()) {
					jLblResult.setText("Already answered, wait for new numbers");
					return;
				}

				if (game.isCorrect(input)) {
					invoker.setCommand(incrementCommand);
					invoker.pressButton();
					game.setAnswered(true);
					jLblResult.setText("Correct! " + game.getResultText());
				} else {
					invoker.setCommand(decrementCommand);
					invoker.pressButton();
					jLblResult.setText("Wrong! " + game.getResultText());
				}
				jTxtUserInput.setText("");

				if (game.hasWon()) {
					stopGame("You Win! " + game.getResultText());
				} else if (game.isTimeUp()) {
					stopGame("Time is up, You Lose! " + game.getResultText());
				}
			}
		});
		jPnlCheck.add(jBtnCheckAnswer);
		jFrame.add(jPnlCheck);
		jPnlStartStop.add(jBtnStartGame);
		jPnlStartStop.add(jBtnStopGame);
		jFrame.add(jPnlStartStop);

		jLblResult = new JLabel("Game Status Displayed Here");
		jLblResult.setFont(new Font("Dialog", Font.BOLD, 24));
		jLblResult.setHorizontalAlignment(SwingConstants.CENTER);
		jFrame.add(jLblResult);

		jFrame.setSize(650,380);
		jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		jFrame.setVisible(true);
	}

	private void stopGame(String message) {
		invoker.setCommand(stopCommand);
		invoker.pressButton();
		t.interrupt();
		showNumbers("N1", "N2", "N3", "N4");
		jLblResult.setText(message);
	}

	private void showNumbers(String a, String b, String c, String d) {
		jLblN1.setText(a);
		jLblN2.setText(b);
		jLblN3.setText(c);
		jLblN4.setText(d);
	}

	@Override
	public void run() {
		try {
			while (game.isStarted()) {
				game.generateNumbers();
				int[] numbers = game.getNumbers();
				showNumbers(Integer.toString(numbers[0]), Integer.toString(numbers[1]),
						Integer.toString(numbers[2]), Integer.toString(numbers[3]));

				for (int i = 0; i < 10; i++) {
					if (i == 5) {
						showNumbers(" ", " ", " ", " ");
					}
					Thread.sleep(1000);
					if (!game.isStarted()) {
						return;
					}
					if (game.isTimeUp()) {
						invoker.setCommand(stopCommand);
						invoker.pressButton();
						showNumbers("N1", "N2", "N3", "N4");
						jLblResult.setText("Time is up, You Lose! Score: " + game.getScore());
						return;
					}
				}
			}
		} catch (InterruptedException e) {
		}
	}

}
