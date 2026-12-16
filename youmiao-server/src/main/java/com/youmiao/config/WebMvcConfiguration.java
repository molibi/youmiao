package com.youmiao.config;

import com.youmiao.interceptor.JwtTokenAdminInterceptor;
import com.youmiao.interceptor.JwtTokenUserInterceptor;
import com.youmiao.json.JacksonObjectMapper;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * 配置类，注册web层相关组件
 * <p>
 * 注意：springfox/knife4j 3.x 不支持 Spring Boot 4，已改用 springdoc。
 * 这里不再继承 WebMvcConfigurationSupport，改为实现 WebMvcConfigurer，
 * 否则会顶掉 Spring MVC 的默认配置，导致 swagger-ui 等静态资源 404。
 */
@Configuration
@Slf4j
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;

    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    @Value("${youmiao.upload.dir:./uploads}")
    private String uploadDir;

    /**
     * 允许前端开发服务器跨域访问
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 本地上传图片的静态资源映射：/uploads/** -> 本地 uploads 目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        log.info("本地上传目录映射：/uploads/** -> {}", location);
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }

    /**
     * 注册自定义拦截器
     *
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");


        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .excludePathPatterns("/user/user/login")
                .excludePathPatterns("/user/shop/status")
                // 商品、分类、护理套餐等浏览接口无需登录即可访问
                .excludePathPatterns("/user/category/**")
                .excludePathPatterns("/user/dish/**")
                .excludePathPatterns("/user/setmeal/**")
            ;
    }

    /**
     * 接口文档信息（原 knife4j 的 ApiInfo，现在由 springdoc 接管）
     * 访问地址：http://localhost:8080/doc.html
     */
    @Bean
    public OpenAPI skyOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("友喵·宠物护理商城接口文档")
                .version("2.0")
                .description("友喵 YOUMIAO 宠物护理商城接口文档：/user/** 为用户端接口，/admin/** 为管理端接口"));
    }

    /**
     * 扩展消息转换器
     * <p>
     * Spring Framework 7 起 {@code extendMessageConverters(List)} 与
     * {@code configureMessageConverters(List)} 都已标记 @Deprecated(forRemoval = true)，
     * 统一改成 {@link #configureMessageConverters(HttpMessageConverters.ServerBuilder)}，
     * 用 withJsonConverter 覆盖默认的 Jackson 3 JSON 转换器。
     */
    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        log.info("扩展消息转换器...");
        builder.withJsonConverter(new JacksonJsonHttpMessageConverter(JacksonObjectMapper.create()));
    }
}
