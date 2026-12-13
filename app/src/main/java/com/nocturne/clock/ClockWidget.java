package com.nocturne.clock;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
public final class ClockWidget extends AppWidgetProvider {
    static final String PREFS="appearance";
    static final int BACKGROUND=38, GLOW=85;
    static int alpha(int percent) { return Math.round(Math.max(0,Math.min(100,percent))*2.55f); }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE); }
    static float clockSize(int width, int height) {
        return Math.max(38f,Math.min(64f,Math.min((width*.64f-18f)/2.75f,height*.51f)));
    }
    static RemoteViews appearance(Context c,int width,int height) {
        SharedPreferences p=prefs(c);
        RemoteViews r=new RemoteViews(c.getPackageName(),R.layout.clock_widget);
        r.setInt(R.id.panel,"setImageAlpha",alpha(p.getInt("background",BACKGROUND)));
        int strength=alpha(p.getInt("glow",GLOW));
        for(int id:new int[]{R.id.dim,R.id.bright,R.id.still}) r.setInt(id,"setImageAlpha",strength);
        boolean animate=p.getBoolean("animate",true);
        r.setViewVisibility(R.id.atmosphere,animate?View.VISIBLE:View.GONE);
        r.setViewVisibility(R.id.still,animate?View.GONE:View.VISIBLE);
        r.setTextViewTextSize(R.id.time,TypedValue.COMPLEX_UNIT_SP,clockSize(width,height));
        r.setTextViewTextSize(R.id.date,TypedValue.COMPLEX_UNIT_SP,width<285?9:10);
        return r;
    }
    static void update(Context c,AppWidgetManager manager,int id) {
        Bundle options=manager.getAppWidgetOptions(id);
        int w=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,330);
        int h=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,148);
        RemoteViews r=appearance(c,w>0?w:330,h>0?h:148);
        PendingIntent tap=PendingIntent.getActivity(c,id,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        r.setOnClickPendingIntent(R.id.widget_root,tap);
        manager.updateAppWidget(id,r);
    }
    static void refreshAll(Context c) {
        AppWidgetManager manager=AppWidgetManager.getInstance(c);
        for(int id:manager.getAppWidgetIds(new ComponentName(c,ClockWidget.class))) update(c,manager,id);
    }
    @Override public void onUpdate(Context c,AppWidgetManager manager,int[] ids) {
        for(int id:ids) update(c,manager,id);
    }
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager manager,int id,Bundle options) {
        update(c,manager,id);
    }
}