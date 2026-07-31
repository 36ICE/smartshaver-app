package org.lanjing.shaveriot.smartshaver.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * Swagger / OpenAPI 文档配置。
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智能剃须刀 IoT 小程序后端 API")
                        .description("设备 / 录音 / 用户素材管理接口")
                        .version("1.0.0"))
                .tags(Arrays.asList(
                        new Tag().name("用户管理").description("登录、用户信息"),
                        new Tag().name("设备管理").description("剃须刀设备绑定 / 查询 / 上报"),
                        new Tag().name("录音管理").description("设备录音上传 / 删除"),
                        new Tag().name("素材管理").description("用户动画 / 图片素材")
                ));
    }
}
