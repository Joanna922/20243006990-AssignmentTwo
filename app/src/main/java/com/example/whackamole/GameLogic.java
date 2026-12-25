package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Controls the timer, mole appearances, and scoring for one game.
 */
public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 1000L;
    private static final long GAME_DURATION = 30000L;

    public static final String EXTRA_SCORE = "score";

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;

    private final Handler moleHandler;
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private final Random random;
    private final ArrayList<Mole> moles;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private boolean isGameRunning;
    private final Context context;

    public GameLogic(Context context,
                     ArrayList<ImageView> moleViews,
                     TextView scoreText,
                     TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.moles = new ArrayList<>();
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.currentMoleIndex = -1;

        for (int i = 0; i < moleViews.size(); i++) {
            Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);

            final int index = i;
            mole.getImageView().setOnClickListener(view -> handleMoleClick(index));
        }

        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning || moles.isEmpty()) {
                    return;
                }

                int previousMoleIndex = currentMoleIndex;
                hideMole();

                int nextIndex = random.nextInt(moles.size());
                while (moles.size() > 1 && nextIndex == previousMoleIndex) {
                    nextIndex = random.nextInt(moles.size());
                }

                showMole(nextIndex);
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
    }

    /**
     * Resets the score and starts both the countdown and the mole loop.
     */
    public void startGame() {
        if (isGameRunning) {
            return;
        }

        isGameRunning = true;
        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000);
        currentMoleIndex = -1;

        for (Mole mole : moles) {
            mole.setVisible(false);
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
        }

        updateScoreText();
        timerTextView.setText("Timer: " + timeRemaining);

        startTimer();
        startMoleLoop();
    }

    /**
     * Starts a 30-second countdown that ticks once per second.
     */
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameTimer = new CountDownTimer(GAME_DURATION, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) Math.ceil(millisUntilFinished / 1000.0);
                timerTextView.setText("Timer: " + timeRemaining);
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerTextView.setText("Timer: 0");
                finishGame();
            }
        };

        gameTimer.start();
    }

    private void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    private void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }

        Mole mole = moles.get(index);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        mole.setVisible(true);
        currentMoleIndex = index;
    }

    private void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            Mole mole = moles.get(currentMoleIndex);
            mole.setVisible(false);
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
        }
        currentMoleIndex = -1;
    }

    private void handleMoleClick(int index) {
        if (!isGameRunning || index < 0 || index >= moles.size()) {
            return;
        }

        Mole mole = moles.get(index);
        if (!mole.isVisible()) {
            return;
        }

        currentScore++;
        updateScoreText();
        hideMole();
    }

    private void updateScoreText() {
        scoreTextView.setText("Score: " + currentScore);
    }

    private void finishGame() {
        if (!isGameRunning) {
            return;
        }

        isGameRunning = false;
        stopMoleLoop();
        hideMole();

        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(EXTRA_SCORE, currentScore);
        context.startActivity(intent);

        // Do not leave the finished game screen in the back stack.
        if (context instanceof Activity) {
            ((Activity) context).finish();
        }
    }

    /**
     * Cancels pending callbacks when the player leaves the game early.
     */
    public void stopGame() {
        isGameRunning = false;
        stopMoleLoop();

        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }

        hideMole();
    }
}