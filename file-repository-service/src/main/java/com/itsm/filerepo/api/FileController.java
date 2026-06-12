package com.itsm.filerepo.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.filerepo.domain.model.FileRecord;
import com.itsm.filerepo.domain.model.FileVersion;
import com.itsm.filerepo.domain.service.FileStorageService;
import com.itsm.filerepo.infrastructure.StreamingDownload;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@TenantScoped
public class FileController {

    private final FileStorageService storageService;
    private final StreamingDownload streamingDownload;

    public FileController(FileStorageService storageService,
                           StreamingDownload streamingDownload) {
        this.storageService = storageService;
        this.streamingDownload = streamingDownload;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileRecord> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(required = false) String tableName,
                                              @RequestParam(required = false) String recordId,
                                              @RequestParam(required = false) String fieldName)
            throws IOException {
        FileRecord record = storageService.upload(file.getInputStream(),
                file.getOriginalFilename(), file.getContentType(), file.getSize());
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<StreamingResponseBody> download(
            @PathVariable String fileId,
            @RequestHeader(value = "Range", required = false) String range) {
        return streamingDownload.streamDownload(fileId, range);
    }

    @GetMapping("/{fileId}/info")
    public ResponseEntity<FileRecord> getInfo(@PathVariable String fileId) {
        return ResponseEntity.ok(storageService.getFile(fileId));
    }

    @GetMapping("/{fileId}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable String fileId) {
        return ResponseEntity.ok(new byte[0]);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> delete(@PathVariable String fileId) {
        storageService.delete(fileId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{fileId}/versions")
    public ResponseEntity<FileVersion> createVersion(
            @PathVariable String fileId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String changeNote) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                storageService.createVersion(fileId, file.getInputStream(),
                        file.getOriginalFilename(), file.getSize(), changeNote));
    }

    @GetMapping("/{fileId}/versions")
    public ResponseEntity<List<FileVersion>> listVersions(@PathVariable String fileId) {
        return ResponseEntity.ok(storageService.getVersions(fileId));
    }

    @GetMapping("/{fileId}/download-token")
    public ResponseEntity<?> generateToken(@PathVariable String fileId) {
        var token = storageService.generateDownloadToken(fileId,
                java.time.Instant.now().plus(java.time.Duration.ofHours(1)));
        return ResponseEntity.ok(Map.of("token", token.token(), "expiresAt", token.expiryTime()));
    }

    @GetMapping("/download/{token}")
    public ResponseEntity<StreamingResponseBody> downloadByToken(
            @PathVariable String token) {
        FileRecord record = storageService.validateDownloadToken(token);
        return streamingDownload.streamDownload(record.getSysId(), null);
    }
}
