package studiplayer.audio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class ControllablePlayListIterator implements Iterator<AudioFile> {
	private List<AudioFile> filteredList;
	private int index = -1;
	public ControllablePlayListIterator(List<AudioFile> audioFiles) {
		this(audioFiles, null, null);
	}

	public ControllablePlayListIterator(List<AudioFile> audioFiles, String search, SortCriterion sortCriterion) {

		this.filteredList = new ArrayList<>();

		for (AudioFile file : audioFiles) {
			if (search == null || search.trim().isEmpty()) {
				filteredList.add(file);
			} else {
				String lowerSearch = search.toLowerCase();
				boolean match = (file.getTitle() != null && file.getTitle().toLowerCase().contains(lowerSearch))
						|| (file.getAuthor() != null && file.getAuthor().toLowerCase().contains(lowerSearch))
						|| (file instanceof TaggedFile && ((TaggedFile) file).getAlbum() != null
								&& ((TaggedFile) file).getAlbum().toLowerCase().contains(lowerSearch));

				if (match) {
					filteredList.add(file);
				}
			}

		}

		if (sortCriterion != null && sortCriterion != SortCriterion.DEFAULT) {
			switch (sortCriterion) {
			case AUTHOR:
				Collections.sort(filteredList, new AuthorComparator());
				break;
			case TITLE:
				Collections.sort(filteredList, new TitleComparator());
				break;
			case ALBUM:
				Collections.sort(filteredList, new AlbumComparator());
				break;
			case DURATION:
				Collections.sort(filteredList, new DurationComparator());
				break;
			default:
				break;
			}
		}
	}

	public AudioFile jumpToAudioFile(AudioFile file) {
	    int filteredIndex = filteredList.indexOf(file);
	    if (filteredIndex != -1) {
	        this.index = filteredIndex;
	        return filteredList.get(index); 
	    }
	    return null;
	}


	public boolean hasNext() {
		return index < filteredList.size()-1;
	}

	public AudioFile next() {

		if (!hasNext()) {
			throw new java.util.NoSuchElementException("No more elements in playlist.");
		}
		index++;
		AudioFile res = filteredList.get(index);
		return res;
	}

	

}
