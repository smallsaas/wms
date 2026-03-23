# WMS 仓库管理系统 API 文档

> **AI 友好版本** - 专为 Coding Agent AI 设计的 API 参考文档
>
> 版本: 21.0.0 | 更新日期: 2026-03-02 | 基础 URL: `http://localhost:8080/api`

---

## 快速导航

- [系统概述](#系统概述)
- [认证机制](#认证机制)
- [通用规范](#通用规范)
- [核心数据模型](#核心数据模型)
- [API 端点](#api-端点)
  - [产品管理](#1-产品管理-product)
  - [产品分类管理](#2-产品分类管理-productcategory)
  - [产品状况管理](#3-产品状况管理-condition)
  - [产品规格管理](#4-产品规格管理-specification)
  - [规格组管理](#5-规格组管理-specificationgroup)
  - [SKU 管理](#6-sku-管理-sku)
  - [SKU 单位管理](#7-sku-单位管理-skuunit)
  - [SKU 标签管理](#8-sku-标签管理-skutag)
  - [SKU 图片管理](#9-sku-图片管理-skuphoto)
  - [SKU 状况管理](#10-sku-状况管理-skucondition)
  - [SKU 规格管理](#11-sku-规格管理-skuspecification)
  - [仓库管理](#12-仓库管理-warehouse)
  - [库存管理](#13-库存管理-inventory)
  - [入库管理](#14-入库管理-storagein)
  - [出库管理](#15-出库管理-storageout)
  - [采购管理](#16-采购管理-procurement)
  - [库存盘点](#17-库存盘点-check)
  - [调拨管理](#18-调拨管理-transfer)
  - [供应商管理](#19-供应商管理-suppliers)
  - [客户管理](#20-客户管理-trader)
  - [销售管理](#21-销售管理-sales)
  - [退货管理](#22-退货管理-refund)

---

## 系统概述

WMS (Warehouse Management System) 是一个企业级仓库管理系统，支持：
- **产品管理**: 产品基础信息、分类、规格、状况
- **SKU 管理**: 库存量单位，支持多规格组合
- **仓库管理**: 多仓库、库位管理
- **库存管理**: 实时库存、出入库记录
- **业务流程**: 采购、销售、调拨、盘点、退货

### 技术栈

| 组件 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 3.4.x |
| 数据库 | MySQL / PostgreSQL |
| API 文档 | Swagger 2.x |

---

## 认证机制

### JWT Token 认证

所有 API 请求需要在 Header 中携带 JWT Token：

```
Authorization: Bearer {token}
```

### 获取用户信息

系统通过 `JWTKit` 获取当前用户信息：

```java
// 获取用户 ID
Long userId = JWTKit.getUserId();

// 获取用户账号
String account = JWTKit.getAccount();
```

---

## 通用规范

### 请求格式

```
POST /api/{module}/{resource}
Content-Type: application/json
Authorization: Bearer {token}

{
  "field1": "value1",
  "field2": "value2"
}
```

### 响应格式

#### 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

#### 分页响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [ ... ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

#### 错误响应

```json
{
  "code": 400,
  "message": "参数错误",
  "data": null
}
```

### 通用分页参数

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNum | Integer | 1 | 页码 |
| pageSize | Integer | 10 | 每页数量 |
| orderBy | String | - | 排序字段 |
| sort | String | ASC | 排序方式: ASC/DESC |

### 业务日志注解

重要操作会记录业务日志：

```java
@BusinessLog(name = "ResourceName", value = "operation description")
```

---

## 核心数据模型

### Product (产品)

```json
{
  "id": 1,
  "productCode": "P001",
  "name": "产品名称",
  "englishName": "Product Name",
  "productCategoryId": 1,
  "price": 99.99,
  "costPrice": 50.00,
  "suggestedPrice": 129.99,
  "specification": "规格说明",
  "status": "ACTIVE",
  "barCode": "1234567890123",
  "description": "产品描述"
}
```

### SkuProduct (SKU)

```json
{
  "id": 1,
  "skuCode": "SKU001",
  "skuName": "红色-L码",
  "productId": 1,
  "skuPrice": 99.99,
  "costPrice": 50.00,
  "status": "ACTIVE",
  "barCode": "1234567890123"
}
```

### Warehouse (仓库)

```json
{
  "id": 1,
  "warehouseCode": "WH001",
  "warehouseName": "主仓库",
  "warehouseAddress": "北京市朝阳区xxx",
  "warehousePCD": "北京市朝阳区",
  "warehouseCharger": 1
}
```

### Inventory (库存)

```json
{
  "id": 1,
  "warehouseId": 1,
  "skuId": 1,
  "quantity": 100,
  "validSku": 95,
  "advanceQuantities": 5,
  "maxInventory": 1000,
  "minInventory": 10
}
```

---

## API 端点

### 1. 产品管理 (Product)

**基础路径**: `/api/product/products`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/product/products` | 创建产品 |
| GET | `/api/product/products/{id}` | 获取产品详情 |
| PUT | `/api/product/products/{id}` | 更新产品 |
| DELETE | `/api/product/products/{id}` | 删除产品 |
| GET | `/api/product/products` | 产品列表（分页） |

#### 创建产品

**请求**:
```http
POST /api/product/products
Content-Type: application/json

{
  "productCode": "P001",
  "name": "产品名称",
  "englishName": "Product Name",
  "productCategoryId": 1,
  "price": 99.99,
  "costPrice": 50.00,
  "suggestedPrice": 129.99,
  "specification": "规格说明",
  "status": "ACTIVE",
  "barCode": "1234567890123"
}
```

#### 产品列表查询

**请求**:
```http
GET /api/product/products?pageNum=1&pageSize=10&name=产品名称&status=ACTIVE&orderBy=createTime&sort=DESC
```

**查询参数**:
- `id`: 产品 ID
- `productCode`: 产品代码
- `name`: 产品名称
- `englishName`: 英文名称
- `productCategoryId`: 产品分类 ID
- `status`: 状态
- `barCode`: 条形码
- `searchKeyWord`: 搜索关键词
- `orderBy`: 排序字段
- `sort`: 排序方式

---

### 2. 产品分类管理 (ProductCategory)

**基础路径**: `/api/product/categories`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/product/categories` | 创建根分类 |
| POST | `/api/product/categories/{pid}/children` | 创建子分类 |
| GET | `/api/product/categories` | 分类列表 |
| GET | `/api/product/categories/{id}` | 获取分类详情 |
| PUT | `/api/product/categories/{id}` | 更新分类 |
| DELETE | `/api/product/categories/{id}` | 删除分类 |

**特殊参数**:
- `grouping=true`: 返回树形结构
- `categoryName`: 按名称搜索

---

### 3. 产品状况管理 (Condition)

**基础路径**: `/api/product/conditions`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/product/conditions` | 创建状况 |
| GET | `/api/product/conditions/{id}` | 获取状况详情 |
| PUT | `/api/product/conditions/{id}` | 更新状况 |
| DELETE | `/api/product/conditions/{id}` | 删除状况 |
| GET | `/api/product/conditions` | 状况列表 |

**查询参数**:
- `conditionName`: 状况名称
- `pid`: 父级 ID（树形结构）
- `conditionDescription`: 状况描述

---

### 4. 产品规格管理 (Specification)

**基础路径**: `/api/product/specifications`

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/product/specifications/{id}` | 获取规格组及所有规格项 |
| GET | `/api/product/specifications/groupdata` | 获取所有规格组数据 |

---

### 5. 规格组管理 (SpecificationGroup)

**基础路径**: `/api/product/specificationGroups`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/product/specificationGroups` | 创建规格组 |
| GET | `/api/product/specificationGroups/{id}` | 获取规格组详情 |
| PUT | `/api/product/specificationGroups/{id}` | 更新规格组 |
| DELETE | `/api/product/specificationGroups/{id}` | 删除规格组 |
| GET | `/api/product/specificationGroups` | 规格组列表 |

**查询参数**:
- `groupName`: 规格组名称

---

### 6. SKU 管理 (SkuProduct)

**基础路径**: `/api/wms/skus`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/skus` | 创建 SKU |
| GET | `/api/wms/skus/{id}` | 获取 SKU 详情 |
| PUT | `/api/wms/skus/{id}` | 更新 SKU |
| DELETE | `/api/wms/skus/{id}` | 删除 SKU |
| POST | `/api/wms/skus/bulk/delete` | 批量删除 SKU |
| GET | `/api/wms/skus` | SKU 列表 |

#### 创建 SKU

**请求**:
```json
{
  "skuCode": "SKU001",
  "skuName": "红色-L码",
  "productId": 1,
  "skuPrice": 99.99,
  "costPrice": 50.00,
  "status": "ACTIVE"
}
```

#### SKU 列表查询

**查询参数**:
- `productId`: 产品 ID
- `skuCode`: SKU 代码
- `skuName`: SKU 名称
- `status`: 状态
- `barCode`: 条形码
- `tagName`: 标签名称（筛选）
- `specName`: 规格名称（筛选）
- `categoryName`: 分类名称（筛选）
- `warehouseName`: 仓库名称（筛选）
- `warehouseId`: 仓库 ID（筛选）
- `search`: 综合搜索

---

### 7. SKU 单位管理 (SkuUnit)

**基础路径**: `/api/wms/sku`

| 方法 | 端点 | 描述 | 状态 |
|------|------|------|------|
| POST | `/api/wms/sku/units` | 为 SKU 添加单位 | 有效 |
| GET | `/api/wms/sku/units/{id}` | 查看 SKU 单位 | 已废弃 |
| PUT | `/api/wms/sku/units/{id}` | 更新 SKU 单位 | 已废弃 |
| DELETE | `/api/wms/sku/units/{id}` | 删除 SKU 单位 | 已废弃 |
| GET | `/api/wms/sku/units` | 所有 SKU 单位 | 已废弃 |

**查询参数**:
- `unitName`: 单位名称
- `isPrimary`: 是否主单位
- `skuId`: SKU ID

---

### 8. SKU 标签管理 (SkuTag)

**基础路径**: `/api/wms/sku/tags`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/sku/tags` | 添加标签 |
| GET | `/api/wms/sku/tags/{id}` | 获取标签 |
| PUT | `/api/wms/sku/tags/{id}` | 修改标签 |
| DELETE | `/api/wms/sku/tags/{id}` | 删除标签 |
| GET | `/api/wms/sku/tags` | 所有标签 |

**查询参数**:
- `tagName`: 标签名称
- `tagDescription`: 标签描述

---

### 9. SKU 图片管理 (SkuPhoto)

**基础路径**: `/api/wms/sku`

| 方法 | 端点 | 描述 | 状态 |
|------|------|------|------|
| POST | `/api/wms/sku/{skuId}/photos` | 新增 SKU 图片 | 有效 |
| GET | `/api/wms/sku/photos/{id}` | 查看 SKU 图片 | 已废弃 |
| PUT | `/api/wms/sku/photos/{id}` | 修改 SKU 图片 | 已废弃 |
| DELETE | `/api/wms/sku/photos/{id}` | 删除 SKU 图片 | 已废弃 |
| GET | `/api/wms/sku/photos` | 所有 SKU 图片 | 已废弃 |

**查询参数**:
- `photoUrl`: 图片 URL
- `isPrimary`: 是否主图
- `skuId`: SKU ID

---

### 10. SKU 状况管理 (SkuCondition)

**基础路径**: `/api/wms/sku/conditions`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/sku/conditions` | 新建状况 |
| GET | `/api/wms/sku/conditions/{id}` | 查看状况 |
| PUT | `/api/wms/sku/conditions/{id}` | 修改状况 |
| DELETE | `/api/wms/sku/conditions/{id}` | 删除状况 |
| GET | `/api/wms/sku/conditions` | 所有状况 |

**查询参数**:
- `conditionName`: 状况名称
- `conditionDescription`: 状况描述

---

### 11. SKU 规格管理 (SkuSpecification)

**基础路径**: `/api/wms/sku`

| 方法 | 端点 | 描述 | 状态 |
|------|------|------|------|
| POST | `/api/wms/sku/specifications` | 创建类别及规格 | 有效 |
| GET | `/api/wms/sku/specifications` | 获取所有规格及子规格 | 有效 |
| GET | `/api/wms/sku/category/{categoryId}/specifications` | 获取分类下的所有规格 | 有效 |
| PUT | `/api/wms/sku/specifications/{id}` | 修改类别及对应规格 | 有效 |
| DELETE | `/api/wms/sku/specifications/{id}` | 删除规格 | 有效 |
| DELETE | `/api/wms/sku/category/{id}` | 删除分类及所有规格 | 有效 |
| POST | `/api/wms/sku/bulk/delete` | 批量删除 | 有效 |

---

### 12. 仓库管理 (Warehouse)

**基础路径**: `/api/wms/warehouses`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/warehouses` | 创建仓库 |
| GET | `/api/wms/warehouses/{id}` | 获取仓库详情 |
| PUT | `/api/wms/warehouses/{id}` | 更新仓库 |
| DELETE | `/api/wms/warehouses/{id}` | 删除仓库 |
| GET | `/api/wms/warehouses` | 仓库列表 |

#### 创建仓库

**请求**:
```json
{
  "warehouseCode": "WH001",
  "warehouseName": "主仓库",
  "warehouseAddress": "北京市朝阳区xxx",
  "warehousePCD": "北京市朝阳区",
  "warehouseCharger": 1
}
```

**注意**: 默认仓库（ID=1）无法删除，错误码 5100

---

### 13. 库存管理 (Inventory)

**基础路径**: `/api/wms/inventories`

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/wms/inventories/skus/{id}` | SKU 出入库详情 |
| GET | `/api/wms/inventories/skus/in/{id}` | SKU 入库详情 |
| GET | `/api/wms/inventories/skus/out/{id}` | SKU 出库详情 |
| POST | `/api/wms/inventories` | 新建库存盘点 |
| GET | `/api/wms/inventories/{id}` | 获取库存盘点详情 |
| PUT | `/api/wms/inventories/{id}` | 更新库存盘点 |
| DELETE | `/api/wms/inventories/{id}` | 删除库存盘点 |
| GET | `/api/wms/inventories` | 库存列表 |

#### SKU 出入库详情

**请求**:
```http
GET /api/wms/inventories/skus/{id}?warehouseName=主仓库&transactionType=IN&transactionTime=2024-01-01,2024-12-31
```

**查询参数**:
- `warehouseName`: 仓库名称（筛选）
- `transactionType`: 交易类型（入库/出库/调拨等）
- `transactionTime`: 交易时间范围（格式: yyyy-MM-dd）
- `transactionCode`: 交易单号

#### 库存列表查询

**查询参数**:
- `warehouseId`: 仓库 ID
- `slotId`: 库位 ID
- `skuId`: SKU ID
- `maxInventory`: 最大库存量
- `minInventory`: 最小库存量
- `validSku`: 有效库存量
- `advanceQuantities`: 预占数量
- `transmitQuantities`: 在途数量
- `warehouseName`: 仓库名称（筛选）
- `skuName`: SKU 名称（筛选）
- `search`: 综合搜索

---

### 14. 入库管理 (StorageIn)

**基础路径**: `/api/wms/storages/in`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/storages/in` | 新建入库单 |
| POST | `/api/wms/storages/in/mall` | 商城新建入库单 |
| GET | `/api/wms/storages/in/{id}` | 查看入库单 |
| PUT | `/api/wms/storages/in/{id}` | 更新入库单 |
| DELETE | `/api/wms/storages/in/{id}` | 删除入库单 |
| GET | `/api/wms/storages/in` | 入库单列表 |

#### 创建入库单

**请求**:
```json
{
  "warehouseId": 1,
  "supplierId": 1,
  "transactionDate": "2024-01-01",
  "items": [
    {
      "skuId": 1,
      "quantity": 100,
      "price": 50.00
    }
  ]
}
```

---

### 15. 出库管理 (StorageOut)

**基础路径**: `/api/wms/storages/out`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/storages/out` | 新建出库单 |
| POST | `/api/wms/storages/out/mall` | 商城新建出库单 |
| GET | `/api/wms/storages/out/{id}` | 查看出库单 |
| PUT | `/api/wms/storages/out/{id}` | 更新出库单 |
| DELETE | `/api/wms/storages/out/{id}` | 删除出库单 |
| GET | `/api/wms/storages/out` | 出库单列表 |

---

### 16. 采购管理 (Procurement)

**基础路径**: `/api/wms/procurements`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/procurements` | 新建采购表单 |
| GET | `/api/wms/procurements/{id}` | 查看采购表单 |
| PUT | `/api/wms/procurements/{id}` | 更新采购单 |
| PUT | `/api/wms/procurements/{id}/execution` | 采购入库执行 |
| DELETE | `/api/wms/procurements/{id}` | 删除采购单 |
| GET | `/api/wms/procurements` | 采购单列表 |

**错误码**: 5000 - 采购单编号重复

---

### 17. 库存盘点 (Check)

**基础路径**: `/api/wms/checks`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/checks` | 新建库存盘点 |
| GET | `/api/wms/checks/{id}` | 查看库存盘点 |
| PUT | `/api/wms/checks/{id}` | 更新库存盘点 |
| DELETE | `/api/wms/checks/{id}` | 删除库存盘点 |
| PUT | `/api/wms/checks/{id}/audit` | 审核盘点单 |
| GET | `/api/wms/checks` | 盘点单列表 |

---

### 18. 调拨管理 (Transfer)

**基础路径**: `/api/wms/transfers`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/transfers` | 新建调拨单 |
| GET | `/api/wms/transfers/{id}` | 查看调拨单 |
| PUT | `/api/wms/transfers/{id}` | 更新调拨单 |
| DELETE | `/api/wms/transfers/{id}` | 删除调拨单 |
| PUT | `/api/wms/transfers/{id}/audit` | 审核调拨单 |
| GET | `/api/wms/transfers` | 调拨单列表 |

---

### 19. 供应商管理 (Suppliers)

**基础路径**: `/api/wms/suppliers`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/suppliers` | 新建供应商 |
| GET | `/api/wms/suppliers/{id}` | 获取供应商详情 |
| PUT | `/api/wms/suppliers/{id}` | 更新供应商 |
| DELETE | `/api/wms/suppliers/{id}` | 删除供应商 |
| GET | `/api/wms/suppliers` | 供应商列表 |

---

### 20. 客户管理 (Trader)

**基础路径**: `/api/wms/traders`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/traders` | 新建客户 |
| GET | `/api/wms/traders/{id}` | 获取客户详情 |
| PUT | `/api/wms/traders/{id}` | 更新客户 |
| DELETE | `/api/wms/traders/{id}` | 删除客户 |
| GET | `/api/wms/traders` | 客户列表 |

---

### 21. 销售管理 (Sales)

**基础路径**: `/api/wms/sales`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/sales` | 新建销售单 |
| GET | `/api/wms/sales/{id}` | 获取销售单详情 |
| PUT | `/api/wms/sales/{id}` | 更新销售单 |
| DELETE | `/api/wms/sales/{id}` | 删除销售单 |
| GET | `/api/wms/sales` | 销售单列表 |

---

### 22. 退货管理 (Refund)

**基础路径**: `/api/wms/refunds`

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/wms/refunds` | 新建退货单 |
| GET | `/api/wms/refunds/{id}` | 获取退货单详情 |
| PUT | `/api/wms/refunds/{id}` | 更新退货单 |
| DELETE | `/api/wms/refunds/{id}` | 删除退货单 |
| GET | `/api/wms/refunds` | 退货单列表 |

---

## 错误码

| 错误码 | 描述 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 409 | 资源冲突（如重复键） |
| 500 | 服务器错误 |
| 5000 | 仓库编号重复 |
| 5010 | 供应商编号重复 |
| 5100 | 无法删除默认仓库 |
| DuplicateKey | 资源重复 |
| BadRequest | 参数错误 |

---

## 业务状态枚举

### FormType (单据类型)

```java
public enum FormType {
    IN,         // 入库
    OUT,        // 出库
    PURCHASE,   // 采购
    CHECK,      // 盘点
    TRANSFER,   // 调拨
    SALES,      // 销售
    REFUND      // 退货
}
```

### TransactionType (交易类型)

```java
public enum TransactionType {
    IN,         // 入库
    OUT,        // 出库
    TRANSFER_IN, // 调拨入库
    TRANSFER_OUT // 调拨出库
}
```

### CheckStatus (盘点状态)

```java
public enum CheckStatus {
    DRAFT,      // 草稿
    AUDITED,    // 已审核
    CANCELLED   // 已取消
}
```

---

## 通用响应结构

### Tip (统一响应)

```java
public class Tip {
    private Integer code;      // 响应码
    private String message;    // 响应消息
    private Object data;       // 响应数据
}
```

### SuccessTip (成功响应)

```java
Tip tip = SuccessTip.create(data);
```

### ErrorTip (错误响应)

```java
Tip tip = ErrorTip.create(BusinessCode.DuplicateKey, "错误信息");
```

---

## 开发指南

### 添加新的 API 端点

1. 创建 Endpoint 类：
```java
@RestController
@Api(tags = "模块名称", description = "模块描述")
@RequestMapping("/api/wms/资源")
public class ResourceEndpoint {

    @Resource
    ResourceService resourceService;

    @PostMapping
    @ApiOperation(value = "创建资源")
    public Tip createResource(@RequestBody ResourceModel entity) {
        return SuccessTip.create(resourceService.createMaster(entity));
    }
}
```

2. 添加业务日志：
```java
@BusinessLog(name = "Resource", value = "create Resource")
```

3. 添加 Swagger 注解：
```java
@ApiParam(value = "参数说明", required = true)
@ApiResponses({
    @ApiResponse(code = 200, message = "成功"),
    @ApiResponse(code = 400, message = "参数错误")
})
```

### 创建日志记录

```java
private void createLog(Long targetId, String methodName, String operation, String message) {
    LogManager.me().executeLog(LogTaskFactory.businessLog(
        JWTKit.getUserId(),
        JWTKit.getAccount(),
        operation,
        this.getClass().getName(),
        methodName,
        message,
        "成功",
        targetId,
        FormType.IN.toString()
    ));
}
```

---

## API 版本历史

### v21.0.0 (2026-03-02)
- 升级到 Java 17
- 升级到 Spring Boot 3.x
- 迁移 `javax.*` 到 `jakarta.*`
- 完善 Swagger 文档注解
- 新增 AI 友好 API 文档

---

## 在线文档

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API JSON: `http://localhost:8080/v2/api-docs`

---

## 联系方式

- 项目地址: https://github.com/jfeat/wms
- 技术支持: support@jfeat.com
