package studiplayer.audio;

import java.util.Comparator;

public class AlbumComparator implements Comparator<AudioFile> {
	public int compare(AudioFile af1, AudioFile af2) {
		if (af1 == null || af2 == null) {
			throw new NullPointerException("One or both AudioFile objects are null");
		}

		if (!(af1 instanceof TaggedFile) || !(af2 instanceof TaggedFile)) {

			if (!(af1 instanceof TaggedFile) && !(af2 instanceof TaggedFile)) {
				return 0;
			} else if (!(af1 instanceof TaggedFile)) {
				return -1;
			} else {
				return 1;
			}
		}

		TaggedFile tf1 = (TaggedFile) af1;
		TaggedFile tf2 = (TaggedFile) af2;

		String album1 = tf1.getAlbum();
		String album2 = tf2.getAlbum();

		if (album1 == null && album2 == null) {
			return 0;
		} else if (album1 == null) {
			return -1;
		} else if (album2 == null) {
			return 1;
		} else {
			return album1.compareTo(album2);
		}
	}
}