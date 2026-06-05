package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

public class MainActivity extends BaseActivity {

    private TextView tvWelcome, tvAppName, tvAppSubtitle, tvDescription;
    private View btnNext;
    private ImageButton btnMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvAppName = findViewById(R.id.tvAppName);
        tvAppSubtitle = findViewById(R.id.tvAppSubtitle);
        tvDescription = findViewById(R.id.tvDescription);
        btnNext = findViewById(R.id.btnNext);
        btnMenu = findViewById(R.id.btnMenu);

        if (btnNext != null) {
            btnNext.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, Page3Activity.class);
                startActivity(intent);
            });
        }

        if (btnMenu != null) {
            btnMenu.setOnClickListener(this::showLanguageMenu);
        }
    }

    private void showLanguageMenu(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenu().add("Հայերեն");
        popup.getMenu().add("English");
        popup.getMenu().add("Русский");

        popup.setOnMenuItemClickListener(item -> {
            String langCode = "hy";
            String title = item.getTitle().toString();
            if (title.equals("English")) langCode = "en";
            else if (title.equals("Русский")) langCode = "ru";

            LocaleHelper.setLocale(this, langCode);
            
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;
        });
        popup.show();
    }
}
