package step.learning.java231web.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import step.learning.java231web.data.dao.SectionDao;
import step.learning.java231web.data.dto.ProductDto;
import step.learning.java231web.data.dto.ProductVersionDto;
import step.learning.java231web.data.dto.SectionDto;
import step.learning.java231web.rest.RestMeta;
import step.learning.java231web.rest.RestResponse;
import step.learning.java231web.services.storage.IStorageService;

/**
 * API розділів товарів
 * GET /section/{slug}  - розділ з товарами та їх версіями
 * imageUrl розділу, товарів та версій віддаються повними URL
 * @author vira
 */
@Singleton
public class SectionServlet extends HttpServlet {

    private static final String serviceName = "API service 'Section'";

    private final SectionDao sectionDao;
    private final IStorageService storageService;

    @Inject
    public SectionServlet(SectionDao sectionDao, IStorageService storageService) {
        this.sectionDao = sectionDao;
        this.storageService = storageService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        String slug = pathInfo == null ? "" : pathInfo.substring(1);
        SectionDto section;
        try {
            section = slug.isEmpty() ? null : sectionDao.getBySlug(slug);
        }
        catch (SQLException ex) {
            resp.setStatus(500);
            resp.getWriter().print(GsonServlet.toJson(
                    RestResponse.InternalError(meta("string"), "Internal Error")));
            return;
        }
        if (section == null) {
            resp.setStatus(404);
            resp.getWriter().print(GsonServlet.toJson(
                    RestResponse.NotFound(meta("string"), "Section not found: " + slug)));
            return;
        }
        this.resolveImageUrls(req, section);
        resp.getWriter().print(GsonServlet.toJson(
                RestResponse.Ok(meta("object"), section)));
    }

    private RestMeta meta(String dataType) {
        return new RestMeta()
                .setServiceName(serviceName)
                .setDataType(dataType);
    }

    /**
     * Заміна відносних шляхів imageUrl на повні URL
     */
    private void resolveImageUrls(HttpServletRequest req, SectionDto section) {
        section.setImageUrl(storageService.getFullUrl(req, section.getImageUrl()));
        for (ProductDto product : section.getProducts()) {
            product.setImageUrl(storageService.getFullUrl(req, product.getImageUrl()));
            for (ProductVersionDto version : product.getVersions()) {
                version.setImageUrl(storageService.getFullUrl(req, version.getImageUrl()));
            }
        }
    }
}
