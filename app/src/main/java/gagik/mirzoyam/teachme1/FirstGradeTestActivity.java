package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FirstGradeTestActivity extends BaseActivity {

    private TextView tvQuestion, tvQuestionNumber, tvTimer;
    private Button btnOption1, btnOption2, btnOption3, btnOption4;
    private View btnBack;
    private ProgressBar progressBar;

    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;
    private CountDownTimer timer;
    private boolean isAnswered = false;

    private static final long TOTAL_TIME = 60000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_grade_test);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvTimer = findViewById(R.id.tvTimer);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        loadMathQuestions();
        Collections.shuffle(questions);
        progressBar.setMax(questions.size());

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (timer != null) timer.cancel();
                finish();
            });
        }

        showNextQuestion();
        startTotalTimer();
    }

    private void loadMathQuestions() {
        questions.clear();
        // Since first grade math is mostly numeric symbols (2+3=?), no extra translation logic is needed here 
        // unless there were text-based problems. I will keep it simple as it is already language-neutral.
        addQuestion("2 + 3 = ?", new String[]{"4", "5", "6", "7"}, 1);
        addQuestion("5 - 2 = ?", new String[]{"2", "3", "4", "7"}, 1);
        addQuestion("3 + 4 = ?", new String[]{"6", "7", "8", "9"}, 1);
        addQuestion("10 - 3 = ?", new String[]{"6", "7", "8", "9"}, 1);
        addQuestion("2 × 3 = ?", new String[]{"5", "6", "7", "8"}, 1);
        addQuestion("1 + 1 + 1 = ?", new String[]{"2", "3", "4", "5"}, 1);
        addQuestion("5 + 5 = ?", new String[]{"9", "10", "11", "12"}, 1);
        addQuestion("4 + 0 = ?", new String[]{"0", "4", "5", "6"}, 1);
        addQuestion("9 - 2 = ?", new String[]{"6", "7", "8", "9"}, 1);
        addQuestion("6 + 2 = ?", new String[]{"7", "8", "9", "10"}, 1);
        addQuestion("3 + 6 = ?", new String[]{"8", "9", "10", "7"}, 1);
        addQuestion("7 - 5 = ?", new String[]{"1", "2", "3", "4"}, 1);
        addQuestion("4 × 2 = ?", new String[]{"6", "7", "8", "9"}, 2);
        addQuestion("12 ÷ 4 = ?", new String[]{"2", "3", "4", "5"}, 1);
        addQuestion("5 + 1 = ?", new String[]{"5", "6", "7", "4"}, 1);
    }

    private void addQuestion(String q, String[] opts, int correct) {
        questions.add(new Question(q, opts, correct, ""));
    }

    private void showNextQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            if (timer != null) timer.cancel();
            showResult();
            return;
        }

        isAnswered = false;
        resetButtonColors();

        Question q = questions.get(currentQuestionIndex);
        q.shuffleOptions();

        tvQuestion.setText(q.getQuestionText());
        tvQuestionNumber.setText(getString(R.string.question_format, currentQuestionIndex + 1, questions.size()));
        progressBar.setProgress(currentQuestionIndex + 1);

        String[] opts = q.getOptions();
        btnOption1.setText(opts[0]);
        btnOption2.setText(opts[1]);
        btnOption3.setText(opts[2]);
        btnOption4.setText(opts[3]);

        btnOption1.setOnClickListener(v -> checkAnswer(0, btnOption1));
        btnOption2.setOnClickListener(v -> checkAnswer(1, btnOption2));
        btnOption3.setOnClickListener(v -> checkAnswer(2, btnOption3));
        btnOption4.setOnClickListener(v -> checkAnswer(3, btnOption4));
    }

    private void checkAnswer(int selectedIndex, Button selectedButton) {
        if (isAnswered) return;
        isAnswered = true;

        Question q = questions.get(currentQuestionIndex);
        int correctIndex = q.getCorrectAnswerIndex();

        if (selectedIndex == correctIndex) {
            score++;
            selectedButton.getBackground().setTint(Color.GREEN);
            selectedButton.setTextColor(Color.WHITE);
        } else {
            selectedButton.getBackground().setTint(Color.RED);
            selectedButton.setTextColor(Color.WHITE);
            highlightCorrectAnswer(correctIndex);
        }

        new Handler().postDelayed(() -> {
            currentQuestionIndex++;
            showNextQuestion();
        }, 1000);
    }

    private void highlightCorrectAnswer(int correctIndex) {
        Button correctButton;
        switch (correctIndex) {
            case 0: correctButton = btnOption1; break;
            case 1: correctButton = btnOption2; break;
            case 2: correctButton = btnOption3; break;
            case 3: correctButton = btnOption4; break;
            default: return;
        }
        correctButton.getBackground().setTint(Color.GREEN);
        correctButton.setTextColor(Color.WHITE);
    }

    private void resetButtonColors() {
        int defaultColor = Color.parseColor("#F1F5F9");
        btnOption1.getBackground().setTint(defaultColor);
        btnOption1.setTextColor(Color.parseColor("#1E293B"));
        btnOption2.getBackground().setTint(defaultColor);
        btnOption2.setTextColor(Color.parseColor("#1E293B"));
        btnOption3.getBackground().setTint(defaultColor);
        btnOption3.setTextColor(Color.parseColor("#1E293B"));
        btnOption4.getBackground().setTint(defaultColor);
        btnOption4.setTextColor(Color.parseColor("#1E293B"));
    }

    private void startTotalTimer() {
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(TOTAL_TIME, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText(getString(R.string.timer_format, (int)(millisUntilFinished / 1000)));
                if (millisUntilFinished < 10000) {
                    tvTimer.setTextColor(Color.RED);
                }
            }

            @Override
            public void onFinish() {
                showResult();
            }
        }.start();
    }

    private void showResult() {
        Intent intent = new Intent(this, TestResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}
