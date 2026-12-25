package com.jiaodian.jiaodian;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    /**
     * 提供最初的系统欢迎页，由 GET / 请求触发，返回简单的欢迎文字。
     *
     * @return 系统欢迎信息
     */
    @GetMapping("/")
    public String welcome() {
        return "椒点系统欢迎你！";
    }
}
