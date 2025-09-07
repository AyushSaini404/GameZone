package com.muskaanalag.gamezone;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class MainActivity extends AppCompatActivity {

    ScrollView scrollView;

    ImageView ticTacToeImage, rockPaperImage, puzzleImage, dotsBoxesImage;
    LinearLayout ticTacToeLayout, rockPaperLayout, puzzleLayout, dotsBoxesLayout;

    Button backButton1, backButton2, backButton3, backButton4;

    Button[] tttButtons = new Button[9];
    char[] board = new char[9];
    boolean playerTurn = true;
    boolean gameOver = false;

//    ROCK PAPER SCISSORS
    ImageView rockButton, paperButton, scissorsButton;
    TextView userChoiceText, aiChoiceText, rpsResultText;


//    SLIDING PUZZLE
    ImageView[] tiles = new ImageView[16];
    int emptyTileIndex = 15;
    int[] tileImages = {
            R.drawable.one, R.drawable.two, R.drawable.three, R.drawable.four,
            R.drawable.five, R.drawable.six, R.drawable.seven, R.drawable.eight,
            R.drawable.nine, R.drawable.ten, R.drawable.eleven, R.drawable.twelve,
            R.drawable.thirteen, R.drawable.fourteen, R.drawable.fifteen, 0 // empty
    };
    float x1, x2, y1, y2;

    private int moveCount = 0;
    private TextView moveCountTextView;

    private int getDrawableForNumber(int number) {
        switch (number) {
            case 1: return R.drawable.one;
            case 2: return R.drawable.two;
            case 3: return R.drawable.three;
            case 4: return R.drawable.four;
            case 5: return R.drawable.five;
            case 6: return R.drawable.six;
            case 7: return R.drawable.seven;
            case 8: return R.drawable.eight;
            case 9: return R.drawable.nine;
            case 10: return R.drawable.ten;
            case 11: return R.drawable.eleven;
            case 12: return R.drawable.twelve;
            case 13: return R.drawable.thirteen;
            case 14: return R.drawable.fourteen;
            case 15: return R.drawable.fifteen;
            default: return 0;
        }

    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ticTacToeImage = findViewById(R.id.ticTacToeImage);
        rockPaperImage = findViewById(R.id.rockPaperImage);
        puzzleImage = findViewById(R.id.puzzleImage);

        scrollView = findViewById(R.id.scrollView);

        ticTacToeLayout = findViewById(R.id.ticTacToeLayout);
        rockPaperLayout = findViewById(R.id.rockPaperLayout);
        puzzleLayout = findViewById(R.id.puzzleLayout);

        backButton1 = findViewById(R.id.backButton1);
        backButton2 = findViewById(R.id.backButton2);
        backButton3 = findViewById(R.id.backButton3);

        ticTacToeImage.setOnClickListener(v -> showLayout(ticTacToeLayout));
        rockPaperImage.setOnClickListener(v -> showLayout(rockPaperLayout));
        puzzleImage.setOnClickListener(v -> showLayout(puzzleLayout));

        backButton1.setOnClickListener(v -> showMainMenu());
        backButton2.setOnClickListener(v -> showMainMenu());
        backButton3.setOnClickListener(v -> showMainMenu());

//        ROCK PAPER SCISSORS

        rockButton = findViewById(R.id.rockButton);
        paperButton = findViewById(R.id.paperButton);
        scissorsButton = findViewById(R.id.scissorsButton);
        userChoiceText = findViewById(R.id.userChoiceText);
        aiChoiceText = findViewById(R.id.aiChoiceText);
        rpsResultText = findViewById(R.id.rpsResultText);

        rockButton.setOnClickListener(v -> playRPS("Rock"));
        paperButton.setOnClickListener(v -> playRPS("Paper"));
        scissorsButton.setOnClickListener(v -> playRPS("Scissors"));

//        SLIDING PUZZLE

        tiles[0] = findViewById(R.id.tile1);
        tiles[1] = findViewById(R.id.tile2);
        tiles[2] = findViewById(R.id.tile3);
        tiles[3] = findViewById(R.id.tile4);
        tiles[4] = findViewById(R.id.tile5);
        tiles[5] = findViewById(R.id.tile6);
        tiles[6] = findViewById(R.id.tile7);
        tiles[7] = findViewById(R.id.tile8);
        tiles[8] = findViewById(R.id.tile9);
        tiles[9] = findViewById(R.id.tile10);
        tiles[10] = findViewById(R.id.tile11);
        tiles[11] = findViewById(R.id.tile12);
        tiles[12] = findViewById(R.id.tile13);
        tiles[13] = findViewById(R.id.tile14);
        tiles[14] = findViewById(R.id.tile15);
        tiles[15] = findViewById(R.id.tile16);

        for (int i = 0; i < 16; i++) {
            if (tileImages[i] != 0) {
                tiles[i].setImageResource(tileImages[i]);
            } else {
                tiles[i].setImageDrawable(null);
            }
        }

        for (int i = 0; i < 16; i++) {
            final int index = i;

            tiles[i].setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        x1 = event.getX();
                        y1 = event.getY();
                        return true;

                    case MotionEvent.ACTION_UP:
                        x2 = event.getX();
                        y2 = event.getY();

                        float deltaX = x2 - x1;
                        float deltaY = y2 - y1;

                        String direction = "";

                        if (Math.abs(deltaX) > Math.abs(deltaY)) {
                            if (Math.abs(deltaX) > 100) {
                                direction = (deltaX > 0) ? "RIGHT" : "LEFT";
                            }
                        } else {
                            if (Math.abs(deltaY) > 100) {
                                direction = (deltaY > 0) ? "DOWN" : "UP";
                            }
                        }

                        handleSwipe(index, direction);
                        return true;
                }
                return false;
            });
        }


        Button shuffleBtn = findViewById(R.id.resetButton);
        shuffleBtn.setOnClickListener(v -> shuffleTiles());
        moveCountTextView = findViewById(R.id.moveCountTextView);

    }

    private void showLayout(LinearLayout layoutToShow) {
        scrollView.setVisibility(View.GONE);
        ticTacToeLayout.setVisibility(View.GONE);
        rockPaperLayout.setVisibility(View.GONE);
        puzzleLayout.setVisibility(View.GONE);

        layoutToShow.setVisibility(View.VISIBLE);

        if (layoutToShow == ticTacToeLayout) {
            layoutToShow.post(() -> {
                initTicTacToeGrid();
                resetGame();
            });
        }
    }

    private void showMainMenu() {
        scrollView.setVisibility(View.VISIBLE);
        ticTacToeLayout.setVisibility(View.GONE);
        rockPaperLayout.setVisibility(View.GONE);
        puzzleLayout.setVisibility(View.GONE);
    }

//    TIC TAC TOE
    private void initTicTacToeGrid() {
        for (int i = 0; i < 9; i++) {
            String buttonID = "btn" + i;
            int resID = getResources().getIdentifier(buttonID, "id", getPackageName());
            tttButtons[i] = findViewById(resID);
            int finalI = i;
            tttButtons[i].setOnClickListener(v -> playerMove(finalI));
        }
    }

    private void playerMove(int index) {
        if (!playerTurn || board[index] != '\0' || gameOver) return;

        board[index] = 'X';
        tttButtons[index].setText("X");

        if (checkGameOver()) return;

        playerTurn = false;
        aiMove();
    }

    private void aiMove() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
        for (int i = 0; i < 9; i++) {
            if (board[i] == '\0') {
                board[i] = 'O';
                if (checkWin('O')) {
                    makeAIMove(i);
                    return;
                }
                board[i] = '\0';
            }
        }

        for (int i = 0; i < 9; i++) {
            if (board[i] == '\0') {
                board[i] = 'X';
                if (checkWin('X')) {
                    board[i] = '\0';
                    makeAIMove(i);
                    return;
                }
                board[i] = '\0';
            }
        }

        if (board[4] == '\0') {
            makeAIMove(4);
            return;
        }

        int[] corners = {0, 2, 6, 8};
        for (int corner : corners) {
            if (board[corner] == '\0') {
                makeAIMove(corner);
                return;
            }
        }

        for (int i = 0; i < 9; i++) {
            if (board[i] == '\0') {
                makeAIMove(i);
                return;
            }
        }
    },700);
    }

    private void makeAIMove(int index) {
        board[index] = 'O';
        tttButtons[index].setText("O");
        checkGameOver();
        playerTurn = true;
    }

    private boolean checkWin(char symbol) {
        int[][] winCombos = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };

        for (int[] combo : winCombos) {
            if (board[combo[0]] == symbol &&
                    board[combo[1]] == symbol &&
                    board[combo[2]] == symbol) {
                return true;
            }
        }
        return false;
    }


    private boolean checkGameOver() {
        int[][] winCombos = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };

        for (int[] combo : winCombos) {
            if (board[combo[0]] != '\0' &&
                    board[combo[0]] == board[combo[1]] &&
                    board[combo[1]] == board[combo[2]]) {
                gameOver = true;
                showToast(board[combo[0]] + " wins!");
                return true;
            }
        }

        boolean draw = true;
        for (char c : board) {
            if (c == '\0') {
                draw = false;
                break;
            }
        }

        if (draw) {
            gameOver = true;
            showToast("It's a draw!");
            return true;
        }

        return false;
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        disableButtons();
        tttButtons[0].postDelayed(this::resetGame, 2000);
    }

    private void resetGame() {
        for (int i = 0; i < 9; i++) {
            board[i] = '\0';
            tttButtons[i].setText("");
            tttButtons[i].setEnabled(true);
        }
        gameOver = false;
        playerTurn = true;
    }

    private void disableButtons() {
        for (Button btn : tttButtons) {
            btn.setEnabled(false);
        }
    }

