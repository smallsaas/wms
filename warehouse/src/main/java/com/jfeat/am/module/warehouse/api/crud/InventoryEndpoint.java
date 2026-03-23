package com.jfeat.am.module.warehouse.api.crud;

import com.jfeat.am.module.warehouse.services.domain.model.SkuStorageDetails;
import com.jfeat.crud.base.annotation.BusinessLog;
import com.jfeat.crud.base.exception.BusinessCode;
import com.jfeat.crud.base.exception.BusinessException;
import com.jfeat.crud.base.tips.ErrorTip;
import com.jfeat.crud.base.tips.SuccessTip;
import com.jfeat.crud.base.tips.Tip;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.format.annotation.DateTimeFormat;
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
import com.jfeat.am.module.warehouse.services.domain.dao.QueryInventoryDao;

import com.jfeat.am.module.warehouse.services.domain.service.InventoryService;
import com.jfeat.am.module.warehouse.services.domain.model.InventoryRecord;
import com.jfeat.am.module.warehouse.services.domain.model.InventoryModel;

import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.Date;


/**
 * <p>
 * WMS 库存管理API
 * </p>
 * <p>提供库存的增删改查功能，包括库存盘点、出入库记录查询等</p>
 *
 * @author Code Generator
 * @since 2018-06-23
 */
@RestController
@Api(tags = "WMS-库存管理", description = "库存管理，包括库存的创建、查询、更新和删除，以及出入库记录查询")
@RequestMapping("/api/wms/inventories")
public class InventoryEndpoint   {


    @Resource
    InventoryService inventoryService;

    @Resource
    QueryInventoryDao queryInventoryDao;


