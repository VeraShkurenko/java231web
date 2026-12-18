package step.learning.java231web.servlets;

import com.google.gson.JsonParseException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Base64;
import java.util.Map;
import step.learning.java231web.data.dao.UserDao;
import step.learning.java231web.data.dto.UserAccess;
import step.learning.java231web.data.dto.UserDto;
import step.learning.java231web.data.models.UserSignupFormModel;
import step.learning.java231web.data.models.UserTypeModel;
import step.learning.java231web.rest.RestMeta;
import step.learning.java231web.rest.RestResponse;
import step.learning.java231web.rest.RestStatus;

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
    
    /**
     * Реєстрація: тіло запиту - JSON {name, email, login, password}
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        RestMeta meta = new RestMeta()
                .setServiceName("API service 'Users': Sign up")
                .setServerTime(System.currentTimeMillis())
                .setDataType("string");

        UserSignupFormModel formModel;
        try {
            formModel = GsonServlet.fromJson(
                    req.getReader().readAllAsString(),
                    UserSignupFormModel.class);
        }
        catch (JsonParseException ignore) {
            formModel = null;
        }
        if (formModel == null) {
            sendRest(resp, new RestResponse(RestStatus.BadRequest, meta,
                    "JSON body required: {name, email, login, password}"));
            return;
        }

        Map<String, String> errors = formModel.validate();
        if (!errors.isEmpty()) {
            // data - перелік помилок за назвами полів
            sendRest(resp, new RestResponse(RestStatus.BadRequest,
                    meta.setDataType("object"), errors));
            return;
        }

        try {
            if (!userDao.isLoginAvailable(formModel.getLogin())) {
                sendRest(resp, new RestResponse(RestStatus.Conflict, meta,
                        "Login is already in use"));
                return;
            }
            userDao.signupUser(formModel);
        }
        catch (SQLIntegrityConstraintViolationException ignore) {
            // логін зайняли між перевіркою та додаванням
            sendRest(resp, new RestResponse(RestStatus.Conflict, meta,
                    "Login is already in use"));
            return;
        }
        catch (SQLException ignore) {
            // помилку залоговано у DAO
            sendRest(resp, RestResponse.InternalError(meta, "Internal Error"));
            return;
        }
        sendRest(resp, RestResponse.Ok(meta.setDataType("null"), null));
    }

    private void sendRest(HttpServletResponse resp, RestResponse restResponse)
            throws IOException {
        resp.setStatus(restResponse.getStatus().getCode());
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().print(GsonServlet.toJson(restResponse));
    }

    private void getAllUsers(HttpServletRequest req, HttpServletResponse resp) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
