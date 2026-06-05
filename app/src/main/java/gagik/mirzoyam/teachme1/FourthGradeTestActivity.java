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

public class FourthGradeTestActivity extends BaseActivity {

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
        setContentView(R.layout.activity_fourth_grade_test);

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
        addQuestion("125 + 375 = ?", new String[]{"450","500","550","600"}, 1);
        addQuestion("1000 - 450 = ?", new String[]{"550","650","450","500"}, 0);
        addQuestion("15 × 4 = ?", new String[]{"50","60","70","80"}, 1);
        addQuestion("144 ÷ 12 = ?", new String[]{"10","11","12","14"}, 2);
        addQuestion("250 × 2 = ?", new String[]{"400","500","600","450"}, 1);
        addQuestion("1/2 + 1/2 = ?", new String[]{"1/4","1","2/4","2"}, 1);
        addQuestion("80 × 5 = ?", new String[]{"350","400","450","500"}, 1);
        addQuestion("900 ÷ 9 = ?", new String[]{"10","100","90","1000"}, 1);
        addQuestion("12 × 5 = ?", new String[]{"50","60","70","55"}, 1);
        addQuestion("75 + 125 = ?", new String[]{"150","200","225","175"}, 1);
        addQuestion("100 ÷ 4 = ?", new String[]{"20","25","30","15"}, 1);
        addQuestion("300 - 150 = ?", new String[]{"100","150","200","50"}, 1);
        addQuestion("11 × 11 = ?", new String[]{"111","121","131","101"}, 1);
        addQuestion("500 ÷ 10 = ?", new String[]{"5","50","500","5000"}, 1);
        addQuestion("16 × 3 = ?", new String[]{"42","48","38","52"}, 1);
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
