# 融销通 REST 接口清单

> 由《概要设计说明书》3.3 前后端接口解析生成，共 71 个接口 / 15 个业务控制器。
> 统一前缀由前端 Axios `baseURL: /api` 提供；除登录注册与自检接口外均需 JWT。

## AuthController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 用户注册接口 | `POST` | `/api/auth/register` | `register` |
| 用户登录接口 | `POST` | `/api/auth/login` | `login` |
| 用户登出接口 | `POST` | `/api/auth/logout` | `logout` |
| 令牌刷新接口 | `POST` | `/api/auth/refresh` | `refresh` |

## UserController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 个人信息查看接口 | `GET` | `/api/user/profile` | `listUserProfile` |
| 个人信息修改接口 | `PUT` | `/api/user/profile` | `updateUserProfile` |
| 实名认证提交接口 | `POST` | `/api/user/verify` | `verify` |
| 密码修改接口 | `PUT` | `/api/user/password` | `updateUserPassword` |

## FinanceController（5 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 融资申请提交接口 | `POST` | `/api/finance/apply` | `apply` |
| 申请资料上传接口 | `POST` | `/api/finance/{id}/materials` | `createMaterials` |
| 申请记录查询接口 | `GET` | `/api/finance/list` | `listFinanceList` |
| 申请详情查询接口 | `GET` | `/api/finance/{id}` | `getFinance` |
| 申请撤回接口 | `PUT` | `/api/finance/{id}/withdraw` | `updateFinanceWithdraw` |

## MatchController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 授信评估发起接口 | `POST` | `/api/match/evaluate/{applyId}` | `evaluate` |
| 联合贷款匹配接口 | `GET` | `/api/match/recommend/{applyId}` | `getMatchRecommend` |
| 联合组确认接口 | `POST` | `/api/match/{groupId}/confirm` | `confirm` |
| 匹配结果查询接口 | `GET` | `/api/match/result/{applyId}` | `getMatchResult` |

## AuditController（5 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 待审列表接口 | `GET` | `/api/audit/pending` | `listAuditPending` |
| 审核详情接口 | `GET` | `/api/audit/{applyId}` | `getAudit` |
| 风控信息接口 | `GET` | `/api/audit/{applyId}/risk` | `getAuditRisk` |
| 审核决策提交接口 | `POST` | `/api/audit/{applyId}/decision` | `decision` |
| 审核记录查询接口 | `GET` | `/api/audit/records` | `listAuditRecords` |

## LoanController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 放款登记接口 | `POST` | `/api/loan/disburse` | `disburse` |
| 放款进度查询接口 | `GET` | `/api/loan/{applyId}/progress` | `getLoanProgress` |
| 还款计划查询接口 | `GET` | `/api/loan/{applyId}/repayment` | `getLoanRepayment` |
| 融资订单管理接口 | `GET` | `/api/loan/admin/list` | `listAdminList` |

## GoodsController（6 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 商品发布接口 | `POST` | `/api/goods` | `goods` |
| 商品编辑接口 | `PUT` | `/api/goods/{id}` | `updateGoods` |
| 商品上下架接口 | `PUT` | `/api/goods/{id}/status` | `updateGoodsStatus` |
| 商品列表接口 | `GET` | `/api/goods` | `listGoods` |
| 商品搜索接口 | `GET` | `/api/goods/search` | `listGoodsSearch` |
| 商品详情接口 | `GET` | `/api/goods/{id}` | `getGoods` |

## OrderController（9 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 加入购物车接口 | `POST` | `/api/cart` | `cart` |
| 创建订单接口 | `POST` | `/api/orders` | `orders` |
| 模拟支付接口 | `POST` | `/api/orders/{id}/pay` | `pay` |
| 订单查询接口 | `GET` | `/api/orders` | `listOrders` |
| 订单取消接口 | `PUT` | `/api/orders/{id}/cancel` | `updateOrdersCancel` |
| 接单/拒单接口 | `PUT` | `/api/orders/{id}/accept` | `updateOrdersAccept` |
| 发货录入接口 | `PUT` | `/api/orders/{id}/ship` | `updateOrdersShip` |
| 确认收货接口 | `PUT` | `/api/orders/{id}/confirm` | `updateOrdersConfirm` |
| 订单统计接口 | `GET` | `/api/orders/stats` | `listOrdersStats` |

## PurchaseController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 采购需求发布接口 | `POST` | `/api/purchase` | `purchase` |
| 采购需求浏览接口 | `GET` | `/api/purchase` | `listPurchase` |
| 智能匹配推送接口 | `GET` | `/api/purchase/{id}/match` | `getPurchaseMatch` |
| 需求响应接口 | `POST` | `/api/purchase/{id}/respond` | `respond` |

## KnowledgeController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 文章发布接口 | `POST` | `/api/knowledge` | `knowledge` |
| 分类列表接口 | `GET` | `/api/knowledge/categories` | `listKnowledgeCategories` |
| 文章浏览接口 | `GET` | `/api/knowledge` | `listKnowledge` |
| 文章详情接口 | `GET` | `/api/knowledge/{id}` | `getKnowledge` |

## QuestionController（5 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 问题提交接口 | `POST` | `/api/question` | `question` |
| 问题浏览接口 | `GET` | `/api/question` | `listQuestion` |
| 专家回复接口 | `POST` | `/api/question/{id}/answer` | `answer` |
| 追问接口 | `POST` | `/api/question/{id}/followup` | `createFollowup` |
| 我的提问接口 | `GET` | `/api/question/my` | `listQuestionMy` |

## ExpertController（2 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 专家列表接口 | `GET` | `/api/expert` | `listExpert` |
| 专家详情接口 | `GET` | `/api/expert/{id}` | `getExpert` |

## AppointmentController（3 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 预约申请接口 | `POST` | `/api/appointment` | `appointment` |
| 预约确认接口 | `PUT` | `/api/appointment/{id}/confirm` | `updateAppointmentConfirm` |
| 预约记录接口 | `GET` | `/api/appointment` | `listAppointment` |

## AdminController（8 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 用户管理接口 | `GET` | `/api/admin/users` | `listAdminUsers` |
| 用户管理接口 | `PUT` | `/api/admin/users/{id}/status` | `updateUsersStatus` |
| 商品管理接口 | `GET` | `/api/admin/goods` | `listAdminGoods` |
| 商品管理接口 | `PUT` | `/api/admin/goods/{id}/takedown` | `updateGoodsTakedown` |
| 融资订单监控接口 | `GET` | `/api/admin/finance` | `listAdminFinance` |
| 合作方审核接口 | `GET` | `/api/admin/partners` | `listAdminPartners` |
| 合作方审核接口 | `PUT` | `/api/admin/partners/{id}/audit` | `updatePartnersAudit` |
| 数据统计接口 | `GET` | `/api/admin/stats` | `listAdminStats` |

## NoticeController（4 个）

| 接口名称 | 方法 | 路径 | Controller 方法 |
| --- | --- | --- | --- |
| 公告发布接口 | `POST` | `/api/notice` | `notice` |
| 公告列表接口 | `GET` | `/api/notice` | `listNotice` |
| 公告编辑接口 | `PUT` | `/api/notice/{id}` | `updateNotice` |
| 公告删除接口 | `DELETE` | `/api/notice/{id}` | `deleteNotice` |