    @GetMapping("/skus/{id}")
    @ApiOperation(value = "SKU出入库详情", notes = "查询指定SKU在仓库中的出入库明细记录")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "SKU不存在")
    })
    public Tip skuStorageDetails(Page<SkuStorageDetails> page,
                                 @ApiParam(value = "页码", example = "1")
                                 @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                 @ApiParam(value = "每页数量", example = "10")
                                 @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                 @ApiParam(value = "仓库名称（筛选）")
                                 @RequestParam(name = "warehouseName", required = false) String warehouseName,
                                 @ApiParam(value = "SKU ID", required = true, example = "1")
                                 @PathVariable Long id,
                                 @ApiParam(value = "交易时间范围（格式：yyyy-MM-dd）")
                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date[] transactionTime,
                                 @ApiParam(value = "交易类型（入库/出库/调拨等）")
                                 @RequestParam(name = "transactionType", required = false) String transactionType,
                                 @ApiParam(value = "交易单号")
                                 @RequestParam(name = "transactionCode", required = false) String transactionCode) {

        Date startTime = (transactionTime!=null && transactionTime.length == 2)? transactionTime [0] : null;
        Date endTime = (transactionTime!=null && transactionTime.length == 2)? transactionTime [1] : null;

        page.setCurrent(pageNum);
        page.setSize(pageSize);
        page.setRecords(queryInventoryDao.skuStorageDetails(page, id, warehouseName,transactionType,startTime,endTime,transactionCode));
        return SuccessTip.create(page);
    }

    @GetMapping("/skus/in/{id}")
    @ApiOperation(value = "SKU入库详情", notes = "查询指定SKU在仓库中的入库明细记录")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip skuStorageInDetails(Page<SkuStorageDetails> page,
                                 @ApiParam(value = "页码", example = "1")
                                 @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                 @ApiParam(value = "每页数量", example = "10")
                                 @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                 @ApiParam(value = "仓库名称（筛选）")
                                 @RequestParam(name = "warehouseName", required = false) String warehouseName,
                                 @ApiParam(value = "SKU ID", required = true, example = "1")
                                 @PathVariable Long id) {
        page.setCurrent(pageNum);
        page.setSize(pageSize);
        page.setRecords(queryInventoryDao.skuStorageInDetails(page, id, warehouseName));
        return SuccessTip.create(page);
    }

    @GetMapping("/skus/out/{id}")
    @ApiOperation(value = "SKU出库详情", notes = "查询指定SKU在仓库中的出库明细记录")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip skuStorageOutDetails(Page<SkuStorageDetails> page,
                                 @ApiParam(value = "页码", example = "1")
                                 @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                 @ApiParam(value = "每页数量", example = "10")
                                 @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                 @ApiParam(value = "仓库名称（筛选）")
                                 @RequestParam(name = "warehouseName", required = false) String warehouseName,
                                 @ApiParam(value = "SKU ID", required = true, example = "1")
                                 @PathVariable Long id) {
        page.setCurrent(pageNum);
        page.setSize(pageSize);
        page.setRecords(queryInventoryDao.skuStorageOutDetails(page, id, warehouseName));
        return SuccessTip.create(page);
    }


    @BusinessLog(name = "Inventory", value = "create Inventory")
    @PostMapping
    @ApiOperation(value = "新建库存盘点", notes = "创建一个新的库存盘点记录，记录仓库中SKU的实际库存量")
    @ApiResponses({
        @ApiResponse(code = 200, message = "创建成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 409, message = "仓库中已存在该SKU的库存记录")
    })
    public Tip createInventory(
            @ApiParam(value = "库存盘点信息", required = true)
            @RequestBody InventoryModel entity) {

        Integer affected = 0;
        try {
            Integer count = inventoryService.getInventoryCount(entity.getWarehouseId(), entity.getSkuId());
            if(count == 0){
                affected += inventoryService.createMaster(entity);
            }else{
                return ErrorTip.create(BusinessCode.DuplicateKey, "仓库已存在此商品, 请重新选择");
            }

        } catch (DuplicateKeyException e) {
            throw new BusinessException(BusinessCode.DuplicateKey);
        }

        return SuccessTip.create(affected);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取库存盘点详情", notes = "根据库存ID获取库存盘点的详细信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功"),
        @ApiResponse(code = 404, message = "库存记录不存在")
    })
    public Tip getInventory(
            @ApiParam(value = "库存ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(inventoryService.retrieveMaster(id));
    }

    @BusinessLog(name = "Inventory", value = "update Inventory")
    @PutMapping("/{id}")
    @ApiOperation(value = "更新库存盘点", notes = "根据库存ID更新库存盘点信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "更新成功"),
        @ApiResponse(code = 400, message = "参数错误"),
        @ApiResponse(code = 404, message = "库存记录不存在")
    })
    public Tip updateInventory(
            @ApiParam(value = "库存ID", required = true, example = "1")
            @PathVariable Long id,
            @ApiParam(value = "库存盘点信息", required = true)
            @RequestBody InventoryModel entity) {
        entity.setId(id);
        return SuccessTip.create(inventoryService.updateMaster(entity));
    }

    @BusinessLog(name = "Inventory", value = "delete Inventory")
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除库存盘点", notes = "根据库存ID删除库存盘点记录")
    @ApiResponses({
        @ApiResponse(code = 200, message = "删除成功"),
        @ApiResponse(code = 404, message = "库存记录不存在")
    })
    public Tip deleteInventory(
            @ApiParam(value = "库存ID", required = true, example = "1")
            @PathVariable Long id) {
        return SuccessTip.create(inventoryService.deleteMaster(id));
    }

    @GetMapping
    @ApiOperation(value = "库存列表查询", notes = "分页查询库存列表，支持多条件筛选和排序")
    @ApiResponses({
        @ApiResponse(code = 200, message = "查询成功")
    })
    public Tip queryInventories(Page<InventoryRecord> page,
                                @ApiParam(value = "页码", example = "1")
                                @RequestParam(name = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                @ApiParam(value = "每页数量", example = "10")
                                @RequestParam(name = "pageSize", required = false, defaultValue = "10") Integer pageSize,
                                @ApiParam(value = "库存ID")
                                @RequestParam(name = "id", required = false) Long id,
                                @ApiParam(value = "仓库ID")
                                @RequestParam(name = "warehouseId", required = false) Long warehouseId,
                                @ApiParam(value = "库位ID")
                                @RequestParam(name = "slotId", required = false) Long slotId,
                                @ApiParam(value = "最大库存量")
                                @RequestParam(name = "maxInventory", required = false) Integer maxInventory,
                                @ApiParam(value = "最小库存量")
                                @RequestParam(name = "minInventory", required = false) Integer minInventory,
                                @ApiParam(value = "SKU ID")
                                @RequestParam(name = "skuId", required = false) Long skuId,
                                @ApiParam(value = "有效库存量")
                                @RequestParam(name = "validSku", required = false) Integer validSku,
                                @ApiParam(value = "预占数量")
                                @RequestParam(name = "advanceQuantities", required = false) Integer advanceQuantities,
                                @ApiParam(value = "在途数量")
                                @RequestParam(name = "transmitQuantities", required = false) Integer transmitQuantities,
                                @ApiParam(value = "仓库名称（筛选）")
                                @RequestParam(name = "warehouseName", required = false) String warehouseName,
                                @ApiParam(value = "SKU名称（筛选）")
                                @RequestParam(name = "skuName", required = false) String skuName,
                                @ApiParam(value = "综合搜索")
                                @RequestParam(name = "search", required = false) String search,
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

        InventoryRecord record = new InventoryRecord();
        record.setId(id);
        record.setWarehouseId(warehouseId);
        record.setSlotId(slotId);
        record.setMaxInventory(maxInventory);
        record.setMinInventory(minInventory);
        record.setSkuId(skuId);
        record.setValidSku(validSku);
        record.setAdvanceQuantities(advanceQuantities);
        record.setTransmitQuantities(transmitQuantities);

        page.setRecords(queryInventoryDao.findInventoryPage(page, warehouseName, skuName,search, record, orderBy));

        return SuccessTip.create(page);
    }


}
