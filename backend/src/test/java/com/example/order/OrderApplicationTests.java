package com.example.order;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OrderApplicationTests {

    @Test
    void contextLoads() {
        // 原来的测试会运行 MyBatis 代码生成器并把文件写到工程外，这里改为只验证 Spring 上下文。
    }
}
