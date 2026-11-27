package core.framework.json;

import core.framework.internal.json.JSONAnnotationIntrospector;
import core.framework.internal.json.JSONMapper;
import core.framework.util.Strings;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.introspect.VisibilityChecker;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.util.StdDateFormat;
import tools.jackson.module.afterburner.AfterburnerModule;
import tools.jackson.module.blackbird.BlackbirdModule;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.NONE;
import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.PUBLIC_ONLY;

/**
 * @author neo
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@Warmup(iterations = 3, time = 3)
@Measurement(iterations = 10, time = 3)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class JSONBenchmark {
    private static ObjectMapper createObjectMapper(String mode) {
        JsonMapper.Builder builder = JsonMapper.builder();

        if ("blackbird".equals(mode)) {
            builder.addModule(new BlackbirdModule());
        } else if ("afterburner".equals(mode)) {
            // disable value class loader to avoid jdk illegal reflection warning, requires JSON class/fields must be public
            builder.addModule(new AfterburnerModule().setUseValueClassLoader(false));
        }

        return builder.addModule(JSONMapper.timeModule())
                .defaultDateFormat(new StdDateFormat())
                // only auto detect field, and default visibility is public_only, refer to com.fasterxml.jackson.databind.introspect.VisibilityChecker.Std
                // only detect public fields, refer to com.fasterxml.jackson.databind.introspect.VisibilityChecker.Std
                .changeDefaultVisibility(_ -> new VisibilityChecker(PUBLIC_ONLY, NONE, NONE, NONE, NONE, NONE))
                .enable(StreamWriteFeature.USE_FAST_DOUBLE_WRITER)
                .enable(StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION)
                .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                // e.g. disable convert empty string to Integer null
                .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
                .disable(EnumFeature.WRITE_ENUMS_USING_TO_STRING)
                .annotationIntrospector(new JSONAnnotationIntrospector())
                .deactivateDefaultTyping()
                .build();
    }
    private ObjectReader noneReader;
    private ObjectWriter noneWriter;
    private ObjectReader afterburnerReader;
    private ObjectWriter afterburnerWriter;
    private ObjectReader blackbirdReader;
    private ObjectWriter blackbirdWriter;
    private byte[] body;



    static void main() {
        ObjectMapper blackbird = createObjectMapper("blackbird");
        byte[] body = Strings.bytes("""
                {"isEnabled":true,"amountLowerBound":50,"amountUpperBound":50000,"usdtAmountLowerBound":50000,"usdtAmountUpperBound":1,"isToPayEnabled":true,"toPayAmountLowerBound":100,"toPayAmountUpperBound":50000,"isAutoAuditEnabled":true,"bankMatchingConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,600,1000,1500,1800,2000,2500,5000,10000,20000,50000]},"alipayMatchingConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,5000,10000,20000,50000]},"alipayConfigLimit":{"isEnabled":true,"dailyCountUpperBound":5,"dailyAmountUpperBound":99999.99},"wechatMatchingConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,1000,5000,10000,20000,50000]},"wechatConfigLimit":{"isEnabled":true,"dailyCountUpperBound":100,"dailyAmountUpperBound":99999.99},"digitalRMBConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,1000,2000,5000,10000,20000,50000]},"digitalRMBConfigLimit":{"isEnabled":true,"dailyCountUpperBound":10,"dailyAmountUpperBound":99999.99},"allowCustomAmount":true,"fixedAmounts":[100,200,500,600,1000,1500,1800,2000,2500,5000,10000,20000,50000]}
                """);
        blackbird.readerFor(WithdrawalConfig.class).readValue(body);
    }

    // afterburner uses asm, blackbird uses LambdaMetafactory, so it doesn't support field access yet and LambdaMetafactory tends to be slower as well
    @Setup
    public void setup() {
        ObjectMapper mapper = createObjectMapper("none");
        JavaType type = mapper.getTypeFactory().constructType(WithdrawalConfig.class);
        noneReader = mapper.readerFor(type);
        noneWriter = mapper.writerFor(type);

        mapper = createObjectMapper("afterburner");
        type = mapper.getTypeFactory().constructType(WithdrawalConfig.class);
        afterburnerReader = mapper.readerFor(type);
        afterburnerWriter = mapper.writerFor(type);

        mapper = createObjectMapper("blackbird");
        type = mapper.getTypeFactory().constructType(WithdrawalConfig.class);
        blackbirdReader = mapper.readerFor(type);
        blackbirdWriter = mapper.writerFor(type);

        body = Strings.bytes("""
                {"isEnabled":true,"amountLowerBound":50,"amountUpperBound":50000,"usdtAmountLowerBound":50000,"usdtAmountUpperBound":1,"isToPayEnabled":true,"toPayAmountLowerBound":100,"toPayAmountUpperBound":50000,"isAutoAuditEnabled":true,"bankMatchingConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,600,1000,1500,1800,2000,2500,5000,10000,20000,50000]},"alipayMatchingConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,5000,10000,20000,50000]},"alipayConfigLimit":{"isEnabled":true,"dailyCountUpperBound":5,"dailyAmountUpperBound":99999.99},"wechatMatchingConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,1000,5000,10000,20000,50000]},"wechatConfigLimit":{"isEnabled":true,"dailyCountUpperBound":100,"dailyAmountUpperBound":99999.99},"digitalRMBConfig":{"isEnabled":true,"matchedAmounts":[100,200,500,1000,2000,5000,10000,20000,50000]},"digitalRMBConfigLimit":{"isEnabled":true,"dailyCountUpperBound":10,"dailyAmountUpperBound":99999.99},"allowCustomAmount":true,"fixedAmounts":[100,200,500,600,1000,1500,1800,2000,2500,5000,10000,20000,50000]}
                """);
    }

    @Benchmark
    public void blackbird() {
        Object bean = blackbirdReader.readValue(body);
        blackbirdWriter.writeValueAsString(bean);
    }

    @Benchmark
    public void afterburner() {
        Object bean = afterburnerReader.readValue(body);
        afterburnerWriter.writeValueAsString(bean);
    }

    @Benchmark
    public void none() throws IOException {
//        Object bean = reader.readValue(new String(body, StandardCharsets.UTF_8));
//        byte[] json = writer.writeValueAsBytes(bean);
//        byte[] bytes = Strings.bytes(writer.writeValueAsString(bean));

        Object bean = noneReader.readValue(body);
        noneWriter.writeValueAsString(bean);
    }
}
