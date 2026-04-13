package com.widget.clockbattery;

import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;

public class UpdateService extends Service {

    private BroadcastReceiver tickReceiver;

    @Override
    public void onCreate() {
        super.onCreate();
        tickReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                refreshWidgets(context);
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(tickReceiver, filter);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        refreshWidgets(this);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (tickReceiver != null) {
            unregisterReceiver(tickReceiver);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void refreshWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, ClockBatteryWidget.class);
        int[] ids = manager.getAppWidgetIds(component);
        for (int id : ids) {
            ClockBatteryWidget.updateWidget(context, manager, id);
        }
    }
}
