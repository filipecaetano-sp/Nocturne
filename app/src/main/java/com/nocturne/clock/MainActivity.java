package com.nocturne.clock;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
public final class MainActivity extends Activity {
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private TextView text(String value, int size, String color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(Color.parseColor(color)); return t;
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setGravity(Gravity.CENTER_VERTICAL); content.setBackgroundColor(Color.parseColor("#090E12"));
        content.setPadding(dp(24), dp(48), dp(24), dp(48));
        content.addView(text("N O C T U R N E", 13, "#A0C3C6"));
        TextView title = text("O silêncio da noite", 30, "#E3E7E6"); content.addView(title);
        FrameLayout preview = new FrameLayout(this); getLayoutInflater().inflate(R.layout.clock_widget, preview, true);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(-1, dp(148)); previewParams.setMargins(0,dp(26),0,dp(26)); content.addView(preview, previewParams);
        Button add = new Button(this); add.setText("Adicionar à tela inicial"); add.setAllCaps(false); content.addView(add);
        TextView hint = text("Se o HyperOS não abrir o seletor, pressione a tela inicial, escolha Widgets e procure Nocturne.",14,"#A1B4B8"); hint.setPadding(0,dp(16),0,0); content.addView(hint);
        add.setOnClickListener(v -> {
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            if (!manager.isRequestPinAppWidgetSupported() || !manager.requestPinAppWidget(new ComponentName(this, ClockWidget.class), null, null)) {
                Toast.makeText(this,"Adicione pelo menu Widgets da tela inicial.",Toast.LENGTH_LONG).show();
            }
        });
        setContentView(content);
    }
}
