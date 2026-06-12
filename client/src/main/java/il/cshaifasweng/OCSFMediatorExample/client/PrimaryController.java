package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;

public class PrimaryController {

	@FXML private Label statusLabel;

	@FXML private Button btn00;
	@FXML private Button btn01;
	@FXML private Button btn02;
	@FXML private Button btn10;
	@FXML private Button btn11;
	@FXML private Button btn12;
	@FXML private Button btn20;
	@FXML private Button btn21;
	@FXML private Button btn22;

	@FXML
	void cellClicked(ActionEvent event) {
		Button clickedButton = (Button) event.getSource();

		int row = -1;
		int col = -1;

		if (clickedButton == btn00) { row = 0; col = 0; }
		else if (clickedButton == btn01) { row = 0; col = 1; }
		else if (clickedButton == btn02) { row = 0; col = 2; }
		else if (clickedButton == btn10) { row = 1; col = 0; }
		else if (clickedButton == btn11) { row = 1; col = 1; }
		else if (clickedButton == btn12) { row = 1; col = 2; }
		else if (clickedButton == btn20) { row = 2; col = 0; }
		else if (clickedButton == btn21) { row = 2; col = 1; }
		else if (clickedButton == btn22) { row = 2; col = 2; }

		try {
			SimpleClient.getClient().sendToServer(new Move(row, col));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@FXML
	void initialize() {
		EventBus.getDefault().register(this);
		statusLabel.setText("Game started");

		try {
			SimpleClient.getClient().sendToServer("add client");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Subscribe
	public void onGameState(GameState state) {
		Platform.runLater(() -> {
			statusLabel.setText(state.getStatus());

			char[][] board = state.getBoard();

			btn00.setText(board[0][0] == '\0' ? "" : String.valueOf(board[0][0]));
			btn01.setText(board[0][1] == '\0' ? "" : String.valueOf(board[0][1]));
			btn02.setText(board[0][2] == '\0' ? "" : String.valueOf(board[0][2]));

			btn10.setText(board[1][0] == '\0' ? "" : String.valueOf(board[1][0]));
			btn11.setText(board[1][1] == '\0' ? "" : String.valueOf(board[1][1]));
			btn12.setText(board[1][2] == '\0' ? "" : String.valueOf(board[1][2]));

			btn20.setText(board[2][0] == '\0' ? "" : String.valueOf(board[2][0]));
			btn21.setText(board[2][1] == '\0' ? "" : String.valueOf(board[2][1]));
			btn22.setText(board[2][2] == '\0' ? "" : String.valueOf(board[2][2]));
		});
	}
}