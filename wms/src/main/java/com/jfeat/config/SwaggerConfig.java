package com.jfeat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Swagger API 文档配置
 *
 * 配置 Swagger 2 生成 API 文档
 * 访问地址: /swagger-ui.html
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig {

    /**
     * 创建 API 文档
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.jfeat.am.module"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * API 信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("WMS 仓库管理系统 API 文档")
                .description("WMS (Warehouse Management System) 仓库管理系统 API 文档。" +
                        "\n\n系统功能模块：" +
                        "\n- 产品管理：产品的创建、查询、更新和删除" +
                        "\n- SKU管理：库存量单位的管理，支持多规格组合" +
                        "\n- 仓库管理：仓库的创建、查询、更新和删除" +
                        "\n- 库存管理：库存盘点、出入库记录查询" +
                        "\n- 入库管理：采购入库、退货入库等" +
                        "\n- 出库管理：销售出库、领料出库等" +
                        "\n- 调拨管理：仓库间库存调拨" +
                        "\n- 盘点管理：库存盘点和差异处理")
                .termsOfServiceUrl("https://github.com/jfeat/wms")
                .contact(new Contact("JFeat Team", "https://github.com/jfeat", "support@jfeat.com"))
                .version("21.0.0")
                .build();
    }
}
