package net.alex9849.cocktailpi.testsupport;

import net.alex9849.cocktailpi.utils.SpringUtility;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Some model classes look up services through the static {@link SpringUtility#getBean(Class)}.
 * This helper installs a mocked application context for plain unit tests and restores the previous one afterwards
 * (integration tests share a cached Spring context that has registered itself there).
 */
public final class SpringBeans {
    private static ApplicationContext previous;

    private SpringBeans() {
    }

    /**
     * Installs a mocked context. Beans that are not registered with {@link #register} are returned as Mockito mocks.
     */
    public static ApplicationContext install() {
        previous = SpringUtility.getContext();
        ApplicationContext context = Mockito.mock(ApplicationContext.class, invocation -> {
            if (invocation.getMethod().getName().equals("getBean")
                    && invocation.getArguments().length == 1
                    && invocation.getArguments()[0] instanceof Class<?> clazz) {
                return Mockito.mock(clazz);
            }
            return null;
        });
        ReflectionTestUtils.setField(SpringUtility.class, "applicationContext", context);
        return context;
    }

    public static <T> void register(ApplicationContext context, Class<T> clazz, T bean) {
        Mockito.doReturn(bean).when(context).getBean(clazz);
    }

    public static void uninstall() {
        ReflectionTestUtils.setField(SpringUtility.class, "applicationContext", previous);
        previous = null;
    }
}
