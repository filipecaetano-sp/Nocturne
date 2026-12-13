package com.nocturne.clock;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
public final class MainActivity extends Activity {
    private LinearLayout content;
    private FrameLayout preview;
    private SharedPreferences prefs;
    private int preset=3;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView text(String value,int size,String color){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(Color.parseColor(color));return t;
    }
    private void refreshPreview(){
        if(preview.getWidth()==0)return;
        float density=getResources().getDisplayMetrics().density;
        int width=Math.round(preview.getWidth()/density);
        int height=Math.round(preview.getHeight()/density);
        try{
            View next=ClockWidget.appearance(this,width,height).apply(this,preview);
            preview.removeAllViews();preview.addView(next,new FrameLayout.LayoutParams(-1,-1));
        }catch(RuntimeException e){
            preview.removeAllViews();preview.addView(text("NOCTURNE",20,"#E3E7E6"));
        }
    }
    private void selectSize(int index){
        preset=index;
        int[] size=ClockWidget.SIZES[index];
        LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)preview.getLayoutParams();
        int available=getResources().getDisplayMetrics().widthPixels-dp(48);
        p.width=Math.min(dp(size[0]),Math.max(dp(96),available));p.height=dp(size[1]);p.gravity=Gravity.CENTER_HORIZONTAL;
        preview.setLayoutParams(p);preview.post(this::refreshPreview);
    }
    private void changed(){refreshPreview();ClockWidget.refreshAll(this);}
    private void slider(String label,String key,int initial){
        TextView title=text("",14,"#B9CFD1");content.addView(title);
        SeekBar s=new SeekBar(this);s.setMax(100);int value=prefs.getInt(key,initial);
        title.setText(label+"  "+value+"%");s.setProgress(value);s.setContentDescription(label);content.addView(s);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
                title.setText(label+"  "+progress+"%");
                if(fromUser){
                    prefs.edit().putInt(key,progress).apply();
                    if(preview.getChildCount()>0){
                        if("background".equals(key)){
                            android.widget.ImageView image=preview.findViewById(R.id.panel);
                            if(image!=null)image.setImageAlpha(ClockWidget.alpha(progress));
                        }else{
                            for(int id:new int[]{R.id.dim,R.id.bright,R.id.still}){
                                android.widget.ImageView image=preview.findViewById(id);
                                if(image!=null)image.setImageAlpha(ClockWidget.alpha(progress));
                            }
                        }
                    }
                }
            }
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){changed();}
        });
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);prefs=ClockWidget.prefs(this);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Color.parseColor("#090E12"));
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setGravity(Gravity.CENTER_VERTICAL);content.setPadding(dp(24),dp(48),dp(24),dp(48));
        scroll.addView(content);setContentView(scroll);
        content.addView(text("N O C T U R N E   /   1.2",12,"#A0C3C6"));
        TextView heading=text("O silêncio da noite",29,"#E3E7E6");heading.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));content.addView(heading);
        content.addView(text("Tamanho do widget",15,"#B9CFD1"));
        Spinner sizes=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,ClockWidget.NAMES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sizes.setAdapter(adapter);sizes.setSelection(preset);content.addView(sizes);
        preview=new FrameLayout(this);preview.setBackgroundColor(Color.parseColor("#0D1A1F"));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(148));pp.setMargins(0,dp(24),0,dp(24));content.addView(preview,pp);preview.post(()->selectSize(preset));
        sizes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> parent,View view,int position,long id){selectSize(position);}
            @Override public void onNothingSelected(AdapterView<?> parent){}
        });
        slider("Opacidade do fundo","background",ClockWidget.BACKGROUND);
        slider("Brilho dos olhos e estrelas","glow",ClockWidget.GLOW);
        Switch animation=new Switch(this);animation.setText("Animação suave");animation.setTextColor(Color.parseColor("#D2DFDF"));animation.setChecked(prefs.getBoolean("animate",true));content.addView(animation);
        animation.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("animate",checked).apply();changed();});
        Button reset=new Button(this);reset.setAllCaps(false);reset.setText("Restaurar estilo original");content.addView(reset);reset.setOnClickListener(v->{prefs.edit().clear().apply();ClockWidget.refreshAll(this);recreate();});
        Button add=new Button(this);add.setText("Adicionar à tela inicial");add.setAllCaps(false);content.addView(add);
        TextView hint=text("Escolha um formato e adicione à tela inicial. Para redimensionar um widget existente, pressione-o e arraste as alças, se o HyperOS permitir. Os ajustes de aparência valem para todos.",13,"#A1B4B8");hint.setPadding(0,dp(14),0,0);content.addView(hint);
        add.setOnClickListener(v->{AppWidgetManager manager=AppWidgetManager.getInstance(this);if(!manager.isRequestPinAppWidgetSupported()||!manager.requestPinAppWidget(new ComponentName(this,ClockWidget.PROVIDERS[preset]),null,null))Toast.makeText(this,"Adicione pelo menu Widgets da tela inicial.",Toast.LENGTH_LONG).show();});
    }
}