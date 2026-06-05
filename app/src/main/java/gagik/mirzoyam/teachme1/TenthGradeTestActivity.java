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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TenthGradeTestActivity extends BaseActivity {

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
        setContentView(R.layout.activity_tenth_grade_test);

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

        addQuestion("sin(30°) = ?", new String[]{"1/2", "√3/2", "1", "0"}, 0);
        addQuestion("cos(0°) = ?", new String[]{"0", "1/2", "1", "-1"}, 2);
        addQuestion("log₂(8) = ?", new String[]{"2", "3", "4", "1"}, 1);
        
        if (isEn) {
            addQuestion("If f(x) = 2x + 3, f⁻¹(x) = ?", new String[]{"(x-3)/2", "(x+3)/2", "2x-3", "x/2 - 3"}, 0);
            addQuestion("The derivative of x² is:", new String[]{"x", "2x", "2", "x³/3"}, 1);
            addQuestion("Approximate value of π:", new String[]{"3.12", "3.14", "3.16", "3.18"}, 1);
            addQuestion("Discriminant of x² + 4x + 4 = 0:", new String[]{"16", "0", "8", "4"}, 1);
            addQuestion("Vector A=(3,4), |A| = ?", new String[]{"5", "7", "25", "12"}, 0);
            addQuestion("Probability of an impossible event:", new String[]{"0", "1", "0.5", "-1"}, 0);
        } else {
            addQuestion("Եթե f(x) = 2x + 3, f⁻¹(x) = ?", new String[]{"(x-3)/2", "(x+3)/2", "2x-3", "x/2 - 3"}, 0);
            addQuestion("Ածանցյալը x² is:", new String[]{"x", "2x", "2", "x³/3"}, 1);
            addQuestion("π-ի արժեքը մոտավորապես", new String[]{"3.12", "3.14", "3.16", "3.18"}, 1);
            addQuestion("Դիսկրիմինանտը x² + 4x + 4 = 0:", new String[]{"16", "0", "8", "4"}, 1);
            addQuestion("Վեկտոր A=(3,4), |A| = ?", new String[]{"5", "7", "25", "12"}, 0);
            addQuestion("Անհնարին իրադարձության հավանականությունը", new String[]{"0", "1", "0.5", "-1"}, 0);
        }

        addQuestion("tan(45°) = ?", new String[]{"0", "1", "√3", "√3/3"}, 1);
        addQuestion("2ˣ = 16, x = ?", new String[]{"3", "4", "5", "8"}, 1);
        
        if (isEn) {
            addQuestion("Sum of roots of x² - 7x + 10 = 0:", new String[]{"7", "-7", "10", "-10"}, 0);
            addQuestion("Integral of 1 dx is:", new String[]{"x + C", "1 + C", "0", "x² + C"}, 0);
            addQuestion("Arithmetic mean of 10, 20, 30:", new String[]{"15", "20", "25", "60"}, 1);
            addQuestion("If sin(x) = 1, x = ?", new String[]{"0°", "90°", "180°", "45°"}, 1);
        } else {
            addQuestion("Արմատների գումարը x² - 7x + 10 = 0:", new String[]{"7", "-7", "10", "-10"}, 0);
            addQuestion("1 dx-ի ինտեգրալը հետևյալն է՝", new String[]{"x + C", "1 + C", "0", "x² + C"}, 0);
            addQuestion("10, 20, 30 թվերի թվաբանական միջինը:", new String[]{"15", "20", "25", "60"}, 1);
            addQuestion("Եթե sin(x) = 1, x = ?", new String[]{"0°", "90°", "180°", "45°"}, 1);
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
