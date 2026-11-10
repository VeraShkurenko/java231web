package step.learning.java231web.services.kdf;

/**
 *RFC 2898              Password-Based Cryptography
 * @author vira
 */
public interface IKdfService {
    String dk(String password, String salt);
    
}
