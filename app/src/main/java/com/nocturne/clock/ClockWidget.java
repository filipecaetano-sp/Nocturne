package com.nocturne.clock;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.SizeF;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
public class ClockWidget extends AppWidgetProvider {
    static final String PREFS="appearance";
    static final int BACKGROUND=38, GLOW=85;
    static final Class<?>[] PROVIDERS={CompactWidget.class,WideWidget.class,SquareWidget.class,ClockWidget.class,LargeWidget.class};
    static final String[] NAMES={"2 × 1 — compacto","4 × 1 — faixa","2 × 2 — quadrado","4 × 2 — clássico","4 × 3 — grande"};
    static final int[][] SIZES={{125,54},{300,54},{144,140},{300,140},{300,210}};
    static int alpha(int percent){return Math.round(Math.max(0,Math.min(100,percent))*2.55f);}
    static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
    static RemoteViews appearance(Context c,int width,int height){
        width=Math.max(60,width);height=Math.max(35,height);
        boolean compact=height<92;
        boolean square=!compact && width<height*1.35f;
        boolean artVisible=!compact||width>=200;
        boolean mark=!compact&&height>=112;
        boolean dateVisible=height>=44;
        int layout=compact?R.layout.clock_compact:square?R.layout.clock_square:R.layout.clock_widget;
        float textWidth=square?width-12:width*(artVisible?(compact?.70f:.65f):1f)-12;
        float textHeight=square?height*.65f:height;
        float verticalLimit=(textHeight-(mark?34:dateVisible?16:6))*.82f;
        float clock=Math.max(14f,Math.min(96f,Math.min(textWidth/2.62f,verticalLimit)));
        SharedPreferences p=prefs(c);
        RemoteViews r=new RemoteViews(c.getPackageName(),layout);
        r.setInt(R.id.panel,"setImageAlpha",alpha(p.getInt("background",BACKGROUND)));
        int strength=alpha(p.getInt("glow",GLOW));
        for(int id:new int[]{R.id.dim,R.id.bright,R.id.still})r.setInt(id,"setImageAlpha",strength);
        boolean animate=p.getBoolean("animate",true)&&artVisible;
        r.setViewVisibility(R.id.art,artVisible?View.VISIBLE:View.GONE);
        r.setViewVisibility(R.id.atmosphere,animate?View.VISIBLE:View.GONE);
        r.setViewVisibility(R.id.still,artVisible&&!animate?View.VISIBLE:View.GONE);
        r.setViewVisibility(R.id.divider,mark?View.VISIBLE:View.GONE);
        r.setViewVisibility(R.id.wordmark,mark?View.VISIBLE:View.GONE);
        r.setViewVisibility(R.id.date,dateVisible?View.VISIBLE:View.GONE);
        r.setTextViewTextSize(R.id.time,TypedValue.COMPLEX_UNIT_SP,clock);
        r.setTextViewTextSize(R.id.date,TypedValue.COMPLEX_UNIT_SP,width<170?9f:width<285?10f:Math.min(14f,10f+(height-120)*.025f));
        return r;
    }
    private static RemoteViews clickable(Context c,int id,int w,int h){
        RemoteViews r=appearance(c,w,h);
        PendingIntent tap=PendingIntent.getActivity(c,id,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        r.setOnClickPendingIntent(R.id.widget_root,tap);
        return r;
    }
    static void update(Context c,AppWidgetManager manager,int id){
        Bundle options=manager.getAppWidgetOptions(id);
        if(Build.VERSION.SDK_INT>=31){
            ArrayList<SizeF> sizes=options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);
            if(sizes!=null&&!sizes.isEmpty()&&sizes.size()<=16){
                Map<SizeF,RemoteViews> views=new LinkedHashMap<>();
                for(SizeF size:sizes)if(size.getWidth()>0&&size.getHeight()>0)
                    views.put(size,clickable(c,id,Math.round(size.getWidth()),Math.round(size.getHeight())));
                if(!views.isEmpty()){
                    manager.updateAppWidget(id,new RemoteViews(views));
                    return;
                }
            }
        }
        int w=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,300);
        int h=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,140));
        manager.updateAppWidget(id,clickable(c,id,w>0?w:300,h>0?h:140));
    }
    static void refreshAll(Context c){
        AppWidgetManager manager=AppWidgetManager.getInstance(c);
        for(Class<?> provider:PROVIDERS)for(int id:manager.getAppWidgetIds(new ComponentName(c,provider)))update(c,manager,id);
    }
    @Override public void onUpdate(Context c,AppWidgetManager manager,int[] ids){for(int id:ids)update(c,manager,id);}
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager manager,int id,Bundle options){update(c,manager,id);}
}
