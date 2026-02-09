package studiplayer.audio;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class PlayList implements Iterable<AudioFile> {

	private final List<AudioFile> audioFiles = new LinkedList<>();

	private String search = "";
	private SortCriterion sortCriterion = SortCriterion.DEFAULT;

	private ControllablePlayListIterator playbackIterator;

	private AudioFile currentFile;

	public PlayList() {
		resetPlayback();
	}

	public PlayList(String pathname) {
		try {
			loadFromM3U(pathname);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		resetPlayback();
	}

	public List<AudioFile> getList() {
		return audioFiles;
	}

	public void add(AudioFile file) {
		audioFiles.add(file);
		resetPlayback();
	}

	public void remove(AudioFile file) {
		audioFiles.remove(file);
		resetPlayback();
	}

	public int size() {
		return audioFiles.size();
	}

	public AudioFile currentAudioFile() {
		return currentFile;
	}

	public void nextSong() {
		if (playbackIterator == null) {
			resetPlayback();
		} else if (playbackIterator.hasNext()) {
			currentFile = playbackIterator.next();
		} else {
			resetPlayback();
		}
	}

	public void jumpToAudioFile(AudioFile audioFile) {
		resetPlayback();
	    currentFile = playbackIterator.jumpToAudioFile(audioFile);

	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search != null ? search : "";
		resetPlayback();
	}

	public SortCriterion getSortCriterion() {
		return sortCriterion;
	}

	public void setSortCriterion(SortCriterion sortCriterion) {
		this.sortCriterion = sortCriterion != null ? sortCriterion : SortCriterion.DEFAULT;
		resetPlayback();
	}

	public void saveAsM3U(String pathname) {
		try (FileWriter fw = new FileWriter(pathname)) {
			String nl = System.lineSeparator();
			for (AudioFile af : audioFiles) {
				fw.write(af.getPathname() + nl);
			}
		} catch (Exception e) {
			throw new RuntimeException("Fehler beim Schreiben von \"" + pathname + "\"", e);
		}
	}

	public void loadFromM3U(String pathname) throws NotPlayableException, FileNotFoundException {
		audioFiles.clear();
		try (Scanner sc = new Scanner(new File(pathname))) {
			while (sc.hasNextLine()) {
				String line = sc.nextLine().strip();
				if (!line.isEmpty()) {
					try {
						audioFiles.add(AudioFileFactory.createAudioFile(line));
					} catch (Exception ex) {
						//ex.printStackTrace();
					}
				}
			}
		} catch (FileNotFoundException e) {
			throw e;
		} catch (Exception e) {
			throw new NotPlayableException("Kann Playlist nicht laden", pathname);
		}
		resetPlayback();
	}

	public ControllablePlayListIterator iterator() {
		return new ControllablePlayListIterator(audioFiles, search, sortCriterion);
	}

	private void resetPlayback() {
		playbackIterator = new ControllablePlayListIterator(audioFiles, search, sortCriterion);
		currentFile = playbackIterator.hasNext() ? playbackIterator.next() : null;
	}
	
	public String toString() {
		return audioFiles.toString();
	}
}
