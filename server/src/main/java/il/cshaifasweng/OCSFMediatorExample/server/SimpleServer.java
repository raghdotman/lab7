package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.SubscribedClient;

import java.io.IOException;
import java.util.ArrayList;

public class SimpleServer extends AbstractServer {

	private static ArrayList<SubscribedClient> SubscribersList = new ArrayList<>();

	private char[][] board = new char[3][3];
	private char currentTurn = 'X';

	private ConnectionToClient playerX = null;
	private ConnectionToClient playerO = null;

	public SimpleServer(int port) {
		super(port);
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {

		if (msg instanceof Move) {
			Move move = (Move) msg;

			char playerSymbol;

			if (client.equals(playerX)) {
				playerSymbol = 'X';
			} else if (client.equals(playerO)) {
				playerSymbol = 'O';
			} else {
				return;
			}

			if (playerSymbol != currentTurn) {
				return;
			}

			int row = move.getRow();
			int col = move.getCol();

			if (board[row][col] != '\0') {
				return;
			}

			board[row][col] = currentTurn;

			char winner = currentTurn;

			if (checkWin(winner)) {
				GameState state =
						new GameState(board, currentTurn, winner + " won!");
				sendToAllClients(state);
				return;
			}

			if (currentTurn == 'X') {
				currentTurn = 'O';
			} else {
				currentTurn = 'X';
			}

			GameState state =
					new GameState(board, currentTurn,
							"Turn: " + currentTurn);

			sendToAllClients(state);

			return;
		}
		String msgString = msg.toString();

		if (msgString.startsWith("#warning")) {
			Warning warning = new Warning("Warning from server!");
			sendToOneClient(client, warning);
		}

		else if (msgString.startsWith("add client")) {
			SubscribedClient connection = new SubscribedClient(client);
			SubscribersList.add(connection);

			if (playerX == null) {
				playerX = client;

				sendToOneClient(client,
						new GameState(board, currentTurn,
								"Waiting for second player..."));
			}

			else if (playerO == null) {
				playerO = client;

				sendToOneClient(playerX,
						new GameState(board, currentTurn,
								"Game started. You are X. Your turn."));

				sendToOneClient(playerO,
						new GameState(board, currentTurn,
								"Game started. You are O. Wait for X."));
			}

			else {
				sendToOneClient(client,
						new GameState(board, currentTurn,
								"Game already has 2 players"));
			}
		}

			System.out.println("Client added. Total clients = "
					+ SubscribersList.size());
		}


	private void sendToOneClient(ConnectionToClient client, Object message) {
		try {
			client.sendToClient(message);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void sendToAllClients(Object message) {
		System.out.println("Sending to "
				+ SubscribersList.size()
				+ " clients");

		try {
			for (SubscribedClient subscribedClient : SubscribersList) {
				subscribedClient.getClient().sendToClient(message);
			}
		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}
	private boolean checkWin(char symbol) {

		for (int i = 0; i < 3; i++) {

			if (board[i][0] == symbol &&
					board[i][1] == symbol &&
					board[i][2] == symbol) {
				return true;
			}

			if (board[0][i] == symbol &&
					board[1][i] == symbol &&
					board[2][i] == symbol) {
				return true;
			}
		}

		if (board[0][0] == symbol &&
				board[1][1] == symbol &&
				board[2][2] == symbol) {
			return true;
		}

		if (board[0][2] == symbol &&
				board[1][1] == symbol &&
				board[2][0] == symbol) {
			return true;
		}

		return false;
	}
}