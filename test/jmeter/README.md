# OJ 系统 JMeter 性能测试指南

## 前置条件

### 1. 确保所有后端服务已启动
```bash
# 按顺序启动以下服务：
# ① MySQL      (localhost:3306, root/root, database: table)
# ② Redis      (localhost:6379, password: 123456)
# ③ RocketMQ   (localhost:9876, NameServer)
# ④ Spring Boot (oj_api 模块, 端口 8080)
# ⑤ Docker     (判题容器运行时)

# 验证 API 是否正常工作：
curl http://localhost:8080/api/problem/list -X POST -H "Content-Type: application/json" -d '{"page":1,"pageSize":10}'
```

### 2. 准备测试数据

```bash
# 安装依赖
pip install bcrypt pymysql

# 执行，创建 20 个测试用户（密码统一为 test123）
cd test/jmeter
python create_test_users.py --count 20 --password test123

# 执行后会生成 test_users.csv
# 内容格式: username,email,password
```

### 3. 确保至少有一个题目（ID=1）
如果数据库中没有题目，JMeter 的代码提交步骤会失败。通过管理后台或直接插入一条题目数据。

---

## 安装 JMeter

1. 下载 Apache JMeter 5.5+：[https://jmeter.apache.org/download_jmeter.cgi](https://jmeter.apache.org/download_jmeter.cgi)
2. 解压到任意目录，例如 `D:\apache-jmeter-5.6.3`
3. 启动 GUI（Windows 双击 `bin/jmeter.bat`）

---

## 运行测试

### 方式一：JMeter GUI（推荐首次使用）

1. **打开测试计划**
   - 菜单：File → Open → 选择 `test/jmeter/oj_performance_test.jmx`

2. **检查配置**
   - 左侧树展开「用户变量」，确认 HOST=localhost, PORT=8080
   - 确保 `test_users.csv` 与 `.jmx` 文件在同一目录

3. **运行单个线程组**
   - 右键点击某个线程组（如「1-并发登录测试」）
   - 选择「启动」
   - 观察「查看结果树」和「聚合报告」

4. **运行全部测试**
   - 点击顶部工具栏的绿色 ▶ 按钮
   - 所有 3 个线程组将依次启动

5. **查看结果**
   - 「聚合报告」→ 获得 Average、Min、Max、Throughput、Error% → 这就是写入论文的数据
   - 「汇总报告」→ 另存为 CSV → `oj_summary_report.csv`

### 方式二：命令行（适合重复跑和长时间测试）

```bash
# 进入 JMeter 目录
cd D:\apache-jmeter-5.6.3\bin

# 执行测试（禁用 GUI 节省资源）
jmeter -n -t D:\object\oj_system\test\jmeter\oj_performance_test.jmx \
       -l result.jtl \
       -e -o report/

# 参数说明：
#   -n         非 GUI 模式
#   -t         测试计划文件路径
#   -l         原始结果输出 (.jtl)
#   -e -o      生成 HTML 报告到 report/ 目录

# 测试完成后打开 report/index.html 查看可视化报告
```

---

## 线程组说明

| 线程组 | 线程数 | 循环 | 目的 |
|--------|--------|------|------|
| 1-并发登录测试 | 50 | 5次/线程 | 测试登录接口在高并发下的响应时间和吞吐量 |
| 2-混合负载测试 | 20 | 10次/线程 | 模拟用户完整操作流程（登录→浏览→查看→提交→查结果） |
| 3-长时间稳定性测试 | 15 | 无限（30分钟） | 检测内存泄漏和性能劣化 |

**调参建议：**
- 如果 CPU/内存已占满，降低线程数
- 如果系统压力太小，增加线程数
- 注意 JMeter 本身也消耗 CPU（它是 Java 进程），不要超额配置

---

## 论文数据采集

运行测试后，打开 JMeter GUI 中的「聚合报告」，得到类似这样的数据：

| Label | #Samples | Average | Min | Max | Std.Dev | Error% | Throughput |
|-------|----------|---------|-----|-----|---------|--------|------------|
| POST /api/login | 250 | xxx ms | xx ms | xxx ms | xx | 0% | xx/sec |
| POST /api/problem/list | 200 | xx ms | ... | ... | ... | ... | ... |

将对应的行填入论文**第六章 6.3.2~6.3.4** 的测试结果表格中。

### 同时观察的资源指标
- **Windows 任务管理器** → 性能选项卡 → CPU / 内存使用率曲线
- **Docker Desktop** → 容器列表 → 判题容器的 CPU/内存占用
- **JVisualVM**（JDK 自带）→ 连接 Spring Boot JVM → 堆内存、GC 情况

---

## 常见问题

**Q: 运行测试后「查看结果树」显示 401 Unauthorized？**
A: 确认用户已通过 `create_test_users.py` 创建。若为已有用户，确保 CSV 中密码正确。

**Q: 代码提交步骤报错 500？**
A: 检查 Docker 是否启动、RocketMQ 消费者是否运行、题目 ID=1 是否存在。

**Q: JMeter 启动时报 `java.net.BindException: Address already in use`？**
A: 端口 8080/9876/3306/6379 之一被占用。关闭已运行的 Java 进程或修改 application-dev.yml。

**Q: 聚合报告显示 Error% 很高？**
A: 检查「查看结果树」中的响应数据，查看具体的错误信息。
