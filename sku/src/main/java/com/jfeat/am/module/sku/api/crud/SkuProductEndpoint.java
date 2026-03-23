package com.jfeat.am.module.sku.api.crud;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jfeat.am.module.sku.services.domain.dao.QuerySkuProductDao;
import com.jfeat.am.module.sku.services.domain.model.CreateSkuProductModel;
import com.jfeat.am.module.sku.services.domain.model.SkuProductRecord;
import com.jfeat.am.module.sku.services.domain.service.SkuProductService;
import com.jfeat.crud.base.annotation.BusinessLog;
import com.jfeat.crud.base.exception.BusinessCode;
import com.jfeat.crud.base.exception.BusinessException;
import com.jfeat.crud.base.request.Ids;
import com.jfeat.crud.base.tips.SuccessTip;
import com.jfeat.crud.base.tips.Tip;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;


/**
 * <p>
 * WMS SKU 管理API
 * </p>
 * <p>提供 SKU（库存量单位）的增删改查功能，SKU 是产品库存管理的最小单位</p>
 *
 * @author Code Generator
 * @since 2018-07-18
 */
@RestController
@Api(tags = "WMS-SKU管理", description = "SKU管理，包括SKU的创建、查询、更新和删除，支持多维度规格组合")
@RequestMapping("/api/wms/skus")
public class SkuProductEndpoint   {


    @Resource
    SkuProductService skuProductService;

    @Resource
    QuerySkuProductDao querySkuProductDao;

