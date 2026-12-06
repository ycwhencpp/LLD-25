package AuthenticationManager;

import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;

public class main {
    public static void main(String[] args) {
        AuthManager auth = new InMemoryAuthManager();

        auth.generate(1, 100, 100);
        auth.generate(2, 100, 10);

        auth.renew(1, 200);

        auth.countUnexpiredTokens(300); // 1

        auth.generate(4, 700, 100);

        auth.countUnexpiredTokens(800); // 2
    }
}

/**
 * Implement:
    - generate(tokenId, currentTime, ttl)
    - renew(tokenId, currentTime)
    - countUnexpiredTokens(currentTime)
    - Tokens expire after TTL. Renew only valid, unexpired tokens.
 * 
 */

interface AuthManager{
    public void generate(int tokenId, long currentTime, long ttl);
    public void renew(int tokenId, long currentTime);
    public void countUnexpiredTokens(long currentTime);
}

class InMemoryAuthManager implements AuthManager{
    HashMap<Integer, Long> authStore = new HashMap<>();
    PriorityQueue<Token> pq = new PriorityQueue<>((Comparator.comparingLong(Token::expiresAt)));
    int counter =0;
    final long TTL = 1000;


    public void generate(int tokenId, long currentTime, long ttl) {
        if(authStore.containsKey(tokenId)){
            throw new IllegalStateException("invalid token id ");
        }
        authStore.put(tokenId, currentTime+ttl);
        pq.offer(new Token(tokenId, currentTime+ttl));
    }

    
    public void renew(int tokenId, long currentTime) {
        if(!authStore.containsKey(tokenId)){
            throw new IllegalStateException("invalid token id ");
        }
        authStore.put(tokenId, currentTime+TTL);
        pq.offer(new Token(tokenId, currentTime+TTL));
    }

    public void countUnexpiredTokens(long currentTime) {
        cleanExpiredToken(currentTime);
        System.out.println(pq.size());
    }

    public void cleanExpiredToken(long currentTime){
        while(!pq.isEmpty() && pq.peek().expiresAt() <= currentTime){
            if(pq.peek().expiresAt()<= currentTime && pq.peek().expiresAt() == authStore.get(pq.peek().id())){
                authStore.remove(pq.peek().id());
                pq.poll();
            }
        }
    }
}

record Token(int id, long expiresAt){

}