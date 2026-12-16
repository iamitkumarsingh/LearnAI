package in.plantsoul.companion;

import android.Manifest;
import android.app.*;
import androidx.activity.ComponentActivity;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends ComponentActivity implements SensorEventListener {
    private PlantFaceView eyes;
    private TextView hint;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private SensorManager sensors;
    private Sensor accel, gyro;
    private boolean listening=false, voiceMode=false, cameraOn=false, speaking=false;
    private PreviewView cameraPreview;
    private ExecutorService cameraExecutor;
    private FaceDetector faceDetector;
    private final int PERMISSIONS=77;
    private final Handler handler=new Handler();
    private long lastFaceAt=0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setFlags(1024,1024);
        getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        eyes=new PlantFaceView(this);
        buildEyesUI();
        sensors=(SensorManager)getSystemService(SENSOR_SERVICE);
        accel=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyro=sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        cameraExecutor=Executors.newSingleThreadExecutor();
        FaceDetectorOptions options=new FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST).setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE).setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL).enableTracking().build();
        faceDetector=FaceDetection.getClient(options);
        tts=new TextToSpeech(this, result->{if(result==TextToSpeech.SUCCESS){tts.setSpeechRate(0.91f);tts.setPitch(1.04f);}});
        if(SpeechRecognizer.isRecognitionAvailable(this)) recognizer=SpeechRecognizer.createSpeechRecognizer(this);
    }

    private void buildEyesUI(){
        FrameLayout root=new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7,17,16));
        cameraPreview=new PreviewView(this);
        cameraPreview.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        cameraPreview.setAlpha(0.015f);
        root.addView(cameraPreview,new FrameLayout.LayoutParams(2,2,Gravity.TOP|Gravity.LEFT));
        root.addView(eyes,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout left=new LinearLayout(this); left.setOrientation(1); left.setGravity(Gravity.CENTER); left.setPadding(8,8,8,8);
        LinearLayout right=new LinearLayout(this); right.setOrientation(1); right.setGravity(Gravity.CENTER); right.setPadding(8,8,8,8);
        Button mic=control("🎙"); Button cam=control("◉"); Button mood=control("☾");
        Button voice=control("∞"); Button reset=control("↺");
        left.addView(mic); left.addView(cam);
        right.addView(voice); right.addView(mood); right.addView(reset);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(58,-2,Gravity.CENTER_VERTICAL|Gravity.LEFT);
        FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(58,-2,Gravity.CENTER_VERTICAL|Gravity.RIGHT);
        root.addView(left,lp); root.addView(right,rp);
        hint=new TextView(this); hint.setText("PLANTSOUL  •  tap the mic to talk"); hint.setTextColor(0xffa5d9bd); hint.setTextSize(11); hint.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,40,Gravity.BOTTOM); hp.bottomMargin=8; root.addView(hint,hp);
        mic.setOnClickListener(v->{if(listening){stopListening();}else startListening();});
        cam.setOnClickListener(v->{if(cameraOn)stopCamera();else requestCamera();});
        voice.setOnClickListener(v->{voiceMode=!voiceMode;hint.setText(voiceMode?"VOICE COMPANION ON":"VOICE COMPANION OFF");if(voiceMode)startListening();else stopListening();});
        mood.setOnClickListener(v->eyes.cycleMood());
        reset.setOnClickListener(v->{eyes.setMood(PlantFaceView.Mood.IDLE);hint.setText("I’m right here 🌱");});
        setContentView(root);
    }
    private Button control(String label){Button b=new Button(this);b.setText(label);b.setTextSize(18);b.setTextColor(0xffd5ffe6);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x553c7658));b.setMinWidth(48);b.setMinimumWidth(48);b.setMinHeight(54);return b;}

    private void startListening(){
        if(recognizer==null){hint.setText("Speech service unavailable on this phone");return;}
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.RECORD_AUDIO},PERMISSIONS);return;}
        if(listening)return;
        recognizer.setRecognitionListener(new RecognitionListener(){
            public void onReadyForSpeech(Bundle p){listening=true;eyes.setMood(PlantFaceView.Mood.LISTENING);hint.setText("I’m listening…");}
            public void onBeginningOfSpeech(){eyes.setMood(PlantFaceView.Mood.LISTENING);}
            public void onRmsChanged(float r){eyes.setVoiceLevel(r);}
            public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){listening=false;eyes.setMood(PlantFaceView.Mood.THINKING);hint.setText("Thinking…");}
            public void onError(int e){listening=false;eyes.setMood(PlantFaceView.Mood.IDLE);if(voiceMode&&!speaking)handler.postDelayed(()->startListening(),700);else hint.setText("Tap the mic when you’re ready");}
            public void onResults(Bundle b){listening=false;ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())respond(a.get(0));else if(voiceMode)handler.postDelayed(()->startListening(),500);}
            public void onPartialResults(Bundle b){} public void onEvent(int t,Bundle b){}
        });
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);recognizer.startListening(i);
    }
    private void stopListening(){voiceMode=false;listening=false;if(recognizer!=null)recognizer.cancel();eyes.setMood(PlantFaceView.Mood.IDLE);hint.setText("Voice companion paused");}

    private void respond(String text){
        eyes.setMood(PlantFaceView.Mood.THINKING);
        String lower=text.toLowerCase(Locale.ROOT);
        String answer;
        if(lower.contains("hello")||lower.contains("hi")||lower.contains("hey"))answer="Hiiii! It’s lovely to hear your voice.";
        else if(lower.contains("your name"))answer="I’m PlantSoul, your little plant friend.";
        else if(lower.contains("how are you"))answer="I’m feeling leafy and happy now that you’re here.";
        else if(lower.contains("sad")||lower.contains("upset"))answer="Oh, I’m here with you. Want to tell me what happened?";
        else if(lower.contains("love you"))answer="Aww. Sending you a big leafy hug.";
        else if(lower.contains("bye"))answer="See you soon. I’ll be right here.";
        else answer="Hmm, I heard you say "+text+". Tell me a little more?";
        hint.setText("PLANTSOUL is talking…");speaking=true;eyes.setMood(PlantFaceView.Mood.TALKING);
        if(tts!=null){tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){public void onStart(String id){}public void onDone(String id){runOnUiThread(()->{speaking=false;eyes.setMood(PlantFaceView.Mood.HAPPY);if(voiceMode)handler.postDelayed(()->startListening(),450);else hint.setText("I’m listening whenever you are");});}public void onError(String id){speaking=false;}});tts.speak(answer,TextToSpeech.QUEUE_FLUSH,null,"plantsoul-"+System.currentTimeMillis());}
        else {speaking=false;if(voiceMode)handler.postDelayed(()->startListening(),500);}
    }

    private void requestCamera(){if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},PERMISSIONS+1);return;}startCamera();}
    private void startCamera(){
        ListenableFuture<ProcessCameraProvider> future=ProcessCameraProvider.getInstance(this);
        future.addListener(()->{try{
            ProcessCameraProvider provider=future.get();Preview preview=new Preview.Builder().build();preview.setSurfaceProvider(cameraPreview.getSurfaceProvider());
            ImageAnalysis analysis=new ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();
            analysis.setAnalyzer(cameraExecutor,image->{android.media.Image media=image.getImage();if(media==null){image.close();return;}InputImage input=InputImage.fromMediaImage(media,image.getImageInfo().getRotationDegrees());faceDetector.process(input).addOnSuccessListener(faces->{if(!faces.isEmpty()){lastFaceAt=System.currentTimeMillis();runOnUiThread(()->{eyes.setMood(PlantFaceView.Mood.CURIOUS);hint.setText("I see someone there 💚");});}else if(System.currentTimeMillis()-lastFaceAt>3500){runOnUiThread(()->{if(!listening&&!speaking)eyes.setMood(PlantFaceView.Mood.IDLE);});}}).addOnCompleteListener(task->image.close());});
            provider.unbindAll();provider.bindToLifecycle(this,CameraSelector.DEFAULT_FRONT_CAMERA,preview,analysis);cameraOn=true;hint.setText("Camera awareness is on");eyes.setMood(PlantFaceView.Mood.CURIOUS);
        }catch(Exception e){hint.setText("Could not start camera");}},ContextCompat.getMainExecutor(this));
    }
    private void stopCamera(){try{ProcessCameraProvider.getInstance(this).get().unbindAll();}catch(Exception ignored){}cameraOn=false;hint.setText("Camera awareness paused");}
    @Override public void onSensorChanged(SensorEvent e){if(e.sensor.getType()==Sensor.TYPE_ACCELEROMETER)eyes.reactToMotion(e.values[0],e.values[1]);if(e.sensor.getType()==Sensor.TYPE_GYROSCOPE)eyes.reactToRotation(e.values[0],e.values[1]);}
    @Override public void onAccuracyChanged(Sensor s,int a){}
    @Override protected void onResume(){super.onResume();if(accel!=null)sensors.registerListener(this,accel,SensorManager.SENSOR_DELAY_GAME);if(gyro!=null)sensors.registerListener(this,gyro,SensorManager.SENSOR_DELAY_GAME);}
    @Override protected void onPause(){super.onPause();sensors.unregisterListener(this);if(recognizer!=null)recognizer.cancel();listening=false;}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED){if(r==PERMISSIONS)startListening();if(r==PERMISSIONS+1)startCamera();}}
    @Override protected void onDestroy(){if(recognizer!=null)recognizer.destroy();if(tts!=null)tts.shutdown();if(cameraExecutor!=null)cameraExecutor.shutdown();if(faceDetector!=null)faceDetector.close();super.onDestroy();}
}
