package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class TestResultActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_result);

        TextView tvFinalScore = findViewById(R.id.tvFinalScore);
        TextView tvScoreEmoji = findViewById(R.id.tvScoreEmoji);
        TextView tvScoreMessage = findViewById(R.id.tvScoreMessage);
        View btnFinish = findViewById(R.id.btnFinish);
        View btnGoToTests = findViewById(R.id.btnGoToTests);

        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 15);

        tvFinalScore.setText(score + " / " + total);

        double percentage = (double) score / total;
        if (percentage >= 0.9) {
            tvScoreEmoji.setText("🏆");
            tvScoreMessage.setText(getString(R.string.excellent_job));
        } else if (percentage >= 0.7) {
            tvScoreEmoji.setText("🌟");
            tvScoreMessage.setText(getString(R.string.very_good_job));
        } else if (percentage >= 0.5) {
            tvScoreEmoji.setText("👍");
            tvScoreMessage.setText(getString(R.string.good_job));
        } else {
            tvScoreEmoji.setText("📚");
            tvScoreMessage.setText(getString(R.string.study_more));
        }

        if (btnGoToTests != null) {
            btnGoToTests.setOnClickListener(v -> {
                Intent intent = new Intent(this, GradeSelectionActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (btnFinish != null) {
            btnFinish.setOnClickListener(v -> {
                Intent intent = new Intent(this, Page3Activity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            });
        }
    }
}
