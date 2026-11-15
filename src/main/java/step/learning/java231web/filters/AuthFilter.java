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
 * За успішної перевірки у запит додається атрибут "authUserAccess"
 * @author Lector
 */
// xthtp  ioc анотацію зхмінено
@Singleton
//@WebFilter("/*")  // анотації спрощують реєстрацію фільтрів, але
// !! не дозволяють регулювати їх порядок
// тоді як web.xml чи IoC дозволяють
public class AuthFilter implements Filter {

    public static final String authAttribute = "authUserAccess";
    private static final String scheme = "Bearer ";

    private final UserDao userDao;

    @Inject
    public AuthFilter(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public void doFilter(ServletRequest sr, ServletResponse sr1, FilterChain fc) throws IOException, ServletException {
        sr.setAttribute("auth", "checked");

        String authHeader = ((HttpServletRequest) sr).getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith(scheme)) {
            String token = authHeader.substring(scheme.length()).trim();
            if (!token.isEmpty()) {
                try {
                    UserAccess ua = userDao.getUserAccessById(token);
                    if (ua != null) {
                        sr.setAttribute(authAttribute, ua);
                    }
                }
                catch (SQLException ignore) {
                    // помилку залоговано у DAO, запит лишається неавторизованим
                }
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
