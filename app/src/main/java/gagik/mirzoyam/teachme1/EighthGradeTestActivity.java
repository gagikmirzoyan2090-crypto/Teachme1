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

public class EighthGradeTestActivity extends BaseActivity {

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
        setContentView(R.layout.activity_eighth_grade_test);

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

        addQuestion("2x - 10 = 0, x = ?", new String[]{"2","5","10","-5"}, 1);
        addQuestion("(a + b)² = ?", new String[]{"a² + b²", "a² + 2ab + b²", "a² - b²", "2a + 2b"}, 1);
        addQuestion("√64 + √36 = ?", new String[]{"10","14","100","12"}, 1);
        addQuestion("3x + 4 = 19, x = ?", new String[]{"3","5","4","6"}, 1);
        addQuestion("|-5| + |3| = ?", new String[]{"-2","8","2","-8"}, 1);
        addQuestion("2³ × 2² = ?", new String[]{"2⁶","2⁵","2¹","32"}, 1);
        
        if (lang.equals("en")) {
            addQuestion("The sum of the interior angles of a quadrilateral is:", new String[]{"180°","360°","90°","540°"}, 1);
            addQuestion("Is 15 a prime number?", new String[]{"No"," ","Yes"," "}, 0);
            addQuestion("Pythagorean theorem:", new String[]{"a+b=c", "a²+b²=c²", "ab=c", "a²-b²=c²"}, 1);
            addQuestion("15% of 80:", new String[]{"10","12","15","8"}, 1);
        } else if (lang.equals("ru")) {
            addQuestion("Сумма внутренних углов четырехугольника:", new String[]{"180°","360°","90°","540°"}, 1);
            addQuestion("Является ли 15 простым числом?", new String[]{"Нет"," ","Да"," "}, 0);
            addQuestion("Теорема Пифагора:", new String[]{"a+b=c", "a²+b²=c²", "ab=c", "a²-b²=c²"}, 1);
            addQuestion("15% от 80:", new String[]{"10","12","15","8"}, 1);
        } else {
            addQuestion("Քառանկյան ներքին անկյունների գումարը՝", new String[]{"180°","360°","90°","540°"}, 1);
            addQuestion("15-ը պարզ թիվ է՞։", new String[]{"Ոչ"," ","Այո"," "}, 0);
            addQuestion("Պյութագորասի թեորեմը.", new String[]{"a+b=c", "a²+b²=c²", "ab=c", "a²-b²=c²"}, 1);
            addQuestion("15%-ը 80:", new String[]{"10","12","15","8"}, 1);
        }

        addQuestion("x² = 25, x = ?", new String[]{"5","±5","-5","25"}, 1);
        addQuestion("0.4 × 0.2 = ?", new String[]{"0.8","0.08","0.16","0.008"}, 1);
        addQuestion("5(x - 2) = 20, x = ?", new String[]{"4","6","8","2"}, 1);
        addQuestion("1/3 + 1/6 = ?", new String[]{"2/9","1/2","1/9","2/6"}, 1);
        addQuestion("√144 = ?", new String[]{"10","12","14","16"}, 1);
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
