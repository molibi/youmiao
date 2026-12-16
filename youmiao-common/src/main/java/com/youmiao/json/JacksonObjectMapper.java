package com.youmiao.json;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ext.javatime.deser.LocalDateDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalTimeSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 对象映射器（Jackson 3 版本）
 * <p>
 * Spring Boot 4 起默认 JSON 库从 Jackson 2 换成 Jackson 3，注意区别：
 * 1. 包名 com.fasterxml.jackson.databind 换成 tools.jackson.databind
 *    （注解仍在 com.fasterxml.jackson.annotation，没变）
 * 2. 可变的 ObjectMapper 换成不可变的 JsonMapper，只能用 builder 构建
 * 3. 原来单列的 jackson-datatype-jsr310 已内置，包路径在 tools.jackson.databind.ext.javatime 下
 * <p>
 * 所以这里不再是 "class JacksonObjectMapper extends ObjectMapper"，而是提供一个构建方法：
 * <pre>
 *   JsonMapper mapper = JacksonObjectMapper.create();
 * </pre>
 * 需要注册到 Spring MVC 时，实现 WebMvcConfigurer 的
 * configureMessageConverters(HttpMessageConverters.ServerBuilder)，
 * 用 builder.withJsonConverter(new JacksonJsonHttpMessageConverter(JacksonObjectMapper.create())) 覆盖默认转换器。
 * 注意 Spring Framework 7 起 extendMessageConverters(List) 已被 @Deprecated(forRemoval = true)。
 */
public final class JacksonObjectMapper {

    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    public static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm";
    public static final String DEFAULT_TIME_FORMAT = "HH:mm:ss";

    private JacksonObjectMapper() {
    }

    public static JsonMapper create() {
        SimpleModule simpleModule = new SimpleModule("skyJacksonModule")
                .addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT)))
                .addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT)))
                .addDeserializer(LocalTime.class, new LocalTimeDeserializer(DateTimeFormatter.ofPattern(DEFAULT_TIME_FORMAT)))
                .addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT)))
                .addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT)))
                .addSerializer(LocalTime.class, new LocalTimeSerializer(DateTimeFormatter.ofPattern(DEFAULT_TIME_FORMAT)));

        return JsonMapper.builder()
                // 收到未知属性时不报异常
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                // 注册自定义序列化器/反序列化器
                .addModule(simpleModule)
                .build();
    }
}
