package Support;

import java.io.File;

public class MusicPlayer {
    private static javafx.scene.media.AudioClip audioClip;
    private static double vol;

    public static void initial(){
        try {
            File file = new File("data/welcome.wav");
            javafx.scene.media.AudioClip audioClip0 = new javafx.scene.media.AudioClip(file.toURI().toString());
            audioClip0.play();
            vol = FileOpen.get_vol();
            file = new File("data/msg.wav");
            audioClip = new javafx.scene.media.AudioClip(file.toURI().toString());
        }catch (Exception ignored){}
    }

    public static void msg(){
        try {
            if(audioClip.isPlaying())
                return;
            audioClip.play(vol);
        }catch (Exception ignored){}
    }
}
