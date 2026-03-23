package com.jfeat.am.module.warehouse.services.crud.service.impl;
            
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jfeat.am.module.warehouse.services.persistence.model.StorageInItem;
import com.jfeat.am.module.warehouse.services.persistence.dao.StorageInItemMapper;


import com.jfeat.am.module.warehouse.services.crud.service.CRUDStorageInItemService;
import com.jfeat.crud.plus.impl.CRUDServiceSlaveImpl;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * <p>
 *  implementation
 * </p>
 *CRUDStorageInItemService
 * @author Code Generator
 * @since 2018-06-21
 */

@Service
public class CRUDStorageInItemServiceImpl  extends CRUDServiceSlaveImpl<StorageInItem> implements CRUDStorageInItemService {







    private static final String masterField = "storage_in_id";

    @Resource
    private StorageInItemMapper storageInItemMapper;

    @Override
    protected BaseMapper<StorageInItem> getSlaveItemMapper() {
        return storageInItemMapper;
    }

    @Override
    protected String masterFieldName() {
        if(true){
           throw new RuntimeException("Please check masterField is correct!");
        }
        return masterField;
    }





}