    @BusinessLog(name = "SkuProduct", value = "create SkuProduct")
    @ApiOperation(value = "新建SKU", notes = "创建一个新的SKU，可同时创建关联的产品信息。SKU是具体规格的产品，如红色-L码的T恤")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 409, message = "SKU代码已存在")
    })
    @PostMapping
    public Tip createSkuProduct(
            @ApiParam(value = "SKU产品信息", required = true)
            @RequestBody CreateSkuProductModel model) {

        Integer affected = 0;
        try {
            affected = skuProductService.createSku(model);

        } catch (DuplicateKeyException e) {
            throw new BusinessException(BusinessCode.DuplicateKey);
        }

        return SuccessTip.create(affected);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取SKU详情", notes = "根据SKU ID获取SKU的完整信息，包括规格、价格、库存等")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "SKU不存在")
    })
    public Tip getSkuProduct(
            @ApiParam(value = "SKU ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(skuProductService.skuTotalDetails(id));
    }

    @BusinessLog(name = "SkuProduct", value = "update SkuProduct")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新SKU", notes = "根据SKU ID更新SKU信息，可同时更新关联的产品信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "SKU不存在")
    })
    public Tip updateSkuProduct(
            @ApiParam(value = "SKU ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "SKU产品信息", required = true)
            @RequestBody CreateSkuProductModel entity) {
        return SuccessTip.create(skuProductService.updateSkuMaster(id,entity));
    }

    @BusinessLog(name = "SkuProduct", value = "delete SkuProduct")
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除SKU", notes = "根据SKU ID删除单个SKU")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 404, message = "SKU不存在")
    })
    public Tip deleteSkuProduct(
            @ApiParam(value = "SKU ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(skuProductService.deleteSku(id));
    }

    @BusinessLog(name = "SkuProduct", value = "delete SkuProduct")
    @PostMapping("/bulk/delete")
    @ApiOperation(value = "批量删除SKU", notes = "根据SKU ID列表批量删除多个SKU")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 400, message = "参数错误")
    })
    public Tip deleteSkus(
            @ApiParam(value = "SKU ID列表", required = true)
            @RequestBody Ids ids) {
        return SuccessTip.create(skuProductService.bulkDeleteSku(ids));
    }

    @GetMapping
    @ApiOperation(value = "SKU列表查询", notes = "分页查询SKU列表，支持多条件筛选、搜索和排序")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip querySkuProducts(Page<SkuProductRecord> page,
                                @ApiParam(value = "页码", example = "1")
                                @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                @ApiParam(value = "每页数量", example = "10")
                                @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                @ApiParam(value = "SKU ID")
                                @RequestParam(name = "id", required = false) Long id,
                                @ApiParam(value = "产品ID")
                                @RequestParam(name = "productId", required = false) Long productId,
                                @ApiParam(value = "SKU代码")
                                @RequestParam(name = "skuCode", required = false) String skuCode,
                                @ApiParam(value = "SKU名称")
                                @RequestParam(name = "skuName", required = false) String skuName,
                                @ApiParam(value = "状态")
                                @RequestParam(name = "status", required = false) String status,
                                @ApiParam(value = "排序值")
                                @RequestParam(name = "sortValue", required = false) Integer sortValue,
                                @ApiParam(value = "搜索关键词")
                                @RequestParam(name = "searchKeyWord", required = false) String searchKeyWord,
                                @ApiParam(value = "条形码")
                                @RequestParam(name = "barCode", required = false) String barCode,
                                @ApiParam(value = "SKU描述")
                                @RequestParam(name = "description", required = false) String description,
                                @ApiParam(value = "SKU价格")
                                @RequestParam(name = "skuPrice", required = false) BigDecimal skuPrice,
                                @ApiParam(value = "调整成本价")
                                @RequestParam(name = "readjustCostPrice", required = false) BigDecimal readjustCostPrice,
                                @ApiParam(value = "建议价格")
                                @RequestParam(name = "suggestedPrice", required = false) BigDecimal suggestedPrice,
                                @ApiParam(value = "成本价格")
                                @RequestParam(name = "costPrice", required = false) BigDecimal costPrice,
                                @ApiParam(value = "库存成本")
                                @RequestParam(name = "stockCost", required = false) BigDecimal stockCost,
                                @ApiParam(value = "创建时间")
                                @RequestParam(name = "createTime", required = false) Date createTime,
                                @ApiParam(value = "更新时间")
                                @RequestParam(name = "updateTime", required = false) Date updateTime,
                                @ApiParam(value = "扩展字段1")
                                @RequestParam(name = "field1", required = false) String field1,
                                @ApiParam(value = "扩展字段2")
                                @RequestParam(name = "field2", required = false) String field2,
                                @ApiParam(value = "扩展字段3")
                                @RequestParam(name = "field3", required = false) String field3,
                                @ApiParam(value = "标签名称（筛选）")
                                @RequestParam(name = "tagName", required = false) String tagName,
                                @ApiParam(value = "规格名称（筛选）")
                                @RequestParam(name = "specName", required = false) String specName,
                                @ApiParam(value = "综合搜索")
                                @RequestParam(name = "search", required = false) String search,
                                @ApiParam(value = "分类名称（筛选）")
                                @RequestParam(name = "categoryName", required = false) String categoryName,
                                @ApiParam(value = "仓库名称（筛选）")
                                @RequestParam(name = "warehouseName", required = false) String warehouseName,
                                @ApiParam(value = "仓库ID（筛选）")
                                @RequestParam(name = "warehouseId", required = false) Long warehouseId,
                                @ApiParam(value = "排序字段", example = "createTime")
                                @RequestParam(name = "orderBy", required = false) String orderBy,
                                @ApiParam(value = "排序方式", example = "ASC", allowableValues = "ASC,DESC")
                                @RequestParam(name = "sort", required = false) String sort) {
        if (orderBy != null && orderBy.length() > 0) {
            if (sort != null && sort.length() > 0) {
                String pattern = "(ASC|DESC|asc|desc)";
                if (!sort.matches(pattern)) {
                    throw new BusinessException(BusinessCode.BadRequest.getCode(), "sort must be ASC or DESC");//此处异常类型根据实际情况而定
                }
            } else {
                sort = "ASC";
            }
            orderBy = "`" + orderBy + "`" + " " + sort;
        }
        page.setCurrent(pageNum);
        page.setSize(pageSize);

        SkuProductRecord record = new SkuProductRecord();
        record.setId(id);
        record.setProductId(productId);
        record.setSkuCode(skuCode);
        record.setSkuName(skuName);
        record.setStatus(status);
        record.setSortValue(sortValue);
        record.setSearchKeyWord(searchKeyWord);
        record.setBarCode(barCode);
        record.setDescription(description);
        record.setSkuPrice(skuPrice);
        record.setReadjustCostPrice(readjustCostPrice);
        record.setSuggestedPrice(suggestedPrice);
        record.setCostPrice(costPrice);
        record.setStockCost(stockCost);
        record.setCreateTime(createTime);
        record.setUpdateTime(updateTime);
        record.setField1(field1);
        record.setField2(field2);
        record.setField3(field3);

        page.setRecords(querySkuProductDao.findSkuProductPage(page, record, orderBy,tagName,specName,categoryName,warehouseName,warehouseId,search));

        return SuccessTip.create(page);
    }


}
