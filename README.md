# reverse-common

Reverse 项目公共工具库，提供统一的 API 响应封装、字段加解密/脱敏处理、HTTP 客户端封装、错误码体系等基础能力。

## 技术栈

| 依赖 | 版本 |
|------|------|
| Java | 8 (source/target) |
| Spring Framework | 7.0.11 |
| Jackson | 2.18.12 |
| OkHttp | 4.9.3 |
| Apache HttpClient | 4.5.14 |
| Byte Buddy | 1.15.11 |
| Lombok | 1.18.30 |

## 引入方式

```xml
<dependency>
    <groupId>com.reverse</groupId>
    <artifactId>reverse-common</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 模块说明

### 统一响应封装 (`response`)

- `ApiResponse<T>` — REST 接口统一返回体，包含 code / message / userMessage / data / traceId
- `ErrorObject` — 响应错误对象

```java
// 成功
return ApiResponse.ok(data);
// 失败
return ApiResponse.fail(BasicError.ERROR_PARAM_INVALID);
```

### 错误码体系 (`error`)

5 位错误码规则：**首位 = 错误等级**，后四位 = 编号。

| 等级 | 含义 | 示例 |
|------|------|------|
| 1xxxx | 用户侧错误 | `10000` 参数无效 |
| 2xxxx | 系统内部错误 | `20000` 系统异常 |
| 3xxxx | 下游系统错误 | `30000` 下游系统异常 |

通过 `ErrorI` 接口扩展自定义错误枚举，实现 `BasicError` 同款结构即可。

### 异常 (`exception`)

- `BaseException` — 携带 `ErrorI` 的抽象运行时异常
- `BusException` — 业务异常，继承 `BaseException`

### 字段处理器 (`@FieldProcessor`)

通过注解对 POJO 字段进行透明加解密、脱敏、截断、替换处理：

```java
public class UserDTO {
    @FieldProcessor(type = ProcessorType.ENCRYPT, algorithm = CryptoAlgorithm.AES, secretKey = "1234567890abcdef")
    private String idCard;

    @FieldProcessor(type = ProcessorType.MASK, param = "PHONE")
    private String phone;
}
```

支持的处理类型：`ENCRYPT`、`DECRYPT`、`MASK`、`TRUNCATE`、`REPLACE`

支持两种生效方式：
1. **Byte Buddy 动态代理** — 通过 `FieldProcessBeanPostProcessor` 在 Spring 容器启动时增强 Bean
2. **Jackson 反序列化模块** — 通过 `FieldProcessModule` 在 JSON 反序列化时处理（配合 `EnhanceJsonUtils` 使用）

### HTTP 客户端封装 (`wrapper`)

- `OkHttpClientWrapper` — OkHttp 单例封装，提供 `doGet` / `doPost` / `doFile`
- `CloseableHttpClientWrapper` — Apache HttpClient 单例封装，提供 `doFile`

### 工具类 (`util`)

- `JsonUtil` — 基于 Jackson 的 JSON 序列化/反序列化
- `EnhanceJsonUtils` — 增强版 JSON 工具，集成 `FieldProcessModule`
- `CryptoUtil` — AES / BASE64 加解密
- `StringUtil` — 字符串脱敏（手机号、邮箱、姓名、身份证）与替换

### 注解 (`annotation`)

- `@ResponseWrapper` — 标记 Controller/方法，启用统一响应包装
- `@EnumValidator` — 基于枚举静态方法的 JSR-303 自定义校验
- `@DistributedLock` — 分布式锁元数据声明（key / waitTime / leaseTime）
- `@FieldProcessor` — 字段级加解密/脱敏处理

## 构建

```bash
# 编译
mvn clean compile

# 打包
mvn clean package

# 安装到本地仓库
mvn clean install

# 发布到 GitHub Packages
mvn clean deploy
```

## License

This project is licensed under the terms specified in the [LICENSE](LICENSE) file.