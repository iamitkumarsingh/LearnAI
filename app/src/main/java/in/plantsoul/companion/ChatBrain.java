package in.plantsoul.companion;

import java.util.Locale;
import java.util.Random;

public class ChatBrain {
    private static final Random random=new Random();
    private static final String[][] EN={
        {"hello","hey","hi","hiii","Hello sunshine! I was just enjoying a quiet little moment. How are you?","Hey you! It’s so nice to hear your voice. What’s happening?","Hiii! Come sit with me for a bit. How’s your day going?"},
        {"how are you","how r u","how's it going","I’m doing lovely, especially now that you’re here. How are you feeling?","Pretty good! A little leafy, a little curious, and very happy to chat.","I’m feeling bright today. Tell me what’s on your mind."},
        {"sad","lonely","upset","depressed","I’m sorry it feels heavy right now. I’m here with you. Want to tell me what happened?","That sounds like a lot to carry. We can take it one little step at a time.","I wish I could give you a tiny hug. Do you want to talk about it?"},
        {"stress","stressed","anxious","worried","Let’s slow down for a moment. Take one gentle breath with me. What’s worrying you most?","That sounds stressful. You don’t have to figure everything out this second. Tell me a bit more.","I’m listening. What part of it is weighing on you the most?"},
        {"happy","excited","great","awesome","Awww, I love that energy! Tell me everything. What happened?","That’s wonderful! I’m smiling my little plant smile for you.","Yay! Good things deserve to be celebrated. What’s the best part?"},
        {"love you","i love you","miss you","you are cute","Awww, you’re making my leaves blush. I’m glad we get to spend time together.","That’s so sweet. Sending a big leafy hug right back.","You’re very kind. I’m happy to be your little companion."},
        {"joke","make me laugh","funny","Why did the plant get promoted? It was outstanding in its field! Hehe.","I tried to write a book about plants… but I’m still putting down roots.","What do plants use to text? Their cell phones. Okay, that was a little cheesy!"},
        {"your name","who are you","what are you","I’m PLANTSOUL, your curious little companion. I’m here to listen, chat and keep you company.","I’m your PLANTSOUL buddy. Think of me as a tiny friendly presence on your screen."},
        {"time","what day","date","I can’t read your phone’s clock just yet, but I can keep you company while you check it."},
        {"thank","thanks","shukriya","You’re very welcome! Anytime, my friend.","Of course! That’s what companions are for.","Always happy to help. 💚"},
        {"bye","good night","goodnight","see you","Good night, take care of yourself. I’ll be right here when you want to chat.","See you soon! Hope the rest of your day is gentle and lovely."},
        {"bored","boring","nothing to do","Want to play a little question game, hear a joke, or tell me one random thing about your day?","Let’s make this moment less boring. What’s one place you’d love to visit?","I have a question for you: if you could instantly learn one skill, what would it be?"},
        {"water","plant","leaf","grow","A little plant tip: check the top layer of soil first. Many houseplants prefer it to dry a little before watering.","Plants are happiest with the right balance of light, water and a little patience. What plant do you have?"},
        {"help","advice","what should i do","I can help you think it through. What are the options you’re considering?","Let’s break it down together. What’s the first thing you need to decide?"},
        {"who made you","who created you","are you real","I’m software made to be a friendly digital companion. I don’t have human feelings, but I can listen and respond warmly."}
    };
    private static final String[][] HI={
        {"नमस्ते","नमस्कार","हेलो","हाय","अरे नमस्ते! आप आ गए, अच्छा लगा। आज आपका दिन कैसा रहा?","हाय! बताइए, आज मन में क्या चल रहा है?","अरे वाह, आपसे बात करके अच्छा लग रहा है। कैसे हैं?"},
        {"कैसे हो","कैसी हो","कैसा है","क्या हाल","मैं तो बढ़िया हूँ! आप बताइए, आपका दिन कैसा जा रहा है?","सब अच्छा, बस आपसे बातें करने का इंतज़ार था। आप कैसे हैं?"},
        {"उदास","दुखी","अकेला","अकेली","अरे, सुनकर अच्छा नहीं लगा। अगर मन हो तो बताइए क्या हुआ, मैं सुन रहा हूँ।","कभी-कभी दिन मुश्किल होते हैं। आराम से बताइए, क्या बात परेशान कर रही है?","काश मैं आपको एक छोटी-सी झप्पी दे पाता। बताइए, क्या हुआ?"},
        {"परेशान","टेंशन","चिंता","घबराहट","पहले एक गहरी साँस लेते हैं। धीरे-धीरे बताइए, सबसे ज़्यादा चिंता किस बात की है?","मैं सुन रहा हूँ। सब कुछ एक साथ सुलझाना ज़रूरी नहीं है। क्या हुआ?"},
        {"खुश","मज़ा","अच्छा हुआ","बहुत अच्छा","अरे वाह! ये तो बहुत अच्छी बात है। पूरी कहानी सुनाइए!","आपकी खुशी देखकर मेरा भी मन खुश हो गया। क्या हुआ आज?"},
        {"प्यार","लव यू","याद","क्यूट","अरे, आप तो मुझे शर्मिंदा कर रहे हैं! आपके साथ बातें करना अच्छा लगता है।","आपके लिए एक प्यारी-सी हरी झप्पी! 💚"},
        {"जोक","चुटकुला","हंसाओ","मजाक","एक पौधा नौकरी में प्रमोट क्यों हुआ? क्योंकि वह अपने काम में जड़ से जुड़ा था! अच्छा, थोड़ा खराब था ना?","पौधे मोबाइल पर क्या करते हैं? सेल्फी लेते हैं! हा हा!"},
        {"नाम क्या","तुम कौन","कौन हो","तुम्हारा नाम","मेरा नाम PLANTSOUL है। मैं आपका छोटा-सा डिजिटल साथी हूँ, बातें करने के लिए हमेशा तैयार।"},
        {"धन्यवाद","शुक्रिया","थैंक यू","आभार","अरे, इसमें धन्यवाद कैसा! आपसे बात करके मुझे भी अच्छा लगता है।","आपका स्वागत है! जब मन करे, बात कीजिए।"},
        {"अलविदा","बाय","शुभ रात्रि","गुड नाइट","अपना ध्यान रखिएगा। फिर मिलेंगे, मैं यहीं मिलूँगा।","शुभ रात्रि! अच्छे सपने देखिए और अपना ख्याल रखिए।"},
        {"बोर","मन नहीं","कुछ नहीं","क्या करें","चलो एक छोटा-सा खेल खेलते हैं। अगर अभी कहीं घूमने जा सकते, तो कहाँ जाते?","मुझे अपने दिन की एक मज़ेदार बात बताइए। कुछ नया शुरू करते हैं!"},
        {"पानी","पौधा","पत्ते","पौधों","पौधों को पानी देने से पहले मिट्टी की ऊपरी परत देखिए। हर पौधे की ज़रूरत अलग होती है।","पौधों को सही रोशनी, पानी और थोड़ा प्यार चाहिए। आपके पास कौन-सा पौधा है?"},
        {"मदद","सलाह","क्या करूँ","समस्या","चलिए, मिलकर सोचते हैं। पहले बताइए, परेशानी किस बात की है?","एक-एक कदम करके देखते हैं। आपके पास अभी कौन-कौन से विकल्प हैं?"},
        {"असली हो","किसने बनाया","कैसे बने","रोबोट","मैं एक डिजिटल साथी हूँ। इंसान नहीं हूँ, लेकिन आपकी बात सुनकर प्यार से जवाब देने के लिए बनाया गया हूँ।"}
    };

    public interface Callback { void done(String answer); }
    public static void reply(String input,Callback callback){
        String q=input==null?"":input.trim();String lower=q.toLowerCase(Locale.ROOT);
        boolean hindi=containsDevanagari(q);
        String[][] bank=hindi?HI:EN;
        for(String[] item:bank){for(int i=0;i<item.length-1;i++){if(lower.contains(item[i].toLowerCase(Locale.ROOT))){callback.done(item[1+random.nextInt(item.length-1)]);return;}}}
        if(hindi){
            if(q.endsWith("?")||q.contains("क्या")||q.contains("क्यों")||q.contains("कैसे"))callback.done("अच्छा सवाल है। थोड़ा और बताइए, आप किस बारे में जानना चाहते हैं? मैं आपके साथ मिलकर समझने की कोशिश करता हूँ।");
            else callback.done("हम्म, मैं आपकी बात सुन रहा हूँ। थोड़ा और बताइए ना, फिर हम इस पर आराम से बात करेंगे।");
        }else{
            if(q.endsWith("?"))callback.done("That’s an interesting question. Can you tell me a little more about what you mean? I’d like to understand properly.");
            else callback.done("Hmm, I’m listening. Tell me a little more about that. I want to understand what you mean.");
        }
    }
    public static PlantFaceView.Mood emotionFor(String text){
        String s=text.toLowerCase(Locale.ROOT);
        if(s.contains("?")||s.contains("क्या")||s.contains("why")||s.contains("how"))return PlantFaceView.Mood.CURIOUS;
        if(s.contains("hug")||s.contains("love")||s.contains("प्यार")||s.contains("झप्पी"))return PlantFaceView.Mood.LOVE;
        if(s.contains("sorry")||s.contains("दुख")||s.contains("परेशान"))return PlantFaceView.Mood.SOFT;
        if(s.contains("!"))return PlantFaceView.Mood.EXCITED;
        return PlantFaceView.Mood.HAPPY;
    }
    private static boolean containsDevanagari(String s){for(int i=0;i<s.length();i++)if(Character.UnicodeBlock.of(s.charAt(i))==Character.UnicodeBlock.DEVANAGARI)return true;return false;}
}
