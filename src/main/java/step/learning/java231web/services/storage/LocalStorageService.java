package step.learning.java231web.services.storage;

import com.google.inject.Singleton;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Локальне сховище: файли лежать у src/main/webapp/storage
 * і віддаються сервером як статичні ресурси
 * @author vira
 */
@Singleton
public class LocalStorageService implements IStorageService {
    private static final String storageFolder = "/storage/";

    @Override
    public String getStorageUrl(HttpServletRequest req) {
        // http://localhost:8080 + /java231web + /storage/
        String scheme = req.getScheme();
        int port = req.getServerPort();
        boolean isDefaultPort =
                ("http".equals(scheme) && port == 80)
             || ("https".equals(scheme) && port == 443);
        return scheme + "://" + req.getServerName()
                + (isDefaultPort ? "" : ":" + port)
                + req.getContextPath()
                + storageFolder;
    }

    @Override
    public String getFullUrl(HttpServletRequest req, String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl;   // вже повна адреса
        }
        // прибираємо можливі ведучі "/" та "storage/" щоб не дублювати
        String fileName = imageUrl;
        while (fileName.startsWith("/")) {
            fileName = fileName.substring(1);
        }
        if (fileName.startsWith("storage/")) {
            fileName = fileName.substring("storage/".length());
        }
        return getStorageUrl(req) + fileName;
    }
}
