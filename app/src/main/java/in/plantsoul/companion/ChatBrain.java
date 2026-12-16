package in.plantsoul.companion;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class ChatBrain {
    public interface Callback { void done(String answer); }
    private final SharedPreferences prefs;
    public ChatBrain(Context c){ prefs=c.getSharedPreferences("plantsoul",0); }
    public void saveConfig(String endpoint,String key,String model){
        prefs.edit().putString("endpoint",endpoint.trim()).putString("key",key.trim()).putString("model",model.trim()).apply();
    }
    public void reply(String input, Callback cb) {
        String endpoint=prefs.getString("endpoint","");
        if(endpoint.isEmpty()){ cb.done(localReply(input)); return; }
        new Thread(() -> {
            String answer=null;
            try {
                URL u=new URL(endpoint); HttpURLConnection c=(HttpURLConnection)u.openConnection();
                c.setRequestMethod("POST"); c.setConnectTimeout(12000); c.setReadTimeout(20000);
                c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
                String key=prefs.getString("key",""); if(!key.isEmpty())c.setRequestProperty("Authorization","Bearer "+key);
                JSONObject body=new JSONObject(); body.put("model",prefs.getString("model",""));
                JSONArray msgs=new JSONArray(); msgs.put(new JSONObject().put("role","system").put("content","You are PLANTSOUL, a cute, warm, playful little plant-pot companion. Reply naturally and briefly, like a friendly plant friend. Never claim to sense something unless the app told you."));
                msgs.put(new JSONObject().put("role","user").put("content",input)); body.put("messages",msgs);
                try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes(StandardCharsets.UTF_8));}
                if(c.getResponseCode()<300){ String s=read(c.getInputStream()); JSONObject j=new JSONObject(s); answer=j.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content"); }
                c.disconnect();
            } catch(Exception ignored){}
            final String result=answer==null?localReply(input):answer;
            cb.done(result);
        }).start();
    }
    private String localReply(String s){
        String q=s.toLowerCase();
        if(q.contains("hello")||q.contains("hi")||q.contains("hey"))return "Hiii! 🌱 I’m right here. Tell me what’s growing in your world.";
        if(q.contains("sad")||q.contains("upset")||q.contains("lonely"))return "Oh, little human. Sending you a leafy hug. Want to tell me what happened?";
        if(q.contains("name"))return "I’m PLANTSOUL! Your tiny leafy desk buddy. 🌿";
        if(q.contains("tilt")||q.contains("move"))return "Wheee! I felt a little wobble. Please don’t shake the plant too much! 💚";
        if(q.contains("joke"))return "Why did the plant get promoted? It was outstanding in its field. 🌱";
        if(q.contains("water"))return "A little reminder: check the soil first. Most plants prefer a drink when the top layer feels dry.";
        if(q.contains("thank"))return "Anytime! That’s what little plant friends are for. 💚";
        return "I’m listening. Tell me a little more? I’m still growing my thoughts, one leaf at a time. 🌿";
    }
    private String read(InputStream in)throws Exception{ ByteArrayOutputStream b=new ByteArrayOutputStream(); byte[] a=new byte[2048]; int n; while((n=in.read(a))>0)b.write(a,0,n); return b.toString("UTF-8"); }
}
