package com.payment.agent.knowledge.service.impl;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.config.KnowledgeUploadProperties;
import com.payment.agent.knowledge.domain.model.UploadFileMetadata;
import java.io.InputStream;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 知识上传校验器。
 */
@Service
public class KnowledgeUploadValidator {

    private static final List<String> SUPPORTED_TYPES = List.of("pdf", "docx", "md", "markdown");
    private static final String PDF_MIME_TYPE = "application/pdf";
    private static final String DOCX_MIME_TYPE = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final int BUFFER_SIZE = 8 * 1024;

    private final KnowledgeUploadProperties properties;
    private final Tika tika;

    public KnowledgeUploadValidator(KnowledgeUploadProperties properties) {
        this(properties, new Tika());
    }

    KnowledgeUploadValidator(KnowledgeUploadProperties properties, Tika tika) {
        this.properties = properties;
        this.tika = tika;
    }

    public UploadFileMetadata validate(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "File is required");
        }
        if (file.getSize() > properties.getMaxFileSizeBytes()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "File exceeds the upload size limit");
        }

        String fileName = normalizeFileName(file.getOriginalFilename());
        String fileType = extensionOf(fileName);
        if (!SUPPORTED_TYPES.contains(fileType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Unsupported file type");
        }

        byte[] fileBytes = readFileBytes(file);
        verifyContentType(fileType, fileBytes, fileName);
        if ("docx".equals(fileType)) {
            verifyDocxArchiveBudget(file);
        }
        return new UploadFileMetadata(fileName, fileType);
    }

    public List<String> splitAndValidateTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return List.of();
        }
        List<String> tagList = Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .toList();
        if (tagList.size() > properties.getMaxTagCount()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Too many tags");
        }
        if (tagList.stream().anyMatch(tag -> tag.length() > properties.getMaxTagLength())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Tag exceeds the length limit");
        }
        return tagList;
    }

    public void validateChunkCount(int chunkCount) {
        if (chunkCount > properties.getMaxChunkCount()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Document creates too many text chunks");
        }
    }

    private String normalizeFileName(String originalFileName) {
        if (!StringUtils.hasText(originalFileName) || originalFileName.indexOf('\u0000') >= 0
                || originalFileName.contains("/") || originalFileName.contains("\\")) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Invalid file name");
        }
        String fileName = StringUtils.cleanPath(originalFileName);
        if (!StringUtils.hasText(fileName) || fileName.contains("..")
                || fileName.length() > properties.getMaxFileNameLength()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Invalid file name");
        }
        return fileName;
    }

    private String extensionOf(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex <= 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private byte[] readFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Read upload file failed");
        }
    }

    private void verifyContentType(String fileType, byte[] fileBytes, String fileName) {
        String detectedType = tika.detect(fileBytes, fileName);
        if ("pdf".equals(fileType) && !PDF_MIME_TYPE.equals(detectedType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "File content is not a PDF document");
        }
        if ("docx".equals(fileType) && !DOCX_MIME_TYPE.equals(detectedType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "File content is not a DOCX document");
        }
        if (("md".equals(fileType) || "markdown".equals(fileType)) && !isUtf8Text(fileBytes)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Markdown must be UTF-8 text");
        }
    }

    private boolean isUtf8Text(byte[] fileBytes) {
        for (byte value : fileBytes) {
            if (value == 0) {
                return false;
            }
        }
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            decoder.decode(java.nio.ByteBuffer.wrap(fileBytes));
            return true;
        } catch (CharacterCodingException exception) {
            return false;
        }
    }

    private void verifyDocxArchiveBudget(MultipartFile file) {
        long expandedBytes = 0;
        int entryCount = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        try (InputStream inputStream = file.getInputStream(); ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (++entryCount > properties.getMaxZipEntries()) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "DOCX contains too many archive entries");
                }
                int read;
                while ((read = zipInputStream.read(buffer)) != -1) {
                    expandedBytes += read;
                    if (expandedBytes > properties.getMaxZipUncompressedBytes()) {
                        throw new BusinessException(ErrorCode.BAD_REQUEST, "DOCX exceeds the expanded size limit");
                    }
                }
            }
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Read DOCX archive failed");
        }
    }
}
