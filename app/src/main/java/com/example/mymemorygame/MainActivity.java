package com.example.mymemorygame;

import android.graphics.Color; // NEW IMPORT
import android.os.Bundle;
import android.os.Handler;
import android.view.ViewGroup;
import android.view.animation.Animation; // NEW IMPORT
import android.view.animation.AnimationUtils; // NEW IMPORT
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private TextView movesText;
    private Button btnRestart;

    private boolean[] isMatched = new boolean[16]; // Tracks finished cards

    private int[] drawableIds = {
            R.drawable.baseline_airplanemode_active_24,
            R.drawable.baseline_alarm_24,
            R.drawable.baseline_directions_bus_24,
            R.drawable.baseline_favorite_24,
            R.drawable.baseline_home_24,
            R.drawable.baseline_local_florist_24,
            R.drawable.baseline_star_24,
            R.drawable.baseline_tag_faces_24
    };

    private int cardBack = R.drawable.baseline_question_mark_24;
    private List<Integer> gameIcons = new ArrayList<>();
    private ImageButton[] buttons = new ImageButton[16];

    private int firstCardIndex = -1;
    private boolean isBusy = false;
    private int moves = 0;
    private int pairsMatched = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.cardGrid);
        movesText = findViewById(R.id.movesText);
        btnRestart = findViewById(R.id.btnRestart);

        btnRestart.setOnClickListener(v -> setupGame());

        setupGame();
    }

    private void setupGame() {
        moves = 0;
        pairsMatched = 0;
        firstCardIndex = -1;
        isBusy = false;
        movesText.setText("Moves: 0");

        gameIcons.clear();
        for (int id : drawableIds) {
            gameIcons.add(id);
            gameIcons.add(id);
        }
        Collections.shuffle(gameIcons);

        gridLayout.removeAllViews();
        for (int i = 0; i < 16; i++) {
            isMatched[i] = false;
            ImageButton btn = new ImageButton(this);
            btn.setLayoutParams(new ViewGroup.LayoutParams(220, 220));
            btn.setImageResource(cardBack);
            btn.setTag(i);

            // Apply our beautiful card design
            btn.setBackgroundResource(R.drawable.card_design);
            btn.setPadding(20, 20, 20, 20);
            btn.setScaleType(ImageButton.ScaleType.FIT_CENTER);

            btn.setOnClickListener(v -> handleCardClick((int) v.getTag()));
            buttons[i] = btn;
            gridLayout.addView(btn);
        }
    }

    private void handleCardClick(int index) {
        if (isBusy || isMatched[index] || index == firstCardIndex) return;

        // 1. Load and start the "Flip" animation
        Animation flip = AnimationUtils.loadAnimation(this, R.anim.flip_anim);
        buttons[index].startAnimation(flip);

        // 2. Change the image at the 150ms mark (when the card is "thin")
        new Handler().postDelayed(() -> {
            buttons[index].setImageResource(gameIcons.get(index));
            // Change background to white to show the card is "flipped"
            buttons[index].setBackgroundColor(Color.WHITE);
        }, 150);

        if (firstCardIndex == -1) {
            firstCardIndex = index;
        } else {
            isBusy = true;
            moves++;
            movesText.setText("Moves: " + moves);

            if (gameIcons.get(firstCardIndex).equals(gameIcons.get(index))) {
                // MATCH FOUND
                isMatched[firstCardIndex] = true; // Mark first card as DONE
                isMatched[index] = true;
                // MATCH FOUND
                pairsMatched++;
                firstCardIndex = -1;
                isBusy = false;

                if (pairsMatched == 8) {
                    showWinDialog();
                }
            } else {
                // NO MATCH: Flip both back after a delay
                int prevIndex = firstCardIndex;
                new Handler().postDelayed(() -> {
                    // Play the flip animation again when hiding
                    buttons[prevIndex].startAnimation(flip);
                    buttons[index].startAnimation(flip);

                    // Halfway through the hide animation, put the back icon back
                    new Handler().postDelayed(() -> {
                        buttons[prevIndex].setImageResource(cardBack);
                        buttons[prevIndex].setBackgroundResource(R.drawable.card_design);
                        buttons[index].setImageResource(cardBack);
                        buttons[index].setBackgroundResource(R.drawable.card_design);
                    }, 150);

                    firstCardIndex = -1;
                    isBusy = false;
                }, 1000);
            }
        }
    }

    private void showWinDialog() {
        new AlertDialog.Builder(this)
                .setTitle("You Won! 🎉")
                .setMessage("Excellent! You matched all icons in " + moves + " moves.")
                .setPositiveButton("Play Again", (dialog, which) -> setupGame())
                .setCancelable(false)
                .show();
    }
}