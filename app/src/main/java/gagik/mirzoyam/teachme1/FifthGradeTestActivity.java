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

public class FifthGradeTestActivity extends BaseActivity {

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
        setContentView(R.layout.activity_fifth_grade_test);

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

        addQuestion("1.2 + 2.5 = ?", new String[]{"3.5","3.7","3.8","4.0"}, 1);
        addQuestion("100 × 0.5 = ?", new String[]{"5","50","500","0.5"}, 1);
        
        if (lang.equals("en")) {
            addQuestion("1/4 expressed as a percentage:", new String[]{"10%","20%","25%","50%"}, 2);
            addQuestion("Square side is 5 cm. Perimeter = ?", new String[]{"10","20","25","15"}, 1);
            addQuestion("How many meters are in 1 km?", new String[]{"100","1000","10000","10"}, 1);
            addQuestion("20% of 25 is:", new String[]{"2","5","10","4"}, 1);
            addQuestion("How many seconds are in 1 hour?", new String[]{"60","360","3600","36000"}, 2);
        } else if (lang.equals("ru")) {
            addQuestion("1/4 выраженная в процентах:", new String[]{"10%","20%","25%","50%"}, 2);
            addQuestion("Сторона квадрата 5 см. Периметр = ?", new String[]{"10","20","25","15"}, 1);
            addQuestion("Сколько метров в 1 км?", new String[]{"100","1000","10000","10"}, 1);
            addQuestion("20% от 25 равно:", new String[]{"2","5","10","4"}, 1);
            addQuestion("Сколько секунд в 1 часе?", new String[]{"60","360","3600","36000"}, 2);
        } else {
            addQuestion("1/4-ը տոկոսով արտահայտած:", new String[]{"10%","20%","25%","50%"}, 2);
            addQuestion("Քառակուսու կողմը 5 սմ է: Պարագիծը = ?", new String[]{"10","20","25","15"}, 1);
            addQuestion("1 կմ-ը քանի՞ մետր է:", new String[]{"100","1000","10000","10"}, 1);
            addQuestion("25-ի 20%-ը:", new String[]{"2","5","10","4"}, 1);
            addQuestion("1 ժամը քանի՞ վայրկյան է:", new String[]{"60","360","3600","36000"}, 2);
        }

        addQuestion("150 ÷ 3 = ?", new String[]{"30","40","50","60"}, 2);
        addQuestion("3/5 + 1/5 = ?", new String[]{"2/5","4/5","1","3/10"}, 1);
        addQuestion("12 × 12 = ?", new String[]{"124","144","134","154"}, 1);
        addQuestion("7.5 - 2.3 = ?", new String[]{"5.0","5.2","5.5","4.2"}, 1);
        addQuestion("8 × 9 = ?", new String[]{"64","72","81","56"}, 1);
        addQuestion("(-5) + 8 = ?", new String[]{"-3","3","13","-13"}, 1);
        addQuestion("400 ÷ 20 = ?", new String[]{"10","20","40","5"}, 1);
        addQuestion("0.1 × 0.1 = ?", new String[]{"0.1","0.01","0.001","1"}, 1);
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
