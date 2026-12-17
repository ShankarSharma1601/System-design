public class TokenBucketRateLimiter {

    private final long capacity;
    private final double refillRatePerSecond;

    private double tokens;
    private long lastRefillTimestamp;

    public TokenBucketRateLimiter(
            long capacity,
            double refillRatePerSecond) {

        this.capacity = capacity;
        this.refillRatePerSecond = refillRatePerSecond;
        this.tokens = capacity;
        this.lastRefillTimestamp = System.nanoTime();
    }

    public synchronized boolean allowRequest() {

        refill();

        if (tokens >= 1) {
            tokens -= 1;
            return true;
        }

        return false;
    }

    private void refill() {

        long now = System.nanoTime();

        double elapsedSeconds =
                (now - lastRefillTimestamp) / 1_000_000_000.0;

        double tokensToAdd =
                elapsedSeconds * refillRatePerSecond;

        tokens = Math.min(capacity, tokens + tokensToAdd);

        lastRefillTimestamp = now;
    }

    public static void main(String[] args) {

        TokenBucketRateLimiter limiter =
                new TokenBucketRateLimiter(5, 2);

        for (int i = 0; i < 10; i++) {
            System.out.println(limiter.allowRequest());
        }
    }
}