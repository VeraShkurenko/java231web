package step.learning.java231web.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import step.learning.java231web.data.dao.ProductDao;
import step.learning.java231web.data.dto.ProductDto;
import step.learning.java231web.data.dto.ProductVersionDto;
import step.learning.java231web.rest.RestMeta;
import step.learning.java231web.rest.RestResponse;
import step.learning.java231web.services.storage.IStorageService;

/**
 * API товарів
 * GET /product/{slug}  - товар з усіма версіями (замість slug можна вказати id)
 * imageUrl товару та версій віддаються повними URL
 * @author vira
 */
@Singleton
public class ProductServlet extends HttpServlet {

    private static final String serviceName = "API service 'Product'";

    private final ProductDao productDao;
    private final IStorageService storageService;

    @Inject
    public ProductServlet(ProductDao productDao, IStorageService storageService) {
        this.productDao = productDao;
        this.storageService = storageService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        String slug = pathInfo == null ? "" : pathInfo.substring(1);
        ProductDto product;
        try {
            product = slug.isEmpty() ? null : productDao.getBySlugOrId(slug);
        }
        catch (SQLException ex) {
            resp.setStatus(500);
            resp.getWriter().print(GsonServlet.toJson(
                    RestResponse.InternalError(meta("string"), "Internal Error")));
            return;
        }
        if (product == null) {
            resp.setStatus(404);
            resp.getWriter().print(GsonServlet.toJson(
                    RestResponse.NotFound(meta("string"), "Product not found: " + slug)));
            return;
        }
        product.setImageUrl(storageService.getFullUrl(req, product.getImageUrl()));
        for (ProductVersionDto version : product.getVersions()) {
            version.setImageUrl(storageService.getFullUrl(req, version.getImageUrl()));
        }
        resp.getWriter().print(GsonServlet.toJson(
                RestResponse.Ok(meta("object"), product)));
    }

    private RestMeta meta(String dataType) {
        return new RestMeta()
                .setServiceName(serviceName)
                .setDataType(dataType);
    }
}
