package net.alex9849.cocktailpi.endpoints;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.ExceptionHandlerExceptionResolver;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Maps exceptions thrown by endpoints to HTTP responses, resolved the same way Spring MVC does at runtime.
 */
@ExtendWith(OutputCaptureExtension.class)
class ExceptionResponderTest {
    private ExceptionHandlerExceptionResolver resolver;

    @BeforeEach
    void setUp() {
        StaticApplicationContext context = new StaticApplicationContext();
        context.registerSingleton("exceptionResponder", ExceptionResponder.class);
        resolver = new ExceptionHandlerExceptionResolver();
        resolver.setMessageConverters(List.of(new JacksonJsonHttpMessageConverter()));
        resolver.setApplicationContext(context);
        resolver.afterPropertiesSet();
    }

    private MockHttpServletResponse resolve(Exception exception) {
        MockHttpServletResponse response = new MockHttpServletResponse();
        ModelAndView result = resolver.resolveException(new MockHttpServletRequest("GET", "/api/recipe/1/image"),
                response, null, exception);
        assertThat(result).as("exception handled by ExceptionResponder").isNotNull();
        return response;
    }

    /** Regression: a client that closed the connection produced a long stack trace (and a 500 nobody receives). */
    @Test
    void clientAbortIsIgnoredSilently(CapturedOutput output) throws Exception {
        MockHttpServletResponse response = resolve(new AsyncRequestNotUsableException("Broken pipe"));

        assertThat(response.getContentAsString()).isEmpty();
        assertThat(response.getStatus()).isNotEqualTo(500);
        assertThat(output).doesNotContain("AsyncRequestNotUsableException");
    }

    @Test
    void accessDeniedIsAnsweredWith403() throws Exception {
        MockHttpServletResponse response = resolve(new AccessDeniedException("Access Denied"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("Access Denied");
    }

    @Test
    void illegalArgumentIsAnsweredWith400() throws Exception {
        MockHttpServletResponse response = resolve(new IllegalArgumentException("Name too long"));

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString()).contains("Name too long");
    }

    @Test
    void otherErrorsAreAnsweredWith500() throws Exception {
        MockHttpServletResponse response = resolve(new RuntimeException("boom"));

        assertThat(response.getStatus()).isEqualTo(500);
        assertThat(response.getContentAsString()).contains("boom");
    }
}
