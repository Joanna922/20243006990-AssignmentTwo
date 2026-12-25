package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PlayerActivity extends AppCompatActivity {

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_player);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(GameLogic.EXTRA_SCORE, 0);
        tv_playerscore.setText("Score: " + finalScore);

        leaderboardInstance = Leaderboard.getInstance();
    }

    public void onclickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (TextUtils.isEmpty(playerName)) {
            et_playername.setError("Please enter your name");
            et_playername.requestFocus();
            return;
        }

        int checkedAvatarId = rg_avatar.getCheckedRadioButtonId();
        if (checkedAvatarId == -1) {
            Toast.makeText(this, "Please choose an avatar colour", Toast.LENGTH_SHORT).show();
            return;
        }

        Drawable avatar = AppCompatResources.getDrawable(
                this, getAvatarResource(checkedAvatarId));
        if (avatar == null) {
            return;
        }

        Player player = new Player(playerName, avatar, finalScore);
        leaderboardInstance.updateLeaderboard(player);

        startActivity(new Intent(PlayerActivity.this, LeaderboardActivity.class));
        finish();
    }

    private int getAvatarResource(int checkedAvatarId) {
        if (checkedAvatarId == R.id.rb_blue) {
            return R.drawable.img_blue_mole;
        }
        if (checkedAvatarId == R.id.rb_orange) {
            return R.drawable.img_orange_mole;
        }
        if (checkedAvatarId == R.id.rb_green) {
            return R.drawable.img_green_mole;
        }
        if (checkedAvatarId == R.id.rb_purple) {
            return R.drawable.img_purple_mole;
        }
        if (checkedAvatarId == R.id.rb_pink) {
            return R.drawable.img_pink_mole;
        }
        return R.drawable.img_grey_mole;
    }
}