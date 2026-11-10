/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package step.learning.java231web.ioc;

import com.google.inject.Injector;
import com.google.inject.Guice;
import com.google.inject.servlet.GuiceServletContextListener;

/**
 * ContextListener- підписник на подію створення контексту, яка відповідає за запуск застосунку 
 * @author vira
 */
public class IocContextListener extends GuiceServletContextListener {

    @Override
    protected Injector getInjector() {
    return Guice.createInjector(
            new IocServicesModule(),
            new IocServletsModule()
    );
    }
    
}
