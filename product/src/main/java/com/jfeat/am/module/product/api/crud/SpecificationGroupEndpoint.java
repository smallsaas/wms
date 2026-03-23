package com.jfeat.am.module.product.api.crud;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import com.jfeat.am.module.product.services.domain.dao.QuerySpecificationGroupDao;
import com.jfeat.am.module.product.services.domain.service.SpecificationGroupService;
import com.jfeat.am.module.product.services.domain.model.SpecificationGroupRecord;
import com.jfeat.am.module.product.services.persistence.model.SpecificationGroup;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.Resource;

/**
 * <p>
 * WMS 规格组管理 API
 * </p>
 * <p>提供产品规格组的增删改查功能，规格组用于组织产品的规格项（如颜色组、尺寸组等）</p>
 *
 * @author Code Generator
 * @since 2018-06-19
 */
@RestController
@Api(tags = "WMS-规格组管理", description = "产品规格组管理，包括规格组的创建、查询、更新和删除")
@RequestMapping("/api/product/specificationGroups")
public class SpecificationGroupEndpoint   {


    @Resource
    SpecificationGroupService specificationGroupService;

    @Resource
    QuerySpecificationGroupDao querySpecificationGroupDao;

    @BusinessLog(name = "SpecificationGroup", value = "create SpecificationGroup")
    @PostMapping
    @ApiOperation(value = "新建规格组", notes = "创建一个新的产品规格组，如颜色组、尺寸组等")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 409, message = "规格组名称已存在")
    })
    public Tip createSpecificationGroup(
            @ApiParam(value = "规格组信息", required = true)
            @RequestBody SpecificationGroup entity) {

        Integer affected = 0;
        try {
            affected = specificationGroupService.createGroup(entity);

        } catch (DuplicateKeyException e) {
            throw new BusinessException(BusinessCode.DuplicateKey);
        }

        return SuccessTip.create(affected);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取规格组详情", notes = "根据规格组ID获取规格组及其子项的详细信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "规格组不存在")
    })
    public Tip getSpecificationGroup(
            @ApiParam(value = "规格组ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(specificationGroupService.getGroupChildren(id));
    }

    @BusinessLog(name = "SpecificationGroup", value = "update SpecificationGroup")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新规格组", notes = "根据规格组ID更新规格组信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "规格组不存在")
    })
    public Tip updateSpecificationGroup(
            @ApiParam(value = "规格组ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "规格组信息", required = true)
            @RequestBody SpecificationGroup entity) {
        entity.setId(id);
        return SuccessTip.create(specificationGroupService.updateGroup(entity));
    }

    @BusinessLog(name = "SpecificationGroup", value = "delete SpecificationGroup")
        @DeleteMapping("/{id}")
        @ApiOperation(value = "删除规格组", notes = "根据规格组ID删除规格组及其所有子项")
        @ApiResponses({
            @ApiResponse(code = 200, message = "删除成功"),
            @ApiResponse(code = 404, message = "规格组不存在"),
            @ApiResponse(code = 409, message = "规格组正在使用中，无法删除")
        })
        public Tip deleteSpecificationGroup(
                @ApiParam(value = "规格组ID", required = true, example = "1")
                @PathVariable Long id) {
            return SuccessTip.create(specificationGroupService.deleteGroup(id));
        }

        @GetMapping
        @ApiOperation(value = "规格组列表查询", notes = "分页查询规格组列表，支持条件筛选和排序")
        @ApiResponses({
            @ApiResponse(code = 200, message = "查询成功")
        })
        public Tip querySpecificationGroups(Page<SpecificationGroupRecord> page,
                                            @ApiParam(value = "页码", example = "1")
                                            @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                            @ApiParam(value = "每页数量", example = "10")
                                            @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                            @ApiParam(value = "规格组ID")
                                            @RequestParam(name = "id", required = false) Long id,
                                            @ApiParam(value = "规格组名称")
                                            @RequestParam(name = "groupName", required = false) String groupName,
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

        SpecificationGroupRecord record = new SpecificationGroupRecord();
        record.setId(id);
        record.setGroupName(groupName);

        page.setRecords(querySpecificationGroupDao.findSpecificationGroupPage(page, record, orderBy));

        return SuccessTip.create(page);
    }


}
