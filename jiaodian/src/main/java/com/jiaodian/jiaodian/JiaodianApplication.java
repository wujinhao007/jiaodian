package com.jiaodian.jiaodian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JiaodianApplication {

	/**
	 * 应用启动入口，由 Java 运行时调用；启动 Spring Boot 容器并扫描当前包下的组件。
	 *
	 * @param args 命令行启动参数
	 */
	public static void main(String[] args) {
		SpringApplication.run(JiaodianApplication.class, args);
	}

}
