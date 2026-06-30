package org.example.ivynotes.utils;

import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * IP 地址解析工具（基于 ip2region）
 * 将 IP 解析为国家|区域|省份|城市|ISP
 */
@Slf4j
@Component
public class IpUtils {

    private Searcher searcher;

    @PostConstruct
    public void init() {
        try {
            // 从 classpath 加载 ip2region.xdb 数据库文件
            ClassPathResource resource = new ClassPathResource("ip2region.xdb");
            if (resource.exists()) {
                Path tempFile = Files.createTempFile("ip2region", ".xdb");
                try (InputStream is = resource.getInputStream()) {
                    Files.copy(is, tempFile, StandardCopyOption.REPLACE_EXISTING);
                }
                searcher = Searcher.newWithFileOnly(tempFile.toString());
                log.info("ip2region 初始化成功");
            } else {
                log.warn("ip2region.xdb 未找到，IP 解析将返回原始 IP");
            }
        } catch (Exception e) {
            log.warn("ip2region 初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 解析 IP 地址为地理位置
     * @param ip IP 地址
     * @return 格式: 国家|区域|省份|城市|ISP
     */
    public String parseIp(String ip) {
        if (!StringUtils.hasText(ip) || searcher == null) {
            return ip;
        }
        // 跳过内网 IP
        if (ip.startsWith("127.") || ip.startsWith("192.168.") || ip.startsWith("10.")
                || ip.startsWith("172.") || ip.equals("0:0:0:0:0:0:0:1")) {
            return "内网";
        }
        try {
            String result = searcher.search(ip);
            return formatLocation(result);
        } catch (Exception e) {
            log.debug("IP 解析失败: {}", ip);
            return ip;
        }
    }

    /**
     * 格式化 ip2region 返回结果，提取省市信息
     */
    private String formatLocation(String raw) {
        if (!StringUtils.hasText(raw)) return "未知";
        String[] parts = raw.split("\\|");
        if (parts.length < 5) return raw;
        // 格式: 国家|区域|省份|城市|ISP
        StringBuilder sb = new StringBuilder();
        if (!"0".equals(parts[0])) sb.append(parts[0]);
        if (!"0".equals(parts[2])) {
            if (sb.length() > 0) sb.append("-");
            sb.append(parts[2]);
        }
        if (!"0".equals(parts[3])) {
            if (sb.length() > 0) sb.append("-");
            sb.append(parts[3]);
        }
        return sb.length() > 0 ? sb.toString() : "未知";
    }

    @PreDestroy
    public void destroy() {
        if (searcher != null) {
            try { searcher.close(); } catch (Exception ignored) {}
        }
    }
}