package step.learning.java231web.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import step.learning.java231web.services.hash.IHashService;
import step.learning.java231web.services.timestamp.ITimestampService;
import step.learning.java231web.services.timestamp.TimestampService;

/**
 *
 * @author samoylenko_d
 */
@Singleton

public class HomeServlet extends HttpServlet {

    private final IHashService _hashService;
     private final ITimestampService _timestampService;
 @Inject
public HomeServlet(
        IHashService hashService,
        ITimestampService timestampService
) {
    this._hashService = hashService;
    this._timestampService = timestampService;
}
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // закладаємо до req додатковий атрибут, який дасть можливість
        // контролю факту проходження запиту через сервлет
        req.setAttribute("servlet", "Home");
        req.setAttribute("hash", _hashService.hexDigest("123"));
          req.setAttribute(
                "timestamp",
                  _timestampService.getTimestamp()
        );

        req.setAttribute(
                "timestampMs",
                _timestampService.getTimestampMs()
        );
        // передаємо управління на представлення (~return View("index.jsp"))
        req.getRequestDispatcher("index.jsp")
                .forward(req, resp);
    }
    
}
