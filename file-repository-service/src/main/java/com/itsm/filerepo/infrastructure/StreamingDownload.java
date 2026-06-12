package com.itsm.filerepo.infrastructure;

import com.itsm.filerepo.domain.model.FileRecord;
import com.itsm.filerepo.domain.service.FileStorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;

@Component
public class StreamingDownload {

    private final FileStorageService storageService;

    public StreamingDownload(FileStorageService storageService) {
        this.storageService = storageService;
    }

    public ResponseEntity<StreamingResponseBody> streamDownload(String fileId,
                                                                  String rangeHeader) {
        FileRecord record = storageService.getFile(fileId);
        InputStream stream = storageService.download(fileId);

        StreamingResponseBody body = outputStream -> {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = stream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            stream.close();
        };

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType
                .parseMediaType(record.getMimeType()));
        headers.setContentLength(record.getFileSize());
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + record.getOriginalFileName() + "\"");

        if (rangeHeader != null) {
            headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");
            // Production: parse Range header, set 206 Partial Content
        }

        return new ResponseEntity<>(body, headers, HttpStatus.OK);
    }
}
