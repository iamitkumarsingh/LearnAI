package in.plantsoul.companion;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity implements SensorEventListener {
    private PlantFaceView face;
    private TextView status, chat;
    private EditText message;
    private ScrollView scroll;
    private ChatBrain brain;
    private TextToSpeech tts;
    private SensorManager sensors;
    private Sensor accel, gyro;
    private SpeechRecognizer recognizer;
    private boolean listening=false;
    private final int audioPermission=41;

    @Override public void onCreate(Bundle b){
        super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);
        brain=new ChatBrain(this);
        tts=new TextToSpeech(this, code -> { if(code==TextToSpeech.SUCCESS)tts.setSpeechRate(.94f); });
        sensors=(SensorManager)getSystemService(SENSOR_SERVICE);
        accel=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER); gyro=sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        buildUi();
        addLine("PLANTSOUL","Hiii! I’m your little leafy buddy. Tap the mic or type to talk to me. 🌱");
        if(SpeechRecognizer.isRecognitionAvailable(this))recognizer=SpeechRecognizer.createSpeechRecognizer(this);
    }
    private void buildUi(){
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(22,16,22,12); root.setBackgroundColor(Color.rgb(238,247,239));
        TextView brand=new TextView(this); brand.setText("PLANTSOUL   ✿"); brand.setTextColor(Color.rgb(37,91,64)); brand.setTextSize(21); brand.setTypeface(null,1); brand.setGravity(Gravity.CENTER); root.addView(brand,new LinearLayout.LayoutParams(-1,48));
        face=new PlantFaceView(this); root.addView(face,new LinearLayout.LayoutParams(-1,0,4));
        status=new TextView(this); status.setText("A little friend, always growing."); status.setTextColor(Color.rgb(67,112,85)); status.setGravity(Gravity.CENTER); status.setTextSize(14); root.addView(status,new LinearLayout.LayoutParams(-1,32));
        scroll=new ScrollView(this); scroll.setFillViewport(false); chat=new TextView(this); chat.setTextColor(Color.rgb(39,61,48)); chat.setTextSize(14); chat.setPadding(12,8,12,8); scroll.addView(chat); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,2));
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL);
        message=new EditText(this); message.setSingleLine(true); message.setHint("Say something to me…"); message.setTextSize(15); bar.addView(message,new LinearLayout.LayoutParams(0,54,1));
        Button send=new Button(this); send.setText("Send"); bar.addView(send);
        Button mic=new Button(this); mic.setText("🎙"); bar.addView(mic);
        root.addView(bar,new LinearLayout.LayoutParams(-1,58));
        Button settings=new Button(this); settings.setText("AI connection settings (optional)"); root.addView(settings,new LinearLayout.LayoutParams(-1,44));
        send.setOnClickListener(v->{String s=message.getText().toString().trim(); if(!s.isEmpty()){message.setText(""); ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(message.getWindowToken(),0); talk(s);}});
        message.setOnEditorActionListener((v,a,e)->{send.performClick();return true;});
        mic.setOnClickListener(v->startListening());
        settings.setOnClickListener(v->showSettings());
        face.setOnClickListener(v->{face.setMood(PlantFaceView.Mood.HAPPY); status.setText("Hehe! You booped my nose. 💚");});
        setContentView(root);
    }
    private void addLine(String who,String text){ chat.append(who+": "+text+"\n\n"); scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN)); }
    private void talk(String text){
        addLine("YOU",text); face.setMood(PlantFaceView.Mood.THINKING); status.setText("Thinking leafy thoughts…");
        brain.reply(text, answer->runOnUiThread(()->{
            addLine("PLANTSOUL",answer); face.setMood(PlantFaceView.Mood.TALKING); status.setText("A little leaf says hello.");
            if(tts!=null)tts.speak(answer,TextToSpeech.QUEUE_FLUSH,null,"plantsoul-reply");
            new Handler().postDelayed(()->face.setMood(PlantFaceView.Mood.HAPPY),1800);
        }));
    }
    private void startListening(){
        if(recognizer==null){status.setText("Speech recognition service isn’t available on this phone."); return;}
        if(checkSelfPermission("android.permission.RECORD_AUDIO")!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},audioPermission);return;}
        if(listening){recognizer.cancel(); listening=false; face.setMood(PlantFaceView.Mood.IDLE);return;}
        recognizer.setRecognitionListener(new RecognitionListener(){
            public void onReadyForSpeech(Bundle p){listening=true;face.setMood(PlantFaceView.Mood.LISTENING);status.setText("I’m listening…");}
            public void onBeginningOfSpeech(){} public void onRmsChanged(float r){} public void onBufferReceived(byte[] b){}
            public void onEndOfSpeech(){listening=false;face.setMood(PlantFaceView.Mood.THINKING);status.setText("Thinking…");}
            public void onError(int e){listening=false;face.setMood(PlantFaceView.Mood.IDLE);status.setText("I didn’t catch that. Try again?");}
            public void onResults(Bundle b){listening=false;ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())talk(a.get(0));}
            public void onPartialResults(Bundle b){} public void onEvent(int t,Bundle b){}
        });
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,false);recognizer.startListening(i);
    }
    private void showSettings(){
        LinearLayout l=new LinearLayout(this);l.setPadding(20,8,20,8);l.setOrientation(1);
        EditText endpoint=new EditText(this);endpoint.setHint("Chat completions URL (optional)");l.addView(endpoint);
        EditText model=new EditText(this);model.setHint("Model name");l.addView(model);
        EditText key=new EditText(this);key.setHint("API key (optional)");key.setInputType(129);l.addView(key);
        new AlertDialog.Builder(this).setTitle("Connect an optional AI service").setMessage("Leave blank to use PLANTSOUL’s built-in offline demo replies. A configured endpoint sends your messages to that service.").setView(l).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{brain.saveConfig(endpoint.getText().toString(),key.getText().toString(),model.getText().toString());status.setText("Connection settings saved on this phone.");}).show();
    }
    @Override public void onSensorChanged(SensorEvent e){
        if(e.sensor.getType()==Sensor.TYPE_ACCELEROMETER){face.reactToMotion(e.values[0],e.values[1]); if(Math.abs(e.values[0])>4.5||Math.abs(e.values[1])>4.5){face.setMood(PlantFaceView.Mood.SURPRISED);status.setText("Whoa! A little wobble! 🌱");}}
        if(e.sensor.getType()==Sensor.TYPE_GYROSCOPE && (Math.abs(e.values[0])+Math.abs(e.values[1])+Math.abs(e.values[2])>1.8)){face.setMood(PlantFaceView.Mood.CURIOUS);}
    }
    @Override public void onAccuracyChanged(Sensor s,int a){}
    @Override protected void onResume(){super.onResume();if(accel!=null)sensors.registerListener(this,accel,SensorManager.SENSOR_DELAY_UI);if(gyro!=null)sensors.registerListener(this,gyro,SensorManager.SENSOR_DELAY_UI);}
    @Override protected void onPause(){super.onPause();sensors.unregisterListener(this);if(recognizer!=null)recognizer.cancel();}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==audioPermission&&g.length>0&&g[0]==0)startListening();}
    @Override protected void onDestroy(){if(recognizer!=null)recognizer.destroy();if(tts!=null)tts.shutdown();super.onDestroy();}
}
