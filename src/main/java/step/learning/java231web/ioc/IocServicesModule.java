
package step.learning.java231web.ioc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.inject.AbstractModule;
import step.learning.java231web.services.db.IDbService;
import step.learning.java231web.services.db.MySqlDbService;
import step.learning.java231web.services.hash.IHashService;
import step.learning.java231web.services.hash.Md5HashService;
import step.learning.java231web.services.kdf.IKdfService;
import step.learning.java231web.services.kdf.PbKdf1Service;
import step.learning.java231web.services.storage.IStorageService;
import step.learning.java231web.services.storage.LocalStorageService;
import step.learning.java231web.services.timestamp.ITimestampService;
import step.learning.java231web.services.timestamp.TimestampService;

/**
 *модуль конфігурацій сервісів (служб) інжектора
 * @author vira
 */
public class IocServicesModule extends AbstractModule{

    @Override
    protected void configure() {
    bind(IHashService.class).to(Md5HashService.class);
    bind(ITimestampService.class)
        .to(TimestampService.class);
    
    bind(IDbService.class)
        .to(MySqlDbService.class);

    bind(Gson.class).toInstance(
        new GsonBuilder()
                .serializeNulls()
                .setDateFormat("yyyy-MM-dd HH:mm:ss")
                .create()
    );
    
    bind(IKdfService.class).to(PbKdf1Service.class);
    
    bind(IStorageService.class).to(LocalStorageService.class);
    
}
}
