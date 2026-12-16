package in.plantsoul.companion;

import android.Manifest;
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
    private TextView status, micBadge, cameraBadge;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private SensorManager sensors;
    private PreviewView cameraPreview;
    private ExecutorService cameraExecutor;
    private FaceDetector faceDetector;
    private ConversationController conversation;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private boolean ready=false, listening=false, speaking=false, cameraStarted=false, permissionRequestPending=false;
    private long lastFaceAt=0, lastSpeechAt=0;
    private int permissionCode=73;
    private final Runnable restartListening=()->{if(ready&&!speaking&&!isFinishing()&&hasAudioPermission()) startListening();};

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setFlags(1024,1024);
        getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        sensors=(SensorManager)getSystemService(SENSOR_SERVICE);
        cameraExecutor=Executors.newSingleThreadExecutor();
        FaceDetectorOptions opts=new FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST).setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL).enableTracking().build();
        faceDetector=FaceDetection.getClient(opts);
        buildUi();
        conversation=new ConversationController(new RuleBasedFallbackProvider());
        tts=new TextToSpeech(this,result->{if(result==TextToSpeech.SUCCESS){tts.setSpeechRate(.96f);tts.setPitch(1.08f);ready=true;beginCompanion();}});
        if(SpeechRecognizer.isRecognitionAvailable(this))recognizer=SpeechRecognizer.createSpeechRecognizer(this);
    }

    private void buildUi(){
        FrameLayout root=new FrameLayout(this);root.setBackgroundColor(Color.rgb(5,14,13));
        cameraPreview=new PreviewView(this);cameraPreview.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);cameraPreview.setAlpha(0.01f);
        root.addView(cameraPreview,new FrameLayout.LayoutParams(2,2,Gravity.TOP|Gravity.LEFT));
        eyes=new PlantFaceView(this);root.addView(eyes,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout left=badgeColumn();micBadge=badge("●  MIC");cameraBadge=badge("●  CAM");left.addView(micBadge);left.addView(cameraBadge);
        FrameLayout.LayoutParams side=new FrameLayout.LayoutParams(90,-2,Gravity.LEFT|Gravity.CENTER_VERTICAL);side.leftMargin=8;root.addView(left,side);
        status=new TextView(this);status.setText("PLANTSOUL  •  getting ready");status.setTextColor(0xffc5f6d8);status.setTextSize(12);status.setGravity(Gravity.CENTER);status.setShadowLayer(8,0,2,Color.BLACK);
        FrameLayout.LayoutParams bottom=new FrameLayout.LayoutParams(-1,48,Gravity.BOTTOM);bottom.bottomMargin=10;root.addView(status,bottom);
        setContentView(root);
    }
    private LinearLayout badgeColumn(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER);return l;}
    private TextView badge(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(0xffd9ffe7);t.setTextSize(10);t.setGravity(Gravity.CENTER);t.setPadding(8,10,8,10);t.setBackgroundColor(0xaa173d30);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,42);p.bottomMargin=9;t.setLayoutParams(p);return t;}

    private void beginCompanion(){
        if(!hasBothPermissions()){
            if(!permissionRequestPending){permissionRequestPending=true;ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.RECORD_AUDIO,Manifest.permission.CAMERA},permissionCode);}
            status.setText("Allow microphone and camera to start PLANTSOUL");return;
        }
        permissionRequestPending=false;
        startCamera();
        if(recognizer==null){status.setText("Speech recognition service is unavailable");return;}
        status.setText("I’m here. Talk to me naturally 💚");
        micBadge.setText("●  LISTENING");cameraBadge.setText("●  CAMERA ON");
        handler.postDelayed(restartListening,500);
    }
    private boolean hasAudioPermission(){return ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED;}
    private boolean hasBothPermissions(){return hasAudioPermission()&&ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED;}

    private void startListening(){
        if(!ready||recognizer==null||speaking||listening||!hasAudioPermission())return;
        try{
            recognizer.setRecognitionListener(new RecognitionListener(){
                public void onReadyForSpeech(Bundle p){listening=true;eyes.setMood(PlantFaceView.Mood.LISTENING);micBadge.setText("●  HEARING YOU");status.setText("I’m listening…");}
                public void onBeginningOfSpeech(){eyes.setMood(PlantFaceView.Mood.LISTENING);}
                public void onRmsChanged(float r){eyes.setVoiceLevel(r);}
                public void onBufferReceived(byte[] b){}
                public void onEndOfSpeech(){listening=false;eyes.setMood(PlantFaceView.Mood.THINKING);status.setText("Hmm…");}
                public void onError(int e){listening=false;if(ready&&!speaking&&hasAudioPermission())handler.postDelayed(restartListening,500);}
                public void onResults(Bundle b){listening=false;ArrayList<String>a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty()){lastSpeechAt=System.currentTimeMillis();handleUtterance(a.get(0));}else handler.postDelayed(restartListening,350);}
                public void onPartialResults(Bundle b){ArrayList<String>a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())eyes.setMood(PlantFaceView.Mood.CURIOUS);}
                public void onEvent(int t,Bundle b){}
            });
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
            i.putExtra("android.speech.extra.ENABLE_LANGUAGE_DETECTION",true);
            i.putExtra("android.speech.extra.LANGUAGE_DETECTION_ALLOWED_LANGUAGES",new String[]{"hi-IN","en-IN","en-GB","en-US"});
            i.putExtra("android.speech.extra.LANGUAGE_SWITCHING",1);
            recognizer.startListening(i);
        }catch(Exception e){listening=false;handler.postDelayed(restartListening,1200);}
    }

    private void handleUtterance(String text){
        eyes.setMood(PlantFaceView.Mood.THINKING);
        conversation.send(text,new ChatProvider.Listener(){
            @Override public void onResponse(String answer){runOnUiThread(()->speakAnswer(answer));}
            @Override public void onError(Throwable error){runOnUiThread(()->speakAnswer("I’m sorry, I had trouble understanding that. Could you try again?"));}
        });
    }
    private void speakAnswer(String answer){
        if(answer==null||answer.trim().isEmpty())answer="I’m right here. Tell me a little more.";
        speaking=true;listening=false;eyes.setMood(ChatBrain.emotionFor(answer));status.setText("PLANTSOUL is talking…");micBadge.setText("●  SPEAKING");
        Locale lang=containsHindi(answer)?new Locale("hi","IN"):new Locale("en","IN");
        int availability=tts.setLanguage(lang);
        if(availability==TextToSpeech.LANG_MISSING_DATA||availability==TextToSpeech.LANG_NOT_SUPPORTED)tts.setLanguage(Locale.getDefault());
        tts.setSpeechRate(.96f);tts.setPitch(1.08f);
        tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){
            public void onStart(String id){runOnUiThread(()->eyes.setMood(PlantFaceView.Mood.TALKING));}
            public void onDone(String id){runOnUiThread(()->{speaking=false;eyes.setMood(PlantFaceView.Mood.HAPPY);status.setText("I’m listening…");micBadge.setText("●  LISTENING");handler.postDelayed(restartListening,250);});}
            public void onError(String id){runOnUiThread(()->{speaking=false;handler.postDelayed(restartListening,500);});}
        });
        tts.speak(answer,TextToSpeech.QUEUE_FLUSH,null,"ps-"+System.currentTimeMillis());
    }
    private boolean containsHindi(String s){for(int i=0;i<s.length();i++)if(Character.UnicodeBlock.of(s.charAt(i))==Character.UnicodeBlock.DEVANAGARI)return true;return false;}

    private void startCamera(){
        if(cameraStarted||ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)return;
        ListenableFuture<ProcessCameraProvider> future=ProcessCameraProvider.getInstance(this);
        future.addListener(()->{try{
            ProcessCameraProvider provider=future.get();
            Preview preview=new Preview.Builder().build();preview.setSurfaceProvider(cameraPreview.getSurfaceProvider());
            ImageAnalysis analysis=new ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();
            analysis.setAnalyzer(cameraExecutor,image->{android.media.Image media=image.getImage();if(media==null){image.close();return;}InputImage input=InputImage.fromMediaImage(media,image.getImageInfo().getRotationDegrees());faceDetector.process(input).addOnSuccessListener(faces->{if(!faces.isEmpty()){lastFaceAt=System.currentTimeMillis();Face f=faces.get(0);float smile=f.getSmilingProbability()==null?0:f.getSmilingProbability();runOnUiThread(()->{if(!speaking&&!listening){eyes.setMood(smile>.65?PlantFaceView.Mood.HAPPY:PlantFaceView.Mood.CURIOUS);status.setText("Oh hi! I can see you 💚");}});}else if(System.currentTimeMillis()-lastFaceAt>4500){runOnUiThread(()->{if(!speaking&&!listening)eyes.setMood(PlantFaceView.Mood.IDLE);});}}).addOnCompleteListener(task->image.close());});
            provider.unbindAll();provider.bindToLifecycle(this,CameraSelector.DEFAULT_FRONT_CAMERA,preview,analysis);cameraStarted=true;cameraBadge.setText("●  CAMERA ON");
        }catch(Exception e){runOnUiThread(()->cameraBadge.setText("CAMERA UNAVAILABLE"));}},ContextCompat.getMainExecutor(this));
    }

    @Override public void onSensorChanged(SensorEvent e){
        if(e.sensor.getType()==Sensor.TYPE_ACCELEROMETER)eyes.reactToMotion(e.values[0],e.values[1]);
        else if(e.sensor.getType()==Sensor.TYPE_GYROSCOPE)eyes.reactToRotation(e.values[0],e.values[1]);
        else if(e.sensor.getType()==Sensor.TYPE_LIGHT)eyes.setAmbientLight(e.values[0]);
        else if(e.sensor.getType()==Sensor.TYPE_PROXIMITY)eyes.setNearby(e.values[0]<e.sensor.getMaximumRange());
    }
    @Override public void onAccuracyChanged(Sensor s,int a){}
    private void registerAvailableSensors(){
        for(int type:new int[]{Sensor.TYPE_ACCELEROMETER,Sensor.TYPE_GYROSCOPE,Sensor.TYPE_LIGHT,Sensor.TYPE_PROXIMITY,Sensor.TYPE_ROTATION_VECTOR,Sensor.TYPE_GAME_ROTATION_VECTOR,Sensor.TYPE_LINEAR_ACCELERATION,Sensor.TYPE_GRAVITY,Sensor.TYPE_STEP_DETECTOR}){
            Sensor s=sensors.getDefaultSensor(type);if(s!=null)sensors.registerListener(this,s,SensorManager.SENSOR_DELAY_GAME);
        }
    }
    @Override protected void onResume(){super.onResume();if(sensors!=null)registerAvailableSensors();if(ready)beginCompanion();}
    @Override protected void onPause(){super.onPause();if(sensors!=null)sensors.unregisterListener(this);handler.removeCallbacks(restartListening);if(recognizer!=null){recognizer.cancel();listening=false;}try{ProcessCameraProvider.getInstance(this).get().unbindAll();}catch(Exception ignored){}cameraStarted=false;}
    @Override public void onRequestPermissionsResult(int r,String[]p,int[]g){super.onRequestPermissionsResult(r,p,g);permissionRequestPending=false;if(hasBothPermissions())beginCompanion();else{status.setText("Camera and microphone permission are needed for automatic companion mode");}}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(recognizer!=null)recognizer.destroy();if(tts!=null)tts.shutdown();if(cameraExecutor!=null)cameraExecutor.shutdown();if(faceDetector!=null)faceDetector.close();super.onDestroy();}
}
