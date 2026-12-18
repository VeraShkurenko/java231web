package step.learning.java231web.ioc;

import com.google.inject.servlet.ServletModule;
import step.learning.java231web.filters.*;
import step.learning.java231web.servlets.*;

/**
 * модуль конфігурацій сервлетів (і фільтрів) інжектора 
 * @author vira
 */
public class IocServletsModule extends ServletModule{

    @Override
    protected void configureServlets() { 
        //з переходом на ioc yеобхідно зняти всі @Web-анотаціїї 
        // з фільтрів та сервлетів, а також прибрати їх з web.xml
        // до фільтрів та сервлетів НЕОБХІДНО додати анотацію @Singleton 
    filter("/*").through(EncodingFilter.class);
    filter("/*").through(CorsFilter.class);
    filter("/*").through(AuthFilter.class);
    
    serve("/").with(HomeServlet.class);    
    serve("/about").with(AboutServlet.class);
    serve("/db").with(DbServlet.class);
    serve("/gson").with(GsonServlet.class);
    serve("/privacy").with(PrivacyServlet.class);
    serve("/user", "/user/*").with(UserServlet.class);
    serve("/cart", "/cart/*").with(CartServlet.class);
    serve("/product/*").with(ProductServlet.class);
    serve("/section", "/section/*").with(SectionServlet.class);
  
    }
    
}
