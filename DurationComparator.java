package studiplayer.audio;

import java.util.Comparator;

public class DurationComparator implements Comparator<AudioFile> {

    
    public int compare(AudioFile af1, AudioFile af2) {
        if (af1 == null || af2 == null) {
            throw new NullPointerException("One or both AudioFile objects are null");
        }

        boolean isSampled1 = af1 instanceof SampledFile;
        boolean isSampled2 = af2 instanceof SampledFile;

        if (isSampled1 && isSampled2) {
            // Both are SampledFiles, compare duration
            long duration1 = ((SampledFile) af1).getDuration();
            long duration2 = ((SampledFile) af2).getDuration();
            return Long.compare(duration1, duration2);
        } else if (!isSampled1 && !isSampled2) {
            // Neither is SampledFile – order arbitrarily (e.g., by class name or toString)
            return af1.toString().compareToIgnoreCase(af2.toString());
        } else if (!isSampled1) {
            // Non-SampledFile comes before SampledFile
            return -1;
        } else {
            return 1;
        }
    }
}
