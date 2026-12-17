import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowRateLimiter {

    private final int maxRequests;
    private final long windowSizeMillis;

    private final Map<String, Deque<Long>> userRequests =
            new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxRequests,
                                    long windowSizeMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeMillis;
    }

    public boolean allowRequest(String userId) {

        long now = System.currentTimeMillis();

        userRequests.putIfAbsent(userId, new ArrayDeque<>());

        Deque<Long> timestamps = userRequests.get(userId);

        synchronized (timestamps) {

            while (!timestamps.isEmpty()
                    && now - timestamps.peekFirst() >= windowSizeMillis) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < maxRequests) {
                timestamps.addLast(now);
                return true;
            }

            return false;
        }
    }
}