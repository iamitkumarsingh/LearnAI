package in.plantsoul.companion;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.os.Handler;
import android.os.Looper;

public class PlantFaceView extends View {
    public enum Mood { IDLE, LISTENING, THINKING, TALKING, HAPPY, CURIOUS, SLEEPY, SURPRISED, LOVE }
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Mood mood=Mood.IDLE;
    private long lastBlink=System.currentTimeMillis();
    private float blink=0f,gazeX=0f,gazeY=0f,tilt=0f,voiceLevel=0f;
    private float breath=0f,look=0f;
    private final Runnable animator=new Runnable(){public void run(){long now=System.currentTimeMillis();float since=(now-lastBlink)/1000f;if(since>4.2f){blink=1f; if(since>4.34f){lastBlink=now;blink=0f;}}else if(since>4.05f)blink=(since-4.05f)/.15f;else blink=0f;breath=(float)Math.sin(now/850.0)*.018f;look=(float)Math.sin(now/1900.0)*.025f;voiceLevel*=.82f;invalidate();handler.postDelayed(this,16);}};
    public PlantFaceView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);handler.post(animator);}
    public void setMood(Mood m){mood=m;invalidate();}
    public void cycleMood(){Mood[] a=Mood.values();mood=a[(mood.ordinal()+1)%a.length];invalidate();}
    public void setVoiceLevel(float v){voiceLevel=Math.min(1f,Math.max(0f,v/12f));}
    public void reactToMotion(float x,float y){gazeX=Math.max(-.22f,Math.min(.22f,x/24f));gazeY=Math.max(-.15f,Math.min(.15f,y/30f));tilt=Math.max(-.035f,Math.min(.035f,x/180f));}
    public void reactToRotation(float x,float y){gazeX=Math.max(-.24f,Math.min(.24f,gazeX+y*.008f));gazeY=Math.max(-.16f,Math.min(.16f,gazeY+x*.008f));}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2f,cy=h/2f;
        c.save();c.translate(cx,cy);c.rotate((float)Math.toDegrees(tilt));
        float scale=Math.min(w/430f,h/760f);c.scale(scale,scale);
        float eyeY=-24+breath*120, gap=105, eyeW=116, eyeH=150;
        float widen=1f,open=1f;
        if(mood==Mood.HAPPY||mood==Mood.LOVE){eyeH=105;eyeY-=10;}
        if(mood==Mood.SLEEPY)open=.18f;
        if(mood==Mood.SURPRISED){eyeW=128;eyeH=175;}
        if(mood==Mood.THINKING){gazeX=.13f;gazeY=-.09f;}
        if(mood==Mood.CURIOUS){gazeX=-.08f;gazeY=-.08f;widen=1.13f;}
        if(mood==Mood.LISTENING){eyeW=122;eyeH=164;}
        float lid=Math.max(.05f,Math.min(1f,1f-blink))*open;
        drawEye(c,-gap,eyeY,eyeW*widen,eyeH*lid);
        drawEye(c,gap,eyeY,eyeW*widen,eyeH*lid);
        if(mood==Mood.HAPPY||mood==Mood.LOVE){p.setColor(0xffff9cae);p.setAlpha(155);c.drawCircle(-gap-64,eyeY+90,13,p);c.drawCircle(gap+64,eyeY+90,13,p);p.setAlpha(255);}
        if(mood==Mood.LOVE){drawHeart(c,0,eyeY+205,18);}
        // Tiny breathing / talking mouth, kept secondary to the eyes.
        p.setColor(0xffb9f6d0);p.setStrokeWidth(7);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);
        float mouthY=eyeY+205;
        if(mood==Mood.TALKING){p.setStyle(Paint.Style.FILL);float r=5+voiceLevel*17;c.drawOval(new RectF(-r,mouthY-r*1.25f,r,mouthY+r*1.25f),p);}
        else if(mood==Mood.HAPPY||mood==Mood.LOVE)c.drawArc(new RectF(-24,mouthY-12,24,mouthY+19),8,164,false,p);
        else if(mood==Mood.SURPRISED){p.setStyle(Paint.Style.FILL);c.drawCircle(0,mouthY+2,10,p);}
        else if(mood==Mood.SLEEPY)c.drawLine(-13,mouthY,13,mouthY,p);
        else c.drawArc(new RectF(-15,mouthY-5,15,mouthY+12),12,155,false,p);
        p.setStyle(Paint.Style.FILL);c.restore();
    }
    private void drawEye(Canvas c,float x,float y,float ew,float eh){
        if(eh<5){p.setColor(0xffbaffd6);p.setStrokeWidth(9);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x-ew*.42f,y,x+ew*.42f,y,p);return;}
        RectF outer=new RectF(x-ew/2-10,y-eh/2-12,x+ew/2+10,y+eh/2+12);
        p.setColor(0xff183b30);p.setShadowLayer(25,0,8,0x99000000);c.drawRoundRect(outer,75,75,p);p.clearShadowLayer();
        RectF inner=new RectF(x-ew/2,y-eh/2,x+ew/2,y+eh/2);
        p.setColor(0xffbaffd6);c.drawRoundRect(inner,65,65,p);
        float px=x+gazeX*150+look*40,py=y+gazeY*110;
        p.setColor(0xff163d31);c.drawOval(new RectF(px-27,py-36,px+27,py+36),p);
        p.setColor(Color.WHITE);c.drawCircle(px-9,py-17,9,p);c.drawCircle(px+12,py+10,4,p);
        p.setColor(0x3373dca4);c.drawRoundRect(new RectF(inner.left+8,inner.top+8,inner.right-8,inner.top+25),20,20,p);
    }
    private void drawHeart(Canvas c,float x,float y,float s){p.setColor(0xffff8eaa);Path path=new Path();path.moveTo(x,y+s);path.cubicTo(x-s*2,y-s/2,x-s,y-s*1.7f,x,y-s*.65f);path.cubicTo(x+s,y-s*1.7f,x+s*2,y-s/2,x,y+s);c.drawPath(path,p);}
}
