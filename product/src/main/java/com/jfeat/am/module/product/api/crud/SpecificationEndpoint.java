package com.jfeat.am.module.product.api.crud;

import com.jfeat.crud.base.tips.SuccessTip;
import com.jfeat.crud.base.tips.Tip;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.jfeat.am.module.product.services.domain.service.SpecificationService;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.Resource;


/**
 * <p>
 * WMS 产品规格管理 API
 * </p>
 * <p>提供产品规格的查询功能，规格用于描述产品的属性（如颜色、尺寸等）</p>
 *
 * @author Code Generator
 * @since 2018-06-19
 */
@RestController
@Api(tags = "WMS-产品规格管理", description = "产品规格组管理，包括规格组的查询和分组数据")
@RequestMapping("/api/product/specifications")
public class SpecificationEndpoint   {

    @Resource
    SpecificationService specificationService;

    @GetMapping("/{id}")
    @ApiOperation(value = "获取规格组详情", notes = "根据规格组ID获取规格组的所有规格项")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "规格组不存在")
    })
    public Tip getSpecification(
            @ApiParam(value = "规格组ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(specificationService.getGroupItems(id));
    }

    @GetMapping("/groupdata")
    @ApiOperation(value = "获取规格组数据", notes = "获取所有规格组的分组数据，用于产品规格选择")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip groupData() {
        return SuccessTip.create(specificationService.groupBy());
    }

}
