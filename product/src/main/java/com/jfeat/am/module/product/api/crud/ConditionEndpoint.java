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
import com.jfeat.am.module.product.services.domain.dao.QueryConditionDao;
import com.jfeat.am.module.product.services.domain.service.ConditionService;
import com.jfeat.am.module.product.services.domain.model.ConditionRecord;
import com.jfeat.am.module.product.services.persistence.model.Condition;

import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;


/**
 * <p>
 * WMS 产品状况管理 API
 * </p>
 * <p>提供产品状况（如新旧程度、质量等级等）的增删改查功能</p>
 *
 * @author Code Generator
 * @since 2018-06-19
 */
@RestController
@Api(tags = "WMS-产品状况管理", description = "产品状况管理，包括产品状况属性的创建、查询、更新和删除")
@RequestMapping("/api/product/conditions")
public class ConditionEndpoint   {



    @Resource
    ConditionService conditionService;

    @Resource
    QueryConditionDao queryConditionDao;

    @BusinessLog(name = "Condition", value = "create Condition")
    @PostMapping
    @ApiOperation(value = "新建产品状况", notes = "创建一个新的产品状况属性，如全新、九成新、二手等")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 409, message = "状况名称已存在")
    })
    public Tip createCondition(
            @ApiParam(value = "产品状况信息", required = true)
            @RequestBody Condition entity) {

        Integer affected = 0;
        try{
                    affected = conditionService.createMaster(entity);

        }catch (DuplicateKeyException e){
            throw new BusinessException(BusinessCode.DuplicateKey);
        }

        return SuccessTip.create(affected);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取产品状况详情", notes = "根据状况ID获取产品状况的详细信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "状况不存在")
    })
    public Tip getCondition(
            @ApiParam(value = "状况ID", required = true, example = "1")
            @PathVariable Long id) {
            return SuccessTip.create(conditionService.retrieveMaster(id));
        }

    @BusinessLog(name = "Condition", value = "update Condition")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新产品状况", notes = "根据状况ID更新产品状况信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "状况不存在")
    })
    public Tip updateCondition(
            @ApiParam(value = "状况ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "产品状况信息", required = true)
            @RequestBody Condition entity) {
        entity.setId(id);
                    return SuccessTip.create(conditionService.updateMaster(entity));
            }

    @BusinessLog(name = "Condition", value = "delete Condition")
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除产品状况", notes = "根据状况ID删除产品状况")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 404, message = "状况不存在"),
        @ApiResponse(code = 409, message = "状况正在使用中，无法删除")
    })
    public Tip deleteCondition(
            @ApiParam(value = "状况ID", required = true, example = "1")
            @PathVariable Long id) {
            return SuccessTip.create(conditionService.deleteMaster(id));
        }

    @GetMapping
    @ApiOperation(value = "产品状况列表查询", notes = "分页查询产品状况列表，支持条件筛选和排序")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip queryConditions(Page<ConditionRecord> page,
                               @ApiParam(value = "页码", example = "1")
                               @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                               @ApiParam(value = "每页数量", example = "10")
                               @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                               @ApiParam(value = "状况ID")
                               @RequestParam(name = "id", required = false) Long id,
                               @ApiParam(value = "状况名称")
                               @RequestParam(name = "conditionName", required = false) String conditionName,
                               @ApiParam(value = "父级ID（用于树形结构）")
                               @RequestParam(name = "pid", required = false) Long pid,
                               @ApiParam(value = "状况描述")
                               @RequestParam(name = "conditionDescription", required = false) String conditionDescription,
                               @ApiParam(value = "排序字段", example = "createTime")
                               @RequestParam(name = "orderBy",required = false) String  orderBy,
                               @ApiParam(value = "排序方式", example = "ASC", allowableValues = "ASC,DESC")
                               @RequestParam(name = "sort" ,required = false )  String sort) {
            if(orderBy!=null&&orderBy.length()>0){
            if(sort!=null&&sort.length()>0){
                String pattern = "(ASC|DESC|asc|desc)";
                if(!sort.matches(pattern)){
                    throw new BusinessException(BusinessCode.BadRequest.getCode(), "sort must be ASC or DESC");//此处异常类型根据实际情况而定
                }
            }else{
                sort = "ASC";
            }
            orderBy = "`"+orderBy+"`" +" "+sort;
        }
        page.setCurrent(pageNum);
        page.setSize(pageSize);

        ConditionRecord record = new ConditionRecord();
                record.setId(id);
                    record.setConditionName(conditionName);
                record.setPid(pid);
                    record.setConditionDescription(conditionDescription);

        page.setRecords(queryConditionDao.findConditionPage(page, record, orderBy));

        return SuccessTip.create(page);
    }


}
