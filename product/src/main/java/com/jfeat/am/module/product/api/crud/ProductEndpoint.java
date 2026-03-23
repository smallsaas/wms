package com.jfeat.am.module.product.api.crud;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jfeat.am.module.product.services.domain.model.ProductModel;
import com.jfeat.am.module.product.services.domain.service.ProductCategoryService;
import com.jfeat.crud.base.annotation.BusinessLog;
import com.jfeat.crud.base.exception.BusinessCode;
import com.jfeat.crud.base.exception.BusinessException;
import com.jfeat.crud.base.tips.SuccessTip;
import com.jfeat.crud.base.tips.Tip;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.dao.DuplicateKeyException;
import com.jfeat.am.module.product.services.domain.dao.QueryProductDao;
import java.math.BigDecimal;
import com.jfeat.am.module.product.services.domain.service.ProductService;
import com.jfeat.am.module.product.services.domain.model.ProductRecord;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.Resource;
import java.util.Date;


/**
 * <p>
 * WMS 产品管理 API
 * </p>
 * <p>提供产品的增删改查功能，包括产品基本信息、价格、库存等管理</p>
 *
 * @author Code Generator
 * @since 2018-06-19
 */
@RestController
@Api(tags = "WMS-产品管理", description = "产品基础信息管理，包括产品的创建、查询、更新和删除")
@RequestMapping("/api/product/products")
public class ProductEndpoint   {


    @Resource
    ProductService productService;
    @Resource
    ProductCategoryService productCategoryService;

    @Resource
    QueryProductDao queryProductDao;

    @BusinessLog(name = "Product", value = "create Product")
    @PostMapping
    @ApiOperation(value = "新建产品", notes = "创建一个新的产品，包含产品的基本信息、价格、规格等")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 409, message = "产品代码已存在")
    })
    public Tip createProduct(
            @ApiParam(value = "产品信息", required = true)
            @RequestBody ProductModel entity) {

        Integer affected = 0;
        try {
            affected = productService.createMaster(entity,null,null,null);

        } catch (DuplicateKeyException e) {
            throw new BusinessException(BusinessCode.DuplicateKey);
        }

        return SuccessTip.create(affected);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取产品详情", notes = "根据产品ID获取产品的完整信息，包括规格、价格、库存等")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "产品不存在")
    })
    public Tip getProduct(
            @ApiParam(value = "产品ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(productService.productDetails(id));
    }

    @BusinessLog(name = "Product", value = "update Product")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新产品", notes = "根据产品ID更新产品信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "产品不存在")
    })
    public Tip updateProduct(
            @ApiParam(value = "产品ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "产品信息", required = true)
            @RequestBody ProductModel entity) {
        entity.setId(id);
        entity.setUpdateTime(new Date());
        return SuccessTip.create(productService.updateMaster(entity, null, null, null));
    }

    @BusinessLog(name = "Product", value = "delete Product")
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除产品", notes = "根据产品ID删除产品")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 404, message = "产品不存在")
    })
    public Tip deleteProduct(
            @ApiParam(value = "产品ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(productService.deleteMaster(id,null));
    }

    @GetMapping
    @ApiOperation(value = "产品列表查询", notes = "分页查询产品列表，支持多条件筛选和排序")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip queryProducts(Page<ProductRecord> page,
                             @ApiParam(value = "页码", example = "1")
                             @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                             @ApiParam(value = "每页数量", example = "10")
                             @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                             @ApiParam(value = "产品ID")
                             @RequestParam(name = "id", required = false) Long id,
                             @ApiParam(value = "产品分类ID")
                             @RequestParam(name = "productCategoryId", required = false) Long productCategoryId,
                             @ApiParam(value = "产品代码")
                             @RequestParam(name = "productCode", required = false) String productCode,
                             @ApiParam(value = "产品名称")
                             @RequestParam(name = "name", required = false) String name,
                             @ApiParam(value = "英文名称")
                             @RequestParam(name = "englishName", required = false) String englishName,
                             @ApiParam(value = "重量")
                             @RequestParam(name = "weight", required = false) String weight,
                             @ApiParam(value = "调整成本价")
                             @RequestParam(name = "readjustCostPrice", required = false) BigDecimal readjustCostPrice,
                             @ApiParam(value = "产品规格")
                             @RequestParam(name = "productStandard", required = false) String productStandard,
                             @ApiParam(value = "销售价格")
                             @RequestParam(name = "price", required = false) BigDecimal price,
                             @ApiParam(value = "建议价格")
                             @RequestParam(name = "suggestedPrice", required = false) BigDecimal suggestedPrice,
                             @ApiParam(value = "成本价格")
                             @RequestParam(name = "costPrice", required = false) BigDecimal costPrice,
                             @ApiParam(value = "规格说明")
                             @RequestParam(name = "specification", required = false) String specification,
                             @ApiParam(value = "库存数量")
                             @RequestParam(name = "quantities", required = false) Integer quantities,
                             @ApiParam(value = "库存成本")
                             @RequestParam(name = "stockCost", required = false) BigDecimal stockCost,
                             @ApiParam(value = "采购提前期")
                             @RequestParam(name = "purchaseAdvance", required = false) Integer purchaseAdvance,
                             @ApiParam(value = "状态")
                             @RequestParam(name = "status", required = false) String status,
                             @ApiParam(value = "排序值")
                             @RequestParam(name = "sortValue", required = false) Integer sortValue,
                             @ApiParam(value = "搜索关键词")
                             @RequestParam(name = "searchKeyWord", required = false) String searchKeyWord,
                             @ApiParam(value = "条形码")
                             @RequestParam(name = "barCode", required = false) String barCode,
                             @ApiParam(value = "创建时间")
                             @RequestParam(name = "createTime", required = false) Date createTime,
                             @ApiParam(value = "更新时间")
                             @RequestParam(name = "updateTime", required = false) Date updateTime,
                             @ApiParam(value = "产品描述")
                             @RequestParam(name = "description", required = false) String description,
                             @ApiParam(value = "扩展字段1")
                             @RequestParam(name = "field1", required = false) String field1,
                             @ApiParam(value = "体积")
                             @RequestParam(name = "volume", required = false) String volume,
                             @ApiParam(value = "规格")
                             @RequestParam(name = "spec", required = false) String spec,
                             @ApiParam(value = "扩展字段4")
                             @RequestParam(name = "field4", required = false) String field4,
                             @ApiParam(value = "扩展字段5")
                             @RequestParam(name = "field5", required = false) String field5,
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

        ProductRecord record = new ProductRecord();
        record.setId(id);
        record.setProductCategoryId(productCategoryId);
        record.setProductCode(productCode);
        record.setName(name);
        record.setEnglishName(englishName);
        record.setWeight(weight);
        record.setReadjustCostPrice(readjustCostPrice);
        record.setProductStandard(productStandard);
        record.setPrice(price);
        record.setSuggestedPrice(suggestedPrice);
        record.setCostPrice(costPrice);
        record.setSpecification(specification);
        record.setQuantities(quantities);
        record.setStockCost(stockCost);
        record.setPurchaseAdvance(purchaseAdvance);
        record.setStatus(status);
        record.setSortValue(sortValue);
        record.setSearchKeyWord(searchKeyWord);
        record.setBarCode(barCode);
        record.setCreateTime(createTime);
        record.setUpdateTime(updateTime);
        record.setDescription(description);
        record.setField1(field1);
        record.setVolume(volume);
        record.setSpec(spec);
        record.setField4(field4);
        record.setField5(field5);

        page.setRecords(queryProductDao.findProductPage(page, record, orderBy));

        return SuccessTip.create(page);
    }


}
