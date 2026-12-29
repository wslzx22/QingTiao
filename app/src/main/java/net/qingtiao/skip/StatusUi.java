package net.qingtiao.skip;

import android.os.Handler;
import android.os.Looper;

// Observe connection changes only while a status screen is visible.
abstract class StatusUi extends Ui {
    ServiceState state;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final Runnable sync=new Runnable(){
        public void run(){
            if(state!=serviceState()) refresh();
            ui.postDelayed(this,1000);
        }
    };
    private void refresh(){
        state=serviceState();
        render();
    }
    abstract void render();
    @Override protected void onResume(){
        super.onResume();
        refresh();
        ui.postDelayed(sync,500);
    }
    @Override protected void onPause(){
        ui.removeCallbacks(sync);
        super.onPause();
    }
}
