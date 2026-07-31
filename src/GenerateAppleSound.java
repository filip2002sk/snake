import javax.sound.sampled.*;
import java.io.*;

public class GenerateAppleSound {
    public static void main(String[] args) throws Exception {

        float sampleRate = 44100;
        double duration = 0.15; // 150 ms
        double frequency = 900; // Hz

        byte[] data = new byte[(int)(sampleRate * duration)];

        for (int i = 0; i < data.length; i++) {
            double angle = 2.0 * Math.PI * frequency * i / sampleRate;
            data[i] = (byte)(Math.sin(angle) * 127);
        }

        AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);

        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        AudioInputStream ais = new AudioInputStream(bais, format, data.length);

        File file = new File("apple.wav");
        AudioSystem.write(ais, AudioFileFormat.Type.WAVE, file);

        System.out.println("apple.wav created!");
    }
}
