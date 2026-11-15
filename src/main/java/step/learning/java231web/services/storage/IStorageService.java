package step.learning.java231web.services.storage;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Сервіс роботи зі сховищем файлів (зображень товарів)
 * @author vira
 */
public interface IStorageService {
    /**
     * Базова адреса сховища, напр. http://localhost:8080/java231web/storage/
     */
    String getStorageUrl(HttpServletRequest req);

    /**
     * Перетворює відносний шлях (ім'я файлу) у повний URL.
     * null/порожнє значення залишається null,
     * абсолютні адреси (http/https) повертаються без змін
     */
    String getFullUrl(HttpServletRequest req, String imageUrl);
}
