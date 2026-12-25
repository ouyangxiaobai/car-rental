# 汽车租赁系统 · 日租价格筛选

日租 200 元的车在「100–200 元」里排最后，切换到「200–300 元」又排第一。它的库存还是 0。这个项目用八条模拟记录复现两个细节，让你能从界面一路查到数据库条件。

[99源码网 · 汽车租赁系统原项目介绍](https://ym.maptoface.com/archives/58584) ｜ 这里的代码可免费获取，官网其他服务另列。

![全部已发布车型，按日租金升序排列](docs/all.png)

## 运行范围

整理版保留原工程的 Java 实体、仓储、服务及主要控制器源码，可阅读门店、车型、车辆发布、询价、订单和推荐等模块。默认启动 **只读车辆筛选演示**，使用新写的本地网页和示意车图，调用原 ReleaseVehicleInformationService.findListAll 与真实 MySQL。七张截图均来自这套演示。

没有打包原站商业页面、外链资源、地图凭证、支付接入、数据库备份程序、原业务数据或身份材料。原外部授权校验在此版本停用且不予放行。原站控制器不在演示启动扫描范围内。这里不提供整站登录、下单、支付或推荐功能的运行验证。

## 安装与启动

已在 Windows、JDK 21、Maven、MySQL 5.7.22 环境验证。Spring Boot 为 2.1.0.RELEASE，数据层为 Spring Data JPA。项目保留旧依赖，建议在隔离环境学习，切勿开放公网或连接真实客户数据。

1. 在项目根目录打开 MySQL 客户端，以 utf8mb4 连接。若已有同名库，请换用独立实例。schema.sql 只创建 22 张表，导入期间临时关闭当前连接的外键检查并恢复。demo.sql 向两张表各插入八行虚构记录。

~~~sql
CREATE DATABASE rental_demo CHARACTER SET utf8mb4;
USE rental_demo;
SOURCE schema.sql
SOURCE demo.sql
SELECT publish_status, COUNT(*) FROM ylrc_release_vehicle_information GROUP BY publish_status;
~~~

结果应为未发布 1 行，已发布 7 行。应用使用仅能读取这个演示库的本地数据库用户，无需网站账号。

2. 在仓库根目录的 PowerShell 设置连接变量，然后编译运行。第一次构建需要下载 Maven 依赖。若本机 MySQL 使用其他端口，请调整 DB_PORT。

~~~powershell
$env:DB_PORT='3306'
$env:DB_USER=Read-Host '演示库用户'
$env:DB_PASSWORD=[Net.NetworkCredential]::new('',(Read-Host '数据库密码' -AsSecureString)).Password
mvn compile org.apache.maven.plugins:maven-dependency-plugin:3.7.0:build-classpath "-Dmdep.outputFile=target/cp.txt"
$cp='target/classes;'+(Get-Content target/cp.txt -Raw).Trim()
java -cp $cp demo.RentalDemo
~~~

3. 看到 Started RentalDemo 后打开 [本地选车页](http://127.0.0.1:8181/index.html)。若端口被占用，启动命令末尾加 --server.port=8182 并修改浏览器端口。Ctrl+C 停止，关闭窗口清除进程环境变量。

## 跟着 04 号车测一遍

点击「低于 100 元」。只有 01 号的 99 元满足严格小于条件，02 号刚好 100 元，被留给下一档。

![低于100元返回01号](docs/low.png)

接着选择「100–200 元」。返回 02、03、04，分别是 100、199、200 元。08 号的日租是 150 元，但发布状态为 0，所以不会出现。

![第一段闭区间包含200元](docs/left.png)

再选「200–300 元」。得到 04、05、06，分别是 200、201、300 元。两次查询都用 CriteriaBuilder.between，包含两端。两个列表各三行，共有五个不同编号。

![第二段闭区间也包含04号](docs/right.png)

点击排序按钮。顺序变为 06、05、04，成员没有变化。GET /vehicles?band=3&sort=2 返回对应 JSON。代码中的 rentSort 值 1 为升序，2 为降序，按实际查询结果记录。

![第二段按价格降序排列](docs/reverse.png)

保留降序切到「高于 300 元」。只有 07 号，恰好 300 元仍属于前一档。

![高于300元只有301元](docs/high.png)

点击「全部」。从 07 到 01 依次排列。04 号库存为 0，满足现有筛选使用的非负条件。可见记录数不能当成可预订车辆数。

![全部已发布车型降序](docs/desc.png)

## 查数据库和代码

~~~sql
SELECT r.id, a.daily_rental_rate, r.car_number, r.publish_status
FROM ylrc_release_vehicle_information r
JOIN ylrc_automobile_information a ON a.id=r.vehicle_information
ORDER BY a.daily_rental_rate;
~~~

| 文件 | 检查点 |
| --- | --- |
| src/main/resources/static/index.html | 五个价格按钮、排序切换、库存标记 |
| src/main/java/demo/RentalDemo.java | band 从 0 到 4，映射全部及四个区间，只返回编号、名称、租金、库存 |
| com/yuanlrc/base/service/home/ReleaseVehicleInformationVo.java | 查询参数 |
| com/yuanlrc/base/service/admin/ReleaseVehicleInformationService.java | 发布状态、库存、区间端点与排序规则 |

最后两条路径相对 src/main/java。这里保留了重叠区间，方便复现。如果业务要求每个价格只能归入一档，需先约定 200 元属于哪一边，再统一调整页面文字与条件。

## 排查与许可

若页面提示查询失败，请核对 DB_PORT、数据库权限和两张表是否导入同一实例。若返回数量不符，先检查是否使用了全新的演示库及既定样例。不要把演示库覆盖到在用数据库。

自有代码按 [MIT](LICENSE) 发布，保留原作者署名及第三方声明。第三方组件适用各自许可。
