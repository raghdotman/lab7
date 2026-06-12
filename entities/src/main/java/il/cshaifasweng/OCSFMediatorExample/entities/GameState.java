package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private char[][] board;
    private char currentTurn;
    private String status;

    public GameState(char[][] board, char currentTurn, String status) {
        this.board = board;
        this.currentTurn = currentTurn;
        this.status = status;
    }

    public char[][] getBoard() {
        return board;
    }

    public char getCurrentTurn() {
        return currentTurn;
    }

    public String getStatus() {
        return status;
    }
}