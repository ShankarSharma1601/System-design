import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class FixedWindowRateLimiter{

    private final int maxRequest;
    private final long windowSizeMillis;

    private static class RequestInfo{
        long windowStart;
        AtomicInteger count;

        RequestInfo(long windowStart){
            this.windowStart = windowStart;
            this.count = new AtomicInteger(1);
        }
    }

    private final ConcurrentHashMap<String , RequestInfo> userRequests = new ConcurrentHashMap<>();

    public FixedWindowRateLimiter(int maxRequest , long windowSizeMillis){
        this.maxRequest = maxRequest;
        this.windowSizeMillis = windowSizeMillis;
    }

    public synchronized boolean allowRequest(String userId){
        long currentTime = System.currentTimeMillis();

        RequestInfo info = userRequests.get(userId);

        if(info == null){
            userRequests.put(userId , new RequestInfo(currentTime));
            return true;
        }

        if(currentTime - info.windowStart >= windowSizeMillis){
            info.windowStart = currentTime;
            info.count.set(1);
            return true;
        }

        if(info.count.get() < maxRequest){
            info.count.incrementAndget();
            return true;
        }

        return false;
    }

    public static void main(String args[]){
        FixedWindowRateLimiter limiter = new FixedWindowRateLimiter(3 , 10000);

        for(int i = 1;i <= 5;i++){
            System.out.println("Request" + i + ": " + limiter.allowRequest("user1"));
        }
    }
}