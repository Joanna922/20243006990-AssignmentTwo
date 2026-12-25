package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        displayLeaderboard();
    }

    private void displayLeaderboard() {
        int[] rowIds = {
                R.id.row_leaderboard_1,
                R.id.row_leaderboard_2,
                R.id.row_leaderboard_3,
                R.id.row_leaderboard_4,
                R.id.row_leaderboard_5
        };
        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1,
                R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3,
                R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5
        };
        int[] nameIds = {
                R.id.tv_leaderboard_name1,
                R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3,
                R.id.tv_leaderboard_name4,
                R.id.tv_leaderboard_name5
        };
        int[] scoreIds = {
                R.id.tv_leaderboard_score1,
                R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3,
                R.id.tv_leaderboard_score4,
                R.id.tv_leaderboard_score5
        };

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        for (int i = 0; i < 5; i++) {
            View row = findViewById(rowIds[i]);

            if (i >= players.size()) {
                row.setVisibility(View.GONE);
                continue;
            }

            Player player = players.get(i);
            row.setVisibility(View.VISIBLE);

            ImageView avatar = findViewById(avatarIds[i]);
            avatar.setImageDrawable(player.getPlayerAvatar());

            TextView name = findViewById(nameIds[i]);
            name.setText(player.getPlayerName() + " scored:");

            TextView score = findViewById(scoreIds[i]);
            score.setText(String.valueOf(player.getPlayerScore()));
        }
    }
}