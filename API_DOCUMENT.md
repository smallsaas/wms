# WMS 仓库管理系统 API 文档

**版本**: 21.0.0
**更新日期**: 2026-03-02

---

## 目录

- [概述](#概述)
- [认证方式](#认证方式)
- [通用参数](#通用参数)
- [响应格式](#响应格式)
- [API 模块](#api-模块)
  - [产品管理](#产品管理)
  - [产品分类管理](#产品分类管理)
  - [产品状况管理](#产品状况管理)
  - [产品规格管理](#产品规格管理)
  - [规格组管理](#规格组管理)
  - [SKU管理](#sku管理)
  - [仓库管理](#仓库管理)
  - [库存管理](#库存管理)

---

## 概述

WMS（Warehouse Management System）是一个功能完整的仓库管理系统，提供产品管理、SKU管理、仓库管理、库存管理等核心功能。

### 系统架构

- **后端**: Java 17 + Spring Boot 3.x
- **数据库**: 支持 MySQL、PostgreSQL
- **API 文档**: Swagger 2.x

### 基础 URL

```
http://localhost:8080/api
```

---

## 认证方式

所有 API 请求需要在 Header 中携带认证令牌：

```
Authorization: Bearer {token}
```

---

## 通用参数

### 分页参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页数量 |

### 排序参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderBy | String | 否 | 排序字段 |
| sort | String | 否 | 排序方式：ASC/DESC |

---

## 响应格式

### 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 错误响应

```json
{
  "code": 400,
  "message": "参数错误",
  "data": null
}
```

### 分页响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

## API 模块

### 产品管理

**基础路径**: `/api/product/products`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/product/products` | 新建产品 |
| GET | `/api/product/products/{id}` | 获取产品详情 |
| PUT | `/api/product/products/{id}` | 更新产品 |
| DELETE | `/api/product/products/{id}` | 删除产品 |
| GET | `/api/product/products` | 产品列表查询 |

#### 新建产品

**请求**: `POST /api/product/products`

**请求体**:
```json
{
  "productCode": "P001",
  "name": "产品名称",
  "englishName": "Product Name",
  "price": 99.99,
  "costPrice": 50.00,
  "suggestedPrice": 129.99,
  "productCategoryId": 1
}
```

#### 产品列表查询

**请求**: `GET /api/product/products`

**查询参数**:
- `pageNum`: 页码
- `pageSize`: 每页数量
- `productCode`: 产品代码
- `name`: 产品名称
- `productCategoryId`: 产品分类ID
- `status`: 状态
- `orderBy`: 排序字段
- `sort`: 排序方式

---

### 产品分类管理

**基础路径**: `/api/product/categories`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/product/categories` | 新建产品分类（根目录） |
| POST | `/api/product/categories/{pid}/children` | 新建子分类 |
| GET | `/api/product/categories` | 查询产品分类 |
| GET | `/api/product/categories/{id}` | 获取产品分类详情 |
| PUT | `/api/product/categories/{id}` | 更新产品分类 |
| DELETE | `/api/product/categories/{id}` | 删除产品分类 |

---

### 产品状况管理

**基础路径**: `/api/product/conditions`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/product/conditions` | 新建产品状况 |
| GET | `/api/product/conditions/{id}` | 获取产品状况详情 |
| PUT | `/api/product/conditions/{id}` | 更新产品状况 |
| DELETE | `/api/product/conditions/{id}` | 删除产品状况 |
| GET | `/api/product/conditions` | 产品状况列表查询 |

---

### 产品规格管理

**基础路径**: `/api/product/specifications`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/product/specifications/{id}` | 获取规格组详情 |
| GET | `/api/product/specifications/groupdata` | 获取规格组数据 |

---

### 规格组管理

**基础路径**: `/api/product/specificationGroups`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/product/specificationGroups` | 新建规格组 |
| GET | `/api/product/specificationGroups/{id}` | 获取规格组详情 |
| PUT | `/api/product/specificationGroups/{id}` | 更新规格组 |
| DELETE | `/api/product/specificationGroups/{id}` | 删除规格组 |
| GET | `/api/product/specificationGroups` | 规格组列表查询 |

---

### SKU管理

**基础路径**: `/api/wms/skus`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/wms/skus` | 新建SKU |
| GET | `/api/wms/skus/{id}` | 获取SKU详情 |
| PUT | `/api/wms/skus/{id}` | 更新SKU |
| DELETE | `/api/wms/skus/{id}` | 删除SKU |
| POST | `/api/wms/skus/bulk/delete` | 批量删除SKU |
| GET | `/api/wms/skus` | SKU列表查询 |

#### 新建SKU

**请求**: `POST /api/wms/skus`

**请求体**:
```json
{
  "skuCode": "SKU001",
  "skuName": "红色-L码",
  "productId": 1,
  "skuPrice": 99.99,
  "costPrice": 50.00
}
```

---

### 仓库管理

**基础路径**: `/api/wms/warehouses`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/wms/warehouses` | 新建仓库 |
| GET | `/api/wms/warehouses/{id}` | 获取仓库详情 |
| PUT | `/api/wms/warehouses/{id}` | 更新仓库 |
| DELETE | `/api/wms/warehouses/{id}` | 删除仓库 |
| GET | `/api/wms/warehouses` | 仓库列表查询 |

#### 新建仓库

**请求**: `POST /api/wms/warehouses`

**请求体**:
```json
{
  "warehouseCode": "WH001",
  "warehouseName": "主仓库",
  "warehouseAddress": "北京市朝阳区xxx",
  "warehousePCD": "北京市朝阳区",
  "warehouseCharger": 1
}
```

---

### 库存管理

**基础路径**: `/api/wms/inventories`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/wms/inventories/skus/{id}` | SKU出入库详情 |
| GET | `/api/wms/inventories/skus/in/{id}` | SKU入库详情 |
| GET | `/api/wms/inventories/skus/out/{id}` | SKU出库详情 |
| POST | `/api/wms/inventories` | 新建库存盘点 |
| GET | `/api/wms/inventories/{id}` | 获取库存盘点详情 |
| PUT | `/api/wms/inventories/{id}` | 更新库存盘点 |
| DELETE | `/api/wms/inventories/{id}` | 删除库存盘点 |
| GET | `/api/wms/inventories` | 库存列表查询 |

---

## 状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 409 | 资源冲突 |
| 500 | 服务器错误 |
| 5000 | 仓库编号重复 |
| 5100 | 无法删除默认仓库 |

---

## 错误码

| 错误码 | 说明 |
|--------|------|
| DuplicateKey | 资源重复 |
| BadRequest | 参数错误 |

---

## 在线文档

访问 Swagger UI 查看交互式 API 文档：

```
http://localhost:8080/swagger-ui.html
```

---

## 更新日志

### v21.0.0 (2026-03-02)
- 升级到 Java 17
- 升级到 Spring Boot 3.x
- 迁移 javax.* 到 jakarta.*
- 完善所有 API 的 Swagger 文档注解
