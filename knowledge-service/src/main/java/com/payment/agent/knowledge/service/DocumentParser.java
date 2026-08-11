package com.payment.agent.knowledge.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文档解析器。
 */
public interface DocumentParser {

    String parse(MultipartFile file);
}