//    ROCK PAPER SCISSORS

    @SuppressLint("SetTextI18n")
    private void playRPS(String userChoice) {
        String[] options = {"Rock", "Paper", "Scissors"};
        Random random = new Random();

        userChoiceText.setText("You: " + userChoice);
        aiChoiceText.setText("AI is thinking...");
        rpsResultText.setText("");

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String aiChoice = options[random.nextInt(3)];
            aiChoiceText.setText("AI: " + aiChoice);

            String result;
            if (userChoice.equals(aiChoice)) {
                result = "It's a draw!";
            } else if (
                    (userChoice.equals("Rock") && aiChoice.equals("Scissors")) ||
                            (userChoice.equals("Paper") && aiChoice.equals("Rock")) ||
                            (userChoice.equals("Scissors") && aiChoice.equals("Paper"))
            ) {
                result = "You win!";
            } else {
                result = "AI wins!";
            }

            rpsResultText.setText(result);
        }, 1000);
    }

    // SLIDING PUZZLE

    @SuppressLint("SetTextI18n")
    private void handleSwipe(int index, String direction) {
        int targetIndex = -1;

        switch (direction) {
            case "UP":
                if (index >= 4) targetIndex = index - 4;
                break;
            case "DOWN":
                if (index <= 11) targetIndex = index + 4;
                break;
            case "LEFT":
                if (index % 4 != 0) targetIndex = index - 1;
                break;
            case "RIGHT":
                if (index % 4 != 3) targetIndex = index + 1;
                break;
        }

        if (targetIndex == emptyTileIndex) {
            tiles[emptyTileIndex].setImageDrawable(tiles[index].getDrawable());
            tiles[index].setImageDrawable(null);

            tileImages[emptyTileIndex] = tileImages[index];
            tileImages[index] = 0;

            emptyTileIndex = index;
            moveCount++;
            moveCountTextView.setText("Moves: " + moveCount);
            checkIfPuzzleSolved();

        }
    }

    @SuppressLint("SetTextI18n")
    private void shuffleTiles() {
        List<Integer> tempList = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            tempList.add(getDrawableForNumber(i));
        }
        Collections.shuffle(tempList);

        for (int i = 0; i < 15; i++) {
            tileImages[i] = tempList.get(i);
            tiles[i].setImageResource(tileImages[i]);
        }

        tileImages[15] = 0;
        tiles[15].setImageDrawable(null);
        emptyTileIndex = 15;

        moveCount = 0;
        moveCountTextView.setText("Moves: " + moveCount);
    }


    private void checkIfPuzzleSolved() {
        for (int i = 0; i < 15; i++) {
            if (tileImages[i] != getDrawableForNumber(i + 1)) {
                return;
            }
        }

        if (tileImages[15] == 0) {
            Toast.makeText(this, "You Win!", Toast.LENGTH_LONG).show();
        }
    }
}