package step.learning.java231web.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Map;
import step.learning.java231web.data.dao.UserDao;
import step.learning.java231web.data.dto.UserAccess;
import step.learning.java231web.data.dto.UserDto;
import step.learning.java231web.data.models.UserSignupFormModel;
import step.learning.java231web.data.models.UserTypeModel;
import step.learning.java231web.rest.RestMeta;
import step.learning.java231web.rest.RestResponse;

/**
 *
 * @author vira
 */
@Singleton
public class UserServlet extends HttpServlet {

    private final UserDao userDao;

    @Inject
    public UserServlet(UserDao userDao) {
        this.userDao = userDao;
    }
    
    @Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

    String pathInfo = req.getPathInfo();

    if (pathInfo == null || "/".equals(pathInfo)) {
        this.authenticate(req, resp);
    }
    else if ("/all".equals(pathInfo)) {
        this.getAllUsers(req, resp);
    }
  else {
            resp.getWriter().print(
                    GsonServlet.toJson(
                            RestResponse.NotFound(
                                    new RestMeta()
                                            .setServiceName("API service 'Users'")
                                            .setDataType("string"),
                                    "Path not found: " + pathInfo
                    )));
        }
}
   
    private void authenticate (HttpServletRequest req, HttpServletResponse resp)throws ServletException, IOException 
    {
        String authHeader=req.getHeader("Authorization");
if (authHeader == null || authHeader.isEmpty()) {
    resp.setStatus(401);
    resp.getWriter().print("Missing 'Authorization' header");
    return;
}
String scheme = "Basic ";

if (!authHeader.startsWith(scheme)) {
    resp.setStatus(401);
    resp.getWriter().print("Authorization scheme must be " + scheme);
    return;
}
String credentials = authHeader.substring(scheme.length());

String userPass = new String(
        Base64.getDecoder().decode(credentials)
);
String[] parts = userPass.split(":", 2);

if (parts.length != 2) {
    resp.setStatus(401);
    resp.getWriter().print("User-Pass malformed");
    return;
}
        UserAccess ua;
        UserDto user;
        try{
            ua = userDao.authenticate(parts[0], parts[1]);
            user = ua == null ? null : userDao.getUserById(ua.getUserId());
        }
        catch(SQLException ex)
        {
             resp.setStatus(500);
    resp.getWriter().print("Internal Error");
    return;
        }
        if (user == null) {
    resp.setStatus(401);
    resp.getWriter().print("Credentials rejected");
    return;
}
// формат відповіді узгоджений з фронтендом (UserType)
resp.setContentType("application/json");
resp.setCharacterEncoding("UTF-8");
resp.getWriter().print(GsonServlet.toJson(
        new UserTypeModel()
                .setName(user.getName())
                .setEmail(user.getEmail())
                .setLogin(ua.getLogin())
                .setToken(ua.getId().toString())
));
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Формуємо модель з даних форми
         UserSignupFormModel formModel =
                UserSignupFormModel.fromRequest(req);

        // Валідація моделі
         Map<String, String> errors = formModel.validate();

          if (!errors.containsKey("login")) {
        try {
            if (!userDao.isLoginAvailable(formModel.getLogin())) {
                errors.put(
                        "login",
                        "Login is already in use"
                );
            }
        }
        catch (SQLException ex) {
            resp.setStatus(500);
            resp.getWriter().print("Internal Error");
            return;
        }
    }
          
        // Якщо є помилки
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.setAttribute("formModel", formModel);

            req.setAttribute("servlet", "user");

            req.getRequestDispatcher("index.jsp")
                    .forward(req, resp);

            return;
        }

        // Якщо модель валідна - реєструємо користувача
        try {
            userDao.signupUser(formModel);

            req.setAttribute(
                    "signupMessage",
                    "Registration successful"
            );
        }
        catch (SQLException ex) {
            req.setAttribute(
                    "signupMessage",
                    ex.getMessage()
            );
        }

        req.setAttribute("servlet", "user");

        req.getRequestDispatcher("index.jsp")
                .forward(req, resp);
    }

    private void getAllUsers(HttpServletRequest req, HttpServletResponse resp) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
