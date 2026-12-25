package com.jiaodian.jiaodian;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "jiaodian.jwt.secret=test-secret-with-at-least-32-bytes")
class JiaodianApplicationTests {

	/**
	 * Spring Boot 上下文启动冒烟测试；确认应用配置和组件依赖可以被容器装配。
	 */
	@Test
	void contextLoads() {
	}

}
