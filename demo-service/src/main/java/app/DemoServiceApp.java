package app;

import core.framework.api.http.HTTPStatus;
import core.framework.http.HTTPMethod;
import core.framework.log.ActionLogContext;
import core.framework.module.App;
import core.framework.module.SystemModule;
import core.framework.util.Threads;
import core.framework.web.Response;

import java.time.Duration;

/**
 * @author neo
 */
public class DemoServiceApp extends App {
    @Override
    protected void initialize() {
        load(new SystemModule("sys.properties"));

//        redis().host("localhost");
        load(new ProductModule());
        load(new JobModule());
//        load(new CustomerModule());

        http().route(HTTPMethod.GET, "/503", request -> Response.text("hello").status(HTTPStatus.SERVICE_UNAVAILABLE));
        http().route(HTTPMethod.GET, "/204", request -> Response.empty());
        http().route(HTTPMethod.GET, "/long", request -> {
            Thread.sleep(10000);
            return Response.empty();
        });

        http().route(HTTPMethod.PUT, "/test", request ->
        {
            Threads.sleepRoughly(Duration.ofSeconds(1));
            ActionLogContext.triggerTrace(true);
            return Response.text("12345".repeat(10));
        });
    }
}
