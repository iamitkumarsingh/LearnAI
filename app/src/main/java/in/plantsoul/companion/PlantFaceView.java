package in.plantsoul.companion;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.os.Handler;
import android.os.Looper;

public class PlantFaceView extends View {
    public enum Mood { IDLE, LISTENING, THINKING, TALKING, HAPPY, CURIOUS, SLEEPY, SURPRISED, LOVE, SOFT, EXCITED, WINK, CONFUSED }
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Mood mood=Mood.IDLE;
    private long lastBlink=System.currentTimeMillis(),moodStarted=System.currentTimeMillis();
    private float blink=0,gazeX=0,gazeY=0,tilt=0,voiceLevel=0,breath=0,look=0,ambient=80;
    private boolean nearby=false;
    private final Runnable animator=new Runnable(){public void run(){
        long now=System.currentTimeMillis();float since=(now-lastBlink)/1000f;
        if(since>4.1f){blink=1;if(since>4.26f){lastBlink=now;blink=0;}}else if(since>3.95f)blink=(since-3.95f)/.15f;else blink=0;
        breath=(float)Math.sin(now/1000.0)*.014f;look=(float)Math.sin(now/2100.0)*.025f;voiceLevel*=.88f;
        if(mood!=Mood.IDLE&&mood!=Mood.LISTENING&&mood!=Mood.TALKING&&now-moodStarted>4200){mood=Mood.IDLE;moodStarted=now;}
        invalidate();handler.postDelayed(this,16);
    }};
    public PlantFaceView(Context c){super(c);setLayerType(View.LAYER_TYPE_HARDWARE,null);handler.post(animator);}
    public void setMood(Mood m){if(mood!=m){mood=m;moodStarted=System.currentTimeMillis();invalidate();}}
    public void setVoiceLevel(float v){voiceLevel=Math.min(1,Math.max(0,v/12f));}
    public void setAmbientLight(float v){ambient=v;invalidate();}
    public void setNearby(boolean v){nearby=v;invalidate();}
    public void reactToMotion(float x,float y){gazeX=lerp(gazeX,clamp(x/25f,-.24f,.24f),.25f);gazeY=lerp(gazeY,clamp(y/32f,-.17f,.17f),.25f);tilt=clamp(x/220f,-.025f,.025f);}
    public void reactToRotation(float x,float y){gazeX=clamp(gazeX+y*.004f,-.25f,.25f);gazeY=clamp(gazeY+x*.004f,-.17f,.17f);}
    private float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
    private float lerp(float a,float b,float t){return a+(b-a)*t;}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float w=getWidth(),h=getHeight();float scale=Math.min(w/420f,h/740f);
        c.save();c.translate(w/2f,h/2f);c.scale(scale,scale);c.rotate((float)Math.toDegrees(tilt));
        float y=-25+breath*100,gap=100,ew=116,eh=148,eyeOpen=1;
        if(mood==Mood.HAPPY||mood==Mood.LOVE||mood==Mood.EXCITED){eh=112;y-=8;}
        if(mood==Mood.SLEEPY){eyeOpen=.18f;}
        if(mood==Mood.SURPRISED||mood==Mood.EXCITED){ew=130;eh=170;}
        if(mood==Mood.LISTENING){ew=122;eh=158;}
        if(mood==Mood.THINKING){gazeX=lerp(gazeX,.12f,.08f);gazeY=lerp(gazeY,-.08f,.08f);}
        if(mood==Mood.CURIOUS){gazeX=lerp(gazeX,-.08f,.08f);gazeY=lerp(gazeY,-.08f,.08f);ew=122;}
        float lid=clamp(1-blink,0,1)*eyeOpen;
        drawEye(c,-gap,y,ew,eh*lid);drawEye(c,gap,y,ew,eh*lid);
        if(mood==Mood.HAPPY||mood==Mood.LOVE||mood==Mood.EXCITED){p.setColor(0xffff9db0);p.setAlpha(160);c.drawCircle(-gap-62,y+88,13,p);c.drawCircle(gap+62,y+88,13,p);p.setAlpha(255);}
        if(mood==Mood.LOVE)drawHeart(c,0,y+202,20);
        if(mood==Mood.CONFUSED){p.setColor(0xffbaffd6);p.setTextSize(35);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("?",-10,y-120,p);}
        if(mood==Mood.WINK){p.setColor(0xffbaffd6);p.setStrokeWidth(9);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(gap-35,y,gap+35,y,p);}
        drawMouth(c,y+205);
        // Soft ambient halo reacts to proximity and light sensor.
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0x2239d68c);c.drawCircle(0,0,260+(nearby?12:0),p);p.setStyle(Paint.Style.FILL);
        c.restore();
    }
    private void drawEye(Canvas c,float x,float y,float ew,float eh){
        if(eh<5){p.setColor(0xffbaffd6);p.setStrokeWidth(9);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x-ew*.42f,y,x+ew*.42f,y,p);return;}
        RectF outer=new RectF(x-ew/2-12,y-eh/2-14,x+ew/2+12,y+eh/2+14);
        p.setColor(0xff183b30);p.setShadowLayer(28,0,8,0xaa000000);c.drawRoundRect(outer,78,78,p);p.clearShadowLayer();
        RectF inner=new RectF(x-ew/2,y-eh/2,x+ew/2,y+eh/2);
        p.setColor(0xffbaffd6);c.drawRoundRect(inner,68,68,p);
        float px=x+gazeX*145+look*30,py=y+gazeY*100;
        p.setColor(0xff15392e);c.drawOval(new RectF(px-28,py-37,px+28,py+37),p);
        p.setColor(Color.WHITE);c.drawCircle(px-10,py-18,10,p);c.drawCircle(px+13,py+11,4,p);
        p.setColor(0x4473dca4);c.drawRoundRect(new RectF(inner.left+8,inner.top+8,inner.right-8,inner.top+25),18,18,p);
    }
    private void drawMouth(Canvas c,float y){
        p.setColor(0xffb9f6d0);p.setStrokeWidth(7);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);
        if(mood==Mood.TALKING){p.setStyle(Paint.Style.FILL);float r=5+voiceLevel*18;c.drawOval(new RectF(-r,y-r*1.3f,r,y+r*1.3f),p);}
        else if(mood==Mood.HAPPY||mood==Mood.LOVE||mood==Mood.EXCITED)c.drawArc(new RectF(-25,y-13,25,y+20),8,164,false,p);
        else if(mood==Mood.SURPRISED)c.drawOval(new RectF(-10,y-5,10,y+20),p);
        else if(mood==Mood.SOFT)c.drawArc(new RectF(-18,y+2,18,y+25),195,150,false,p);
        else if(mood==Mood.SLEEPY)c.drawLine(-13,y,13,y,p);
        else c.drawArc(new RectF(-16,y-5,16,y+14),12,155,false,p);
        p.setStyle(Paint.Style.FILL);
    }
    private void drawHeart(Canvas c,float x,float y,float s){p.setColor(0xffff8eaa);Path path=new Path();path.moveTo(x,y+s);path.cubicTo(x-s*2,y-s/2,x-s,y-s*1.7f,x,y-s*.65f);path.cubicTo(x+s,y-s*1.7f,x+s*2,y-s/2,x,y+s);c.drawPath(path,p);}
    @Override protected void onDetachedFromWindow(){handler.removeCallbacks(animator);super.onDetachedFromWindow();}
}
