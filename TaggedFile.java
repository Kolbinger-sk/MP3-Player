package studiplayer.audio;

import java.util.Map;
import studiplayer.basic.TagReader;

public class TaggedFile extends SampledFile {
	protected String album = "";

	public TaggedFile() {

	}

	public TaggedFile(String path) throws NotPlayableException {
		super(path);
		readAndStoreTags();
	}

	public String getAlbum() {
		return album;
	}

	public void readAndStoreTags() throws NotPlayableException {
        parsePathname(getPathname());
        try {
        Map<String, Object> tagMap = TagReader.readTags(getPathname());

        if(tagMap.containsKey("author") && !tagMap.get("author").toString().trim().isEmpty()) {
        	this.author = tagMap.get("author").toString().trim();
        }
        if(tagMap.containsKey("title") && !tagMap.get("title").toString().trim().isEmpty()) {
        	this.title = tagMap.get("title").toString().trim();
        }
        this.album = tagMap.containsKey("album") ? tagMap.get("album").toString().trim() : "";
        this.duration = tagMap.containsKey("duration") ? (long) tagMap.get("duration") : 0;
        }catch(Exception e) {
        	throw new NotPlayableException(this.getPathname(), "Kann nicht gelesen werden");
        }
    }
	

	public String toString() {
		if (this.author.isEmpty() && this.album.isEmpty()) {
			return getTitle() + " - " + formatDuration();
		} else if (this.album.isEmpty()) {
			return author + " - " + getTitle() + " - " + formatDuration();
		} else if (this.author.isEmpty()){
			return title + " - " + album + " - " + formatDuration();
		} else {
			return author + " - " + getTitle() + " - " + album + " - " + formatDuration();
		}
	}
}
