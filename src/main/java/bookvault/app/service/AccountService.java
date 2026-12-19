package bookvault.app.service;

import bookvault.app.model.ApiException;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountService {
    private final Map<String,User> users = new HashMap<>();
    private final Map<String,String> idsByName = new HashMap<>();
    private final CatalogService catalog;
    private final TokenService tokens;
    private final SecureRandom random = new SecureRandom();

    private static final class User {
        final String id;
        final String name;
        final byte[] salt;
        final byte[] password;
        final Set<String> books = new HashSet<>();
        User(String id,String name,byte[] salt,byte[] password) {
            this.id=id; this.name=name; this.salt=salt; this.password=password;
        }
    }

    public AccountService(CatalogService catalog, TokenService tokens) {
        this.catalog=catalog; this.tokens=tokens;
        register("student","Student@123");
    }

    private byte[] hash(String password,byte[] salt) {
        PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,120000,256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
        finally { spec.clearPassword(); }
    }

    private Map<String,Object> profile(User user) {
        return Map.of("userId",user.id,"username",user.name,"books",catalog.collection(user.books));
    }

    public synchronized Map<String,Object> register(String name,String password) {
        if (name.isBlank() || name.length()>80 || password.length()<8 || password.length()>128
            || password.chars().noneMatch(Character::isUpperCase) || password.chars().noneMatch(Character::isLowerCase)
            || password.chars().noneMatch(Character::isDigit) || password.chars().allMatch(Character::isLetterOrDigit))
            throw new ApiException(400,"Password needs 8 characters, upper/lowercase, number and symbol; username required");
        if (idsByName.containsKey(name)) throw new ApiException(409,"Username already exists");
        byte[] salt=new byte[16]; random.nextBytes(salt);
        User user=new User(UUID.randomUUID().toString(),name,salt,hash(password,salt));
        users.put(user.id,user); idsByName.put(name,user.id);
        return profile(user);
    }

    public synchronized Map<String,Object> login(String name,String password) {
        User user=users.get(idsByName.get(name));
        if (user==null || password.length()>128 || !MessageDigest.isEqual(hash(password,user.salt),user.password))
            throw new ApiException(401,"Invalid username or password");
        return Map.of("userId",user.id,"token",tokens.issue(user.id),"status","Success");
    }

    private User authorize(String header,String userId) {
        if (header==null || !header.startsWith("Bearer ")) throw new ApiException(401,"Authorization required");
        String current=tokens.verify(header.substring(7)).orElseThrow(() -> new ApiException(401,"Authorization required"));
        if (!current.equals(userId)) throw new ApiException(403,"Access denied");
        User user=users.get(current);
        if (user==null) throw new ApiException(401,"Authorization required");
        return user;
    }

    public synchronized Map<String,Object> getProfile(String header,String id) {
        return profile(authorize(header,id));
    }

    public synchronized Map<String,Object> add(String header,String id,List<String> isbns) {
        User user=authorize(header,id);
        if (isbns.isEmpty()) throw new ApiException(400,"collectionOfIsbns required");
        for(String isbn:isbns) {
            catalog.find(isbn);
            if(user.books.contains(isbn)) throw new ApiException(409,"Book already in collection");
        }
        user.books.addAll(isbns);
        return profile(user);
    }

    public synchronized Map<String,Object> remove(String header,String id,String isbn) {
        User user=authorize(header,id);
        if(!user.books.remove(isbn)) throw new ApiException(404,"Book not in collection");
        return profile(user);
    }
}
