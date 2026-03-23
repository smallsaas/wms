package com.jfeat.am.module.warehouse.api.crud;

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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.dao.DuplicateKeyException;
import com.jfeat.am.module.warehouse.services.domain.dao.QueryWarehouseDao;
import com.jfeat.am.module.warehouse.services.domain.service.WarehouseService;
import com.jfeat.am.module.warehouse.services.domain.model.WarehouseRecord;
import com.jfeat.am.module.warehouse.services.domain.model.WarehouseModel;

import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;


/**
 * <p>
 * WMS 仓库管理API
 * </p>
 * <p>提供仓库的增删改查功能，仓库是存储和管理物品的物理或虚拟位置</p>
 *
 * @author Code Generator
 * @since 2018-06-22
 */
@RestController
@Api(tags = "WMS-仓库管理", description = "仓库管理，包括仓库的创建、查询、更新和删除")
@RequestMapping("/api/wms/warehouses")
public class WarehouseEndpoint   {


    @Resource
    WarehouseService warehouseService;

    @Resource
    QueryWarehouseDao queryWarehouseDao;

    final Long DEFAULT_WAREHOUSE_ID = 1L;

    @BusinessLog(name = "Warehouse", value = "create Warehouse")
    @PostMapping
    @ApiOperation(value = "新建仓库", notes = "创建一个新的仓库，包含仓库的基本信息、地址、负责人等")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 5000, message = "仓库编号重复")
    })
    public Tip createWarehouse(
            @ApiParam(value = "仓库信息", required = true)
            @RequestBody WarehouseModel entity) {

        Integer affected = 0;
        try {
            affected = warehouseService.createMaster(entity, null, null, null);

        } catch (DuplicateKeyException e) {
            throw new BusinessException(5000,"仓库编号重复");
        }

        return SuccessTip.create(affected);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取仓库详情", notes = "根据仓库ID获取仓库的详细信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "仓库不存在")
    })
    public Tip getWarehouse(
            @ApiParam(value = "仓库ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(warehouseService.retrieveMaster(id, null, null, null).toJSONObject());
    }

    @BusinessLog(name = "Warehouse", value = "update Warehouse")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新仓库", notes = "根据仓库ID更新仓库信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "仓库不存在")
    })
    public Tip updateWarehouse(
            @ApiParam(value = "仓库ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "仓库信息", required = true)
            @RequestBody WarehouseModel entity) {
        entity.setId(id);
        return SuccessTip.create(warehouseService.updateMaster(entity, null, null, null));
    }

    @BusinessLog(name = "Warehouse", value = "delete Warehouse")
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除仓库", notes = "根据仓库ID删除仓库。注意：默认仓库(ID=1)无法删除")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 404, message = "仓库不存在"),
        @ApiResponse(code = 5100, message = "无法删除默认仓库")
    })
    public Tip deleteWarehouse(
            @ApiParam(value = "仓库ID", required = true, example = "1")
            @PathVariable Long id) {

        if (id.equals(DEFAULT_WAREHOUSE_ID)) {
            throw new BusinessException(5100, "无法删除\"默认仓库\"");
        }
        return SuccessTip.create(warehouseService.deleteMaster(id));
    }

    @GetMapping
    @ApiOperation(value = "仓库列表查询", notes = "分页查询仓库列表，支持条件筛选和排序")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip queryWarehouses(Page<WarehouseRecord> page,
                               @ApiParam(value = "页码", example = "1")
                               @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                               @ApiParam(value = "每页数量", example = "10")
                               @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                               @ApiParam(value = "仓库ID")
                               @RequestParam(name = "id", required = false) Long id,
                               @ApiParam(value = "仓库ID（筛选）")
                               @RequestParam(name = "warehouseId", required = false) Long warehouseId,
                               @ApiParam(value = "仓库代码")
                               @RequestParam(name = "warehouseCode", required = false) String warehouseCode,
                               @ApiParam(value = "仓库名称")
                               @RequestParam(name = "warehouseName", required = false) String warehouseName,
                               @ApiParam(value = "仓库省市区")
                               @RequestParam(name = "warehousePCD", required = false) String warehousePCD,
                               @ApiParam(value = "仓库地址")
                               @RequestParam(name = "warehouseAddress", required = false) String warehouseAddress,
                               @ApiParam(value = "仓库负责人ID")
                               @RequestParam(name = "warehouseCharger", required = false) Long warehouseCharger,
                               @ApiParam(value = "排序字段", example = "createTime")
                               @RequestParam(name = "orderBy", required = false) String orderBy,
                               @ApiParam(value = "排序方式", example = "ASC", allowableValues = "ASC,DESC")
                               @RequestParam(name = "sort", required = false) String sort,
                               @ApiParam(value = "是否查询所有（已弃用）")
                               @RequestParam(name = "all", required = false) boolean all) {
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

        WarehouseRecord record = new WarehouseRecord();
        record.setId(id);
        record.setWarehouseCode(warehouseCode);
        record.setWarehouseName(warehouseName);
        record.setWarehousePCD(warehousePCD);
        record.setWarehouseAddress(warehouseAddress);
        record.setWarehouseCharger(warehouseCharger);

        Tip resultTip;
        if(all == true) {
            throw new BusinessException(BusinessCode.BadRequest, "do not support all parameter!");
            //resultTip = SuccessTip.create(warehouseService.retrieveMasterList());
        } else {
            resultTip = SuccessTip.create(page);
        }
        page.setRecords(queryWarehouseDao.findWarehousePage(page, warehouseId, record, orderBy));

        return resultTip;
    }




}
