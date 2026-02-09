package studiplayer.audio;


import studiplayer.basic.WavParamReader;

 public class WavFile extends SampledFile {
	public WavFile() {

	}

	public WavFile(String path) throws NotPlayableException {
		super(path);
		readAndSetDurationFromFile();
	}

	public static long computeDuration(long numberOfFrames, float frameRate) {
		float timeinsec = ((numberOfFrames / frameRate) * 1000000);
		return (long) timeinsec;
	}

	public void readAndSetDurationFromFile() throws NotPlayableException{
		try {
		WavParamReader.readParams(this.getPathname());
		duration = computeDuration(WavParamReader.getNumberOfFrames(), WavParamReader.getFrameRate());
		}catch(Exception e) {
			throw new NotPlayableException(this.getPathname(), "leer, Öric kann nicht gelesen werden");
		}

		
	}

	public String toString() {
		return author + " - " + title + " - " + formatDuration();
	}
}