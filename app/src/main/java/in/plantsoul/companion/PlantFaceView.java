package in.plantsoul.companion;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class PlantFaceView extends View {
    public enum Mood { IDLE, LISTENING, THINKING, TALKING, HAPPY, CURIOUS, SLEEPY, SURPRISED }
    private final Paint p = new Paint(3);
    private final HandlerTick tick = new HandlerTick();
    private Mood mood = Mood.IDLE;
    private long lastBlink = System.currentTimeMillis();
    private boolean blink = false;
    private float gazeX = 0f, gazeY = 0f, tilt = 0f;
    private final RectF face = new RectF();

    public PlantFaceView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); tick.run(); }
    public void setMood(Mood m) { mood = m; invalidate(); }
    public void reactToMotion(float x, float y) { gazeX = Math.max(-10, Math.min(10, x * 2)); gazeY = Math.max(-7, Math.min(7, y * 2)); tilt = x * 0.018f; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w=getWidth(), h=getHeight(), cx=w/2f, cy=h/2f;
        c.save(); c.translate(cx, cy); c.rotate(Math.max(-5,Math.min(5,tilt*40)));
        float potW=Math.min(w*.78f, 430), potH=Math.min(h*.62f, 360);
        float top= -potH*.20f;
        p.setColor(Color.rgb(112,190,153)); p.setShadowLayer(24,0,15,0x33000000);
        RectF body=new RectF(-potW/2,top,potW/2,top+potH);
        c.drawRoundRect(body,58,58,p); p.clearShadowLayer();
        p.setColor(Color.rgb(91,164,130)); c.drawRoundRect(new RectF(-potW/2+18,top+potH-42,potW/2-18,top+potH-14),16,16,p);
        // soil and simple leaves
        p.setColor(Color.rgb(91,65,48)); c.drawOval(new RectF(-potW*.36f,top-34,potW*.36f,top+12),p);
        drawLeaf(c,-42,top-70,-75); drawLeaf(c,8,top-105,10); drawLeaf(c,54,top-70,65);
        // glossy black screen
        face.set(-potW*.39f,top+potH*.20f,potW*.39f,top+potH*.70f);
        p.setColor(Color.rgb(13,22,23)); p.setShadowLayer(10,0,5,0x44000000); c.drawRoundRect(face,46,46,p); p.clearShadowLayer();
        float eyeY=face.centerY()-8, eyeGap=potW*.19f, eyeW=potW*.075f, eyeH=potH*.10f;
        boolean closed = blink || mood==Mood.SLEEPY;
        p.setColor(Color.rgb(195,255,224)); p.setStrokeWidth(7); p.setStrokeCap(Paint.Cap.ROUND);
        if(closed) {
            c.drawLine(-eyeGap-eyeW/2,eyeY,-eyeGap+eyeW/2,eyeY,p); c.drawLine(eyeGap-eyeW/2,eyeY,eyeGap+eyeW/2,eyeY,p);
        } else {
            c.drawOval(new RectF(-eyeGap-eyeW/2+gazeX,eyeY-eyeH/2+gazeY,-eyeGap+eyeW/2+gazeX,eyeY+eyeH/2+gazeY),p);
            c.drawOval(new RectF(eyeGap-eyeW/2+gazeX,eyeY-eyeH/2+gazeY,eyeGap+eyeW/2+gazeX,eyeY+eyeH/2+gazeY),p);
        }
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6); p.setColor(Color.rgb(195,255,224));
        float my=eyeY+eyeH*.95f;
        if(mood==Mood.HAPPY) c.drawArc(new RectF(-28,my-7,28,my+32),10,160,false,p);
        else if(mood==Mood.SURPRISED) { p.setStyle(Paint.Style.FILL); c.drawOval(new RectF(-9,my+2,9,my+26),p); }
        else if(mood==Mood.TALKING) { p.setStyle(Paint.Style.FILL); c.drawRoundRect(new RectF(-13,my+3,13,my+23),9,9,p); }
        else if(mood==Mood.SLEEPY) c.drawArc(new RectF(-25,my+3,25,my+25),190,160,false,p);
        else c.drawArc(new RectF(-22,my+2,22,my+22),15,150,false,p);
        p.setStyle(Paint.Style.FILL);
        if(mood==Mood.HAPPY || mood==Mood.LISTENING) { p.setColor(0x66ff9b9b); c.drawCircle(-eyeGap-17,eyeY+35,9,p); c.drawCircle(eyeGap+17,eyeY+35,9,p); }
        c.restore();
    }
    private void drawLeaf(Canvas c,float x,float y,float angle) {
        c.save(); c.rotate(angle,x,y); p.setColor(Color.rgb(53,137,91));
        c.drawOval(new RectF(x-17,y-43,x+17,y+10),p); p.setColor(Color.rgb(133,211,155)); p.setStrokeWidth(2);
        c.drawLine(x,y-36,x,y+2,p); c.restore();
    }
    private class HandlerTick implements Runnable {
        public void run(){ long now=System.currentTimeMillis(); blink=(now-lastBlink>3900 && now-lastBlink<4050); if(now-lastBlink>4100)lastBlink=now; invalidate(); postDelayed(this,100); }
    }
}
