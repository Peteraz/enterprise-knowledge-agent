package com.payment.agent.knowledge.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Document parsing abstraction.
 */
public interface DocumentParser {

    String parse(MultipartFile file);
}
