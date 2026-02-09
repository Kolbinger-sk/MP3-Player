package studiplayer.audio;
import java.util.Comparator;

public class TitleComparator implements Comparator<AudioFile> {			

   
    public int compare(AudioFile af1, AudioFile af2) {
        if (af1 == null || af2 == null) {
            throw new NullPointerException("One or both AudioFile objects are null");
        }

        String title1 = af1.getTitle();
        String title2 = af2.getTitle();

        if (title1.isEmpty() && title2.isEmpty()) {
            return 0;
        } else if (title1.isEmpty()) {
            return 1;
        } else if (title2.isEmpty()) {
            return -1;
        } else {
            return title1.compareTo(title2);
        }
    }
}