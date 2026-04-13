package com.widget.clockbattery;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockBatteryWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int widgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (Intent.ACTION_TIME_TICK.equals(action)
                || Intent.ACTION_BATTERY_CHANGED.equals(action)
                || Intent.ACTION_BATTERY_LOW.equals(action)
                || Intent.ACTION_BATTERY_OKAY.equals(action)
                || AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            ComponentName component = new ComponentName(context, ClockBatteryWidget.class);
            int[] ids = manager.getAppWidgetIds(component);
            for (int id : ids) {
                updateWidget(context, manager, id);
            }
        }
    }

    static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        // 获取当前时间 - 分开小时和分钟
        SimpleDateFormat hourFmt = new SimpleDateFormat("HH", Locale.getDefault());
        SimpleDateFormat minFmt  = new SimpleDateFormat("mm", Locale.getDefault());
        SimpleDateFormat dateFmt = new SimpleDateFormat("MM月dd日 EEE", Locale.CHINESE);
        Date now = new Date();
        String hourStr = hourFmt.format(now);
        String minStr  = minFmt.format(now);
        String dateStr = dateFmt.format(now);

        // 获取电量信息
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = context.registerReceiver(null, ifilter);
        int level = 0;
        int status = BatteryManager.BATTERY_STATUS_UNKNOWN;
        if (batteryStatus != null) {
            int lvl   = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            level  = (int) ((lvl / (float) scale) * 100);
            status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS,
                    BatteryManager.BATTERY_STATUS_UNKNOWN);
        }

        boolean isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL);

        // 4 段颜色：≤25% 红，≤50% 橙，≤75% 黄，>75% 绿
        int batteryColor;
        if (level <= 25) {
            batteryColor = 0xFFFF3B30;   // 红
        } else if (level <= 50) {
            batteryColor = 0xFFFF9500;   // 橙
        } else if (level <= 75) {
            batteryColor = 0xFFFFD60A;   // 黄
        } else {
            batteryColor = 0xFF34C759;   // 绿
        }

        // 充电标识
        String chargingStr = isCharging ? "⚡" : "";

        // 更新 RemoteViews
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
        views.setTextViewText(R.id.tv_hour,        hourStr);
        views.setTextViewText(R.id.tv_minute,      minStr);
        views.setTextViewText(R.id.tv_date,        dateStr);
        views.setTextViewText(R.id.tv_battery_num, String.valueOf(level));
        views.setTextViewText(R.id.tv_charging,    chargingStr);

        views.setTextColor(R.id.tv_battery_num, batteryColor);

        manager.updateAppWidget(widgetId, views);
    }

    // 保留兼容接口（UpdateService 调用）
    private static String getBatteryIcon(int level) {
        return level >= 30 ? "🔋" : "🪫";
    }
}
