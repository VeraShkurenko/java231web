package step.learning.java231web.services.timestamp;

public class TimestampService implements ITimestampService {

    @Override
    public long getTimestamp() {
        return System.currentTimeMillis() / 1000;
    }

    @Override
    public long getTimestampMs() {
        return System.currentTimeMillis();
    }
}