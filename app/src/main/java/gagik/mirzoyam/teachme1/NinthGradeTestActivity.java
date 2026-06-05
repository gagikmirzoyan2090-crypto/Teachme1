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

public class NinthGradeTestActivity extends BaseActivity {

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
        setContentView(R.layout.activity_ninth_grade_test);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvTimer = findViewById(R.id.tvTimer);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        loadQuestions();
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

    private void loadQuestions() {
        questions.clear();
        String lang = LocaleHelper.getSavedLanguage(this);
        boolean isEn = lang.equals("en");

        addQuestion("x² - 5x + 6 = 0, x = ?", new String[]{"2, 3", "-2, -3", "1, 6", "0, 5"}, 0);
        addQuestion("sin²α + cos²α = ?", new String[]{"0", "1", "2", "-1"}, 1);
        addQuestion("log₁₀(100) = ?", new String[]{"1", "2", "10", "100"}, 1);
        addQuestion("(x + 3)(x - 3) = ?", new String[]{"x² + 9", "x² - 9", "x² - 6x + 9", "x² + 6x + 9"}, 1);
        
        if (isEn) {
            addQuestion("Arithmetic progression: a₁=2, d=3, a₅=?", new String[]{"11", "14", "17", "20"}, 1);
            addQuestion("Probability of getting a 6 on a die:", new String[]{"1/2", "1/6", "1/3", "1"}, 1);
        } else {
            addQuestion("Թվաբանական պրոգրեսիա: a₁=2, d=3, a₅=?", new String[]{"11", "14", "17", "20"}, 1);
            addQuestion("Զառի վրա 6 ստանալու հավանականությունը՝", new String[]{"1/2", "1/6", "1/3", "1"}, 1);
        }

        addQuestion("√169 = ?", new String[]{"12", "13", "14", "15"}, 1);
        addQuestion("2x > 10, x > ?", new String[]{"2", "5", "10", "0"}, 1);
        
        if (isEn) {
            addQuestion("Area of a circle: A = ?", new String[]{"2πr", "πr²", "πd", "πr"}, 1);
        } else {
            addQuestion("Շրջանագծի մակերեսը: A = ?", new String[]{"2πr", "πr²", "πd", "πr"}, 1);
        }

        addQuestion("If f(x) = x², then f(-3) = ?", new String[]{"-9", "9", "6", "-6"}, 1);
        
        if (isEn) {
            addQuestion("Geometric progression: b₁=2, q=2, b₄=?", new String[]{"8", "16", "32", "4"}, 1);
            addQuestion("How many real roots does x² = -4 have?", new String[]{"0", "1", "2", "Infinite"}, 0);
            addQuestion("Slope of the line y = 3x + 2:", new String[]{"2", "3", "5", "1"}, 1);
            addQuestion("The sum of the angles of a pentagon:", new String[]{"360°", "540°", "720°", "180°"}, 1);
            addQuestion("Factorial of 4 (4!):", new String[]{"12", "24", "16", "8"}, 1);
        } else {
            addQuestion("Երկրաչափական պրոգրեսիա: b₁=2, q=2, b₄=?", new String[]{"8", "16", "32", "4"}, 1);
            addQuestion("Քանի՞ իրական արմատ ունի x² = -4-ը։", new String[]{"0", "1", "2", "Անվերջ"}, 0);
            addQuestion("y գծի թեքությունը = 3x + 2:", new String[]{"2", "3", "5", "1"}, 1);
            addQuestion("Հնգանկյունի անկյունների գումարը՝", new String[]{"360°", "540°", "720°", "180°"}, 1);
            addQuestion("Ֆակտորիալը 4-ի (4!):", new String[]{"12", "24", "16", "8"}, 1);
        }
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
        btnOption1.setText(opts[0]); btnOption2.setText(opts[1]); btnOption3.setText(opts[2]); btnOption4.setText(opts[3]);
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
        if (correctIndex == 0) btnOption1.getBackground().setTint(Color.GREEN);
        else if (correctIndex == 1) btnOption2.getBackground().setTint(Color.GREEN);
        else if (correctIndex == 2) btnOption3.getBackground().setTint(Color.GREEN);
        else if (correctIndex == 3) btnOption4.getBackground().setTint(Color.GREEN);
    }

    private void resetButtonColors() {
        int defaultColor = Color.parseColor("#F1F5F9");
        btnOption1.getBackground().setTint(defaultColor); btnOption1.setTextColor(Color.BLACK);
        btnOption2.getBackground().setTint(defaultColor); btnOption2.setTextColor(Color.BLACK);
        btnOption3.getBackground().setTint(defaultColor); btnOption3.setTextColor(Color.BLACK);
        btnOption4.getBackground().setTint(defaultColor); btnOption4.setTextColor(Color.BLACK);
    }

    private void startTotalTimer() {
        timer = new CountDownTimer(TOTAL_TIME, 1000) {
            @Override
            public void onTick(long millis) {
                tvTimer.setText(getString(R.string.timer_format, (int)(millis / 1000)));
                if (millis < 10000) tvTimer.setTextColor(Color.RED);
            }
            @Override
            public void onFinish() { showResult(); }
        }.start();
    }

    private void showResult() {
        Intent intent = new Intent(this, TestResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        startActivity(intent);
        finish();
    }
}
