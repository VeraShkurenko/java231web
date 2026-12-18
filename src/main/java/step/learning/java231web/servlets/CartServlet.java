package step.learning.java231web.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import step.learning.java231web.data.dao.CartDao;
import step.learning.java231web.data.dto.CartDto;
import step.learning.java231web.data.dto.CartItemDto;
import step.learning.java231web.data.dto.ProductDto;
import step.learning.java231web.data.dto.ProductVersionDto;
import step.learning.java231web.data.dto.UserAccess;
import step.learning.java231web.filters.AuthFilter;
import step.learning.java231web.rest.RestMeta;
import step.learning.java231web.rest.RestResponse;
import step.learning.java231web.rest.RestStatus;
import step.learning.java231web.services.storage.IStorageService;

/**
 * API кошиків
 * GET /cart/history  - історія кошиків авторизованого користувача
 * GET /cart/id/{id}  - окремий кошик (деталі замовлення),
 *                      403 якщо кошик не знайдено або він належить іншому користувачу
 * imageUrl товарів та товарних версій віддаються повними URL
 * @author vira
 */
@Singleton
public class CartServlet extends HttpServlet {

    private static final String serviceName = "API service 'Cart'";

    private final CartDao cartDao;
    private final IStorageService storageService;

    @Inject
    public CartServlet(CartDao cartDao, IStorageService storageService) {
        this.cartDao = cartDao;
        this.storageService = storageService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        UserAccess ua = (UserAccess) req.getAttribute(AuthFilter.authAttribute);
        if (ua == null) {
            resp.setStatus(401);
            resp.getWriter().print(
                    GsonServlet.toJson(
                            RestResponse.Unauthorized(
                                    new RestMeta()
                                            .setServiceName(serviceName)
                                            .setDataType("string"),
                                    req.getAttribute(AuthFilter.authRejectedAttribute) != null
                                            ? "Token rejected"
                                            : "Token required: header 'Authorization: Bearer <token>' or ?token=<token>"
                    )));
            return;
        }

        String pathInfo = req.getPathInfo();

        if ("/history".equals(pathInfo)) {
            this.getHistory(req, resp, ua);
        }
        else if (pathInfo != null && pathInfo.startsWith("/id/")) {
            this.getCartById(req, resp, ua, pathInfo.substring("/id/".length()));
        }
        else {
            resp.setStatus(404);
            resp.getWriter().print(
                    GsonServlet.toJson(
                            RestResponse.NotFound(
                                    new RestMeta()
                                            .setServiceName(serviceName)
                                            .setDataType("string"),
                                    "Path not found: " + pathInfo
                    )));
        }
    }

    private void getHistory(HttpServletRequest req, HttpServletResponse resp, UserAccess ua)
            throws IOException {
        List<CartDto> history;
        try {
            history = cartDao.getHistory(ua.getUserId().toString());
        }
        catch (SQLException ex) {
            sendInternalError(resp);
            return;
        }
        for (CartDto cart : history) {
            this.resolveImageUrls(req, cart);
        }
        resp.getWriter().print(
                GsonServlet.toJson(
                        RestResponse.Ok(
                                new RestMeta()
                                        .setServiceName(serviceName)
                                        .setDataType("array"),
                                history
                )));
    }

    private void getCartById(HttpServletRequest req, HttpServletResponse resp,
            UserAccess ua, String cartId) throws IOException {
        try {
            UUID.fromString(cartId);
        }
        catch (IllegalArgumentException ex) {
            resp.setStatus(400);
            resp.getWriter().print(
                    GsonServlet.toJson(
                            new RestResponse(
                                    RestStatus.BadRequest,
                                    new RestMeta()
                                            .setServiceName(serviceName)
                                            .setDataType("string"),
                                    "Invalid cart id: " + cartId
                    )));
            return;
        }
        CartDto cart;
        try {
            cart = cartDao.getById(cartId);
        }
        catch (SQLException ex) {
            sendInternalError(resp);
            return;
        }
        // кошик має існувати і належати користувачу з токена,
        // інакше - 403 (не розкриваємо, чи існує чужий кошик)
        if (cart == null || !ua.getUserId().equals(cart.getUserId())) {
            resp.setStatus(403);
            resp.getWriter().print(
                    GsonServlet.toJson(
                            RestResponse.Forbidden(
                                    new RestMeta()
                                            .setServiceName(serviceName)
                                            .setDataType("string"),
                                    "Access to cart denied: " + cartId
                    )));
            return;
        }
        this.resolveImageUrls(req, cart);
        resp.getWriter().print(
                GsonServlet.toJson(
                        RestResponse.Ok(
                                new RestMeta()
                                        .setServiceName(serviceName)
                                        .setDataType("object"),
                                cart
                )));
    }

    /**
     * Заміна відносних шляхів imageUrl (товар, товарна версія) на повні URL
     */
    private void resolveImageUrls(HttpServletRequest req, CartDto cart) {
        for (CartItemDto item : cart.getCartItems()) {
            ProductVersionDto version = item.getProductVersion();
            if (version == null) {
                continue;
            }
            version.setImageUrl(
                    storageService.getFullUrl(req, version.getImageUrl()));
            ProductDto product = version.getProduct();
            if (product != null) {
                product.setImageUrl(
                        storageService.getFullUrl(req, product.getImageUrl()));
            }
        }
    }

    private void sendInternalError(HttpServletResponse resp) throws IOException {
        resp.setStatus(500);
        resp.getWriter().print(
                GsonServlet.toJson(
                        RestResponse.InternalError(
                                new RestMeta()
                                        .setServiceName(serviceName)
                                        .setDataType("string"),
                                "Internal Error"
                )));
    }
}
