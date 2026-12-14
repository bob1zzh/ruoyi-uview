package com.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author ruoyi
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("‌૮₍˶•.•⑅₎ა  启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
              " _           _    __           _   \n" +
              " | |         | |  /_ |         | |  \n" +
              " | |__   ___ | |__ | | ___ __ _| |_ \n" +
              " | '_ \\ / _ \\| '_ \\| |/ __/ _` | __|\n" +
              " | |_) | (_) | |_) | | (_| (_| | |_ \n" +
              " |_.__/ \\___/|_.__/|_|\\___\\__,_|\\__|\n" +
              "                                    \n" +
              "                                    ");
    }
}
