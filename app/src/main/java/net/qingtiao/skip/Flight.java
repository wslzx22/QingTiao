package net.qingtiao.skip;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Decorative paper plane in the status panel. */
final class Flight extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    Flight(Context c) { super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
    private void shape(Canvas c,int color,float... coordinates) {
        p.setColor(color);p.setStyle(Paint.Style.FILL);path.reset();
        path.moveTo(coordinates[0],coordinates[1]);
        for(int i=2; i<coordinates.length; i+=2) path.lineTo(coordinates[i],coordinates[i+1]);
        path.close();c.drawPath(path,p);
    }
    private void star(Canvas c,float x,float y,float s) {
        shape(c,0xffdbfca1,x,y-s,x+.24f*s,y-.25f*s,x+s,y,x+.24f*s,y+.25f*s,x,y+s,
                x-.24f*s,y+.25f*s,x-s,y,x-.24f*s,y-.25f*s);
    }
    @Override protected void onDraw(Canvas c) {
        float scale=Math.min(getWidth()/160f,getHeight()/156f);
        c.translate((getWidth()-scale*160)/2,(getHeight()-scale*156)/2);c.scale(scale,scale);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(0x2268d6ae);
        c.drawCircle(92,72,64,p);c.drawCircle(92,72,83,p);
        path.reset();path.moveTo(0,150);
        path.cubicTo(49,169,79,113,46,111);path.cubicTo(15,109,41,155,77,92);
        p.setStrokeWidth(1.8f);p.setColor(0xff85d3a7);
        p.setPathEffect(new DashPathEffect(new float[]{4,5},0)); c.drawPath(path,p);p.setPathEffect(null);
        shape(c,0xff53bf96,57,72,141,22,74,103);
        shape(c,0xff2e956e,74,103,79,80,99,88);
        shape(c,0xfff1ffcb,24,57,141,22,59,74);
        shape(c,0xffc6f67d,70,78,141,22,111,101);
        shape(c,0xff8fdda5,70,78,74,103,81,84);
        star(c,42,27,7);star(c,133,112,6);star(c,18,89,4);
        p.setColor(0xff8adfb1);c.drawCircle(89,18,2,p);c.drawCircle(145,77,2.4f,p);
    }
}
