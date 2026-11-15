package step.learning.java231web.filters;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.sql.SQLException;
import step.learning.java231web.data.dao.UserDao;
import step.learning.java231web.data.dto.UserAccess;

/**
 * Фільтр перевірки авторизації
 * Схема Bearer: токеном є id з user_accesses (видається GET /user).
 * Токен береться із заголовка "Authorization: Bearer ..." або,
 * якщо заголовка немає, з GET-параметра ?token=... (зручно для браузера).
 * За успішної перевірки у запит додається атрибут "authUserAccess",
 * якщо токен передано, але його відхилено - атрибут "authTokenRejected"
 * @author Lector
 */
// xthtp  ioc анотацію зхмінено
@Singleton
//@WebFilter("/*")  // анотації спрощують реєстрацію фільтрів, але
// !! не дозволяють регулювати їх порядок
// тоді як web.xml чи IoC дозволяють
public class AuthFilter implements Filter {

    public static final String authAttribute = "authUserAccess";
    public static final String authRejectedAttribute = "authTokenRejected";
    public static final String tokenParameter = "token";
    private static final String scheme = "Bearer ";

    private final UserDao userDao;

    @Inject
    public AuthFilter(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public void doFilter(ServletRequest sr, ServletResponse sr1, FilterChain fc) throws IOException, ServletException {
        sr.setAttribute("auth", "checked");

        HttpServletRequest req = (HttpServletRequest) sr;
        String token = null;
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.regionMatches(true, 0, scheme, 0, scheme.length())) {
            token = authHeader.substring(scheme.length()).trim();
        }
        else {
            token = req.getParameter(tokenParameter);   // ?token=...
        }
        if (token != null && !token.isBlank()) {
            UserAccess ua = null;
            try {
                ua = userDao.getUserAccessById(token.trim());
            }
            catch (SQLException ignore) {
                // помилку залоговано у DAO, запит лишається неавторизованим
            }
            if (ua != null) {
                sr.setAttribute(authAttribute, ua);
            }
            else {
                sr.setAttribute(authRejectedAttribute, true);
            }
        }
        fc.doFilter(sr, sr1);
    }

}
/*
Д.З. Додати фільтр-логер, який виводитиме на консоль
всі запити, що надходять: дата-час, адреса запиту
Зареєструвати через web.xml
До звіту додати скріншоти консолі
*/
