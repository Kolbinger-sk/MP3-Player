package studiplayer.audio;
import studiplayer.basic.BasicPlayer;

public abstract class SampledFile extends AudioFile {
	protected long duration;

	public SampledFile() {

	}

	public SampledFile(String path) throws NotPlayableException {
		super(path);
	}

	public void play() throws NotPlayableException {
		try {
			BasicPlayer.play(this.getPathname());
		} catch (RuntimeException e) {
			throw new NotPlayableException(getPathname(), "Error while playing audio", e);
		}
	}

	public void togglePause() {
		BasicPlayer.togglePause();
	}

	public void stop() {
		BasicPlayer.stop();
	}

	public String formatDuration() {
		return timeFormatter(duration);
	}

	public String formatPosition() {
		return timeFormatter(studiplayer.basic.BasicPlayer.getPosition());
	}

	public static String timeFormatter(long timeInMicroSeconds) {
		long TimeInSec = timeInMicroSeconds / 1000000;
		long TimeInMin = TimeInSec / 60;
		String pause = "";

		if (timeInMicroSeconds < 0) {
			throw new RuntimeException("Negativ time value provided");
		} else if (TimeInSec > 5999) {
			throw new RuntimeException("Time value exceeds allowed format");
		} else {
			TimeInSec = TimeInSec - (TimeInMin * 60);

			if (TimeInMin < 10) {
				pause = "0" + TimeInMin;
			} else {
				pause = "" + TimeInMin;
			}
			pause = pause + ":";
			if (TimeInSec < 10) {
				pause = pause + "0" + TimeInSec;
			} else {
				pause = pause + "" + TimeInSec;
			}

			return pause;
		}
	}

	public long getDuration() {
		return duration;
	}
}
