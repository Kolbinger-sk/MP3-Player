package studiplayer.audio;

import java.io.File;

public abstract class AudioFile {
	protected String pathname;
	protected String filename;
	protected String author;
	protected String title;

	public AudioFile() {

	}

	public AudioFile(String path) throws NotPlayableException {
		parsePathname(path);
		parseFilename(this.filename);
	}

	private boolean isWindows() {
		return System.getProperty("os.name").toLowerCase().contains("win");
	}

	public void parsePathname(String path) throws NotPlayableException {
		if (path == null || path.isBlank()) {
			this.pathname = "";
			this.filename = "";

			return;
		}

		String cutter = "/";

		if (this.isWindows()) {
			cutter = "\\";
		}

		if (!isWindows() && path.contains(":")) {
			// path = "d:\test\\\\box////abc.mp4"
			// after path = "/d\test\\\\box////abc.mp4"
			path = "/" + path.charAt(0) + path.substring(2);
		}

		StringBuilder tempPath = new StringBuilder();
		// path = "\test\\\\box////abc.mp4"
		// tempPath = "/test/box/abc.mp4"
		boolean isLastCutter = false;
		for (int i = 0; i < path.length(); i++) {
			char c = path.charAt(i);
			if (c == '\\' || c == '/') {
				if (!isLastCutter) {
					tempPath.append(cutter);
				}
				isLastCutter = true;
			} else {
				tempPath.append(c);
				isLastCutter = false;
			}
		}

		String normalizedPath = tempPath.toString().strip();
		this.pathname = normalizedPath;
		if (!new File(this.pathname).canRead()) {
			throw new NotPlayableException(this.pathname, "leer, kann nicht gelesen werden");
		}
		int lastSepIndex = normalizedPath.lastIndexOf(cutter);
		if (lastSepIndex == -1) {
			this.filename = normalizedPath;
		} else {
			this.filename = normalizedPath.substring(lastSepIndex + 1).strip();
		}

	}

	public void parseFilename(String fullFileName) {
		int filetypeIndex = fullFileName.lastIndexOf('.');

		String name = filetypeIndex != -1 ? fullFileName.substring(0, filetypeIndex) : fullFileName;

		int authorNameIndex = name.indexOf(" - ");
		if (authorNameIndex != -1) {
			this.setTitle(name.substring(authorNameIndex + 3).strip());
			this.setAuthor(name.substring(0, authorNameIndex).strip());
		} else {
			this.setTitle(name.strip());
			this.setAuthor("");
		}

		this.filename = fullFileName;
	}

	public String getPathname() {
		return pathname != null ? pathname : "";
	}

	public String getFilename() {
		return filename != null ? filename : "";
	}

	public String getAuthor() {
		return author != null ? author : "";
	}

	public String getTitle() {
		return title != null ? title : "";
	}

	public String toString() {
		if (!getAuthor().isEmpty() && !getTitle().isEmpty()) {
			return getAuthor() + " - " + getTitle();
		} else if (!getTitle().isEmpty()) {
			return getTitle();
		} else if (!getFilename().isEmpty() && getFilename().strip().equals("-")) {
			return "-";
		} else {
			return getFilename();
		}
	}

	public abstract void play() throws NotPlayableException;

	public abstract void togglePause();

	public abstract void stop();

	public abstract String formatDuration();

	public abstract String formatPosition();

	public void setAuthor(String author) {
		this.author = author;
	}

	public void setTitle(String title) {
		this.title = title;
	}

}
