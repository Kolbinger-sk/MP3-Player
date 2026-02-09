package studiplayer.audio;

import java.io.File;

public class AudioFileFactory {

    public static AudioFile createAudioFile(String pathname) throws NotPlayableException {
        File file = new File(pathname);

        if (!file.exists()) {
            throw new NotPlayableException(pathname, "Datei existiert nicht");
        }

        try {
            if (pathname.toLowerCase().endsWith(".ogg") || pathname.toLowerCase().endsWith(".mp3")) {
                return new TaggedFile(pathname);
            } else if (pathname.toLowerCase().endsWith(".wav")) {
                return new WavFile(pathname);
            } else {
                throw new NotPlayableException(pathname, "Nicht unterstütztes Dateiformat");
            }
        } catch (Exception e) {
           
            throw new NotPlayableException(pathname, e.getMessage());
        }
    }
}
