package com.jfeat.am.module.product.api.crud;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jfeat.am.module.product.services.domain.model.ProductCategoryModel;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;

import com.jfeat.am.module.product.services.domain.service.ProductCategoryService;
import com.jfeat.am.module.product.services.persistence.model.ProductCategory;


import jakarta.annotation.Resource;


/**
 * <p>
 * WMS 产品分类管理 API
 * </p>
 * <p>提供产品分类的增删改查功能，支持树形结构管理</p>
 *
 * @author Code Generator
 * @since 2018-06-19
 */
@RestController
@Api(tags = "WMS-产品分类管理", description = "产品分类管理，支持树形结构，包括根分类和子分类的创建、查询、更新和删除")
@RequestMapping("/api/product/categories")
public class ProductCategoryEndpoint   {


    @Resource
    ProductCategoryService productCategoryService;

    @BusinessLog(name = "ProductCategory", value = "create ProductCategory")
    @PostMapping
    @ApiOperation(value = "新建产品分类（根目录）", notes = "创建一个根级别的产品分类")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 409, message = "分类名称已存在")
    })
    public Tip createProductCategory(
            @ApiParam(value = "产品分类信息", required = true)
            @RequestBody ProductCategory entity) {

        Integer affected = 0;
        try {
            affected = productCategoryService.createMaster(entity);

        } catch (DuplicateKeyException e) {
            throw new BusinessException(BusinessCode.DuplicateKey);
        }

        return SuccessTip.create(affected);
    }

    @BusinessLog(name = "ProductCategory", value = "create ProductCategory")
    @PostMapping("/{pid}/children")
    @ApiOperation(value = "新建子分类", notes = "在指定父分类下创建多个子分类")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 404, message = "父分类不存在")
    })
    public Tip createProductCategories(
            @ApiParam(value = "父分类ID", required = true, example = "1")
            @PathVariable Long pid,
            @ApiParam(value = "子分类信息", required = true)
            @RequestBody ProductCategoryModel entity) {

        return SuccessTip.create(productCategoryService.createChildren(pid, entity));
    }


    @ApiOperation(value = "查询产品分类", notes = "分页查询产品分类列表，支持按名称搜索和分组查询")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    @GetMapping()
    public Tip findAll(
            Page<ProductCategory> page,
            @ApiParam(value = "页码", example = "1")
            @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10")
            @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
            @ApiParam(value = "是否分组返回（树形结构）", example = "false")
            @RequestParam(required = false, defaultValue = "false") Boolean grouping,
            @ApiParam(value = "分类名称（模糊搜索）")
            @RequestParam(name = "categoryName",required = false)String categoryName) {
        if (grouping) {
            return SuccessTip.create(productCategoryService.findAllGrouping());
        }
        if (categoryName!=null && categoryName.length()>0){
            page.setCurrent(pageNum);
            page.setSize(pageSize);
            page.setRecords(productCategoryService.queryByName(page,categoryName).getRecords());
            return SuccessTip.create(page);
        }

        page.setCurrent(pageNum);
        page.setSize(pageSize);
        page.setRecords(productCategoryService.categories(page).getRecords());
        return SuccessTip.create(page);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取产品分类详情", notes = "根据分类ID获取产品分类的详细信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "分类不存在")
    })
    public Tip getProductCategory(
            @ApiParam(value = "分类ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(productCategoryService.retrieveMaster(id));
    }

    @BusinessLog(name = "ProductCategory", value = "update ProductCategory")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新产品分类", notes = "根据分类ID更新产品分类信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "分类不存在")
    })
    public Tip updateProductCategory(
            @ApiParam(value = "分类ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "产品分类信息", required = true)
            @RequestBody ProductCategory entity) {
        entity.setId(id);
        return SuccessTip.create(productCategoryService.updateMaster(entity));
    }

    @BusinessLog(name = "ProductCategory", value = "delete ProductCategory")
    @DeleteMapping("/{id}")
    @Deprecated
    @ApiOperation(value = "删除产品分类", notes = "根据分类ID删除产品分类（已废弃，请谨慎使用）")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 404, message = "分类不存在"),
        @ApiResponse(code = 409, message = "分类下存在子分类或产品，无法删除")
    })
    public Tip deleteSkuUnit(
            @ApiParam(value = "分类ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(productCategoryService.deleteMaster(id));
    }




}
