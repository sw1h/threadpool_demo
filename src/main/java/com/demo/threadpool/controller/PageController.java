package com.demo.threadpool.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 页面控制器
 */
@Controller
public class PageController {

    /**
     * 首页 - 演示界面
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }
}
