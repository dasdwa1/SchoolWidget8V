package ru.schoolwidget.eightv;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(24, 32, 24, 24);
        box.setBackgroundColor(Color.rgb(20, 27, 38));
        TextView title = new TextView(this);
        title.setText("Расписание 8В");
        title.setTextColor(Color.WHITE); title.setTextSize(26); title.setGravity(Gravity.CENTER);
        box.addView(title);
        TextView info = new TextView(this);
        info.setText("\nВиджет 4×2 для главного экрана Samsung.\n\nДобавление: удерживай палец на пустом месте главного экрана → Виджеты → Расписание 8В → перетащи виджет на экран.\n\nВиджет показывает следующий урок и три следующих занятия. Расписание задано по присланным фотографиям.");
        info.setTextColor(Color.rgb(220,230,242)); info.setTextSize(16);
        box.addView(info);
        setContentView(box);
    }
}
