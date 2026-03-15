package com.example.box.controller;

import com.box.sdkgen.schemas.filefull.FileFull;
import com.box.sdkgen.schemas.file.File;
import com.example.box.dto.HttpResponseDto;
import com.example.box.service.BoxService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.io.InputStream;
import java.util.Objects;

import static com.example.box.constant.BoxConstants.HEADER_ATTACHMENT_PREFIX;
import static com.example.box.constant.BoxConstants.MSG_FILE_DELETE_SUCCESS;
import static com.example.box.constant.BoxConstants.MSG_FILE_UPDATE_SUCCESS;
import static com.example.box.constant.BoxConstants.MSG_FILE_UPLOAD_SUCCESS;
import static com.example.box.constant.BoxConstants.MSG_LINK_FETCH_SUCCESS;
import static com.example.box.constant.BoxConstants.SWAGGER_200_DESC;
import static com.example.box.constant.BoxConstants.SWAGGER_400_DESC;
import static com.example.box.constant.BoxConstants.SWAGGER_500_DESC;

/**
 * Controller class serving Box API endpoints for file interactions.
 * Lớp điều khiển phục vụ các endpoint API Box cho việc tương tác tập tin.
 *
 * @author NatswarChuan
 */
@RestController
@RequestMapping("/api/box")
@Tag(name = "Box Files", description = "Endpoints for interacting with the Box File API / Các endpoint để tương tác với Box File API")
@RequiredArgsConstructor
public class BoxController {

    private final BoxService boxService;

    /**
     * Upload a new file (with optional path parameter).
     * Tải lên một tập tin mới (với tham số đường dẫn tùy chọn).
     *
     * @param file The file to upload / Tập tin để tải lên
     * @param path Target folder path / Đường dẫn thư mục đích
     * @return HttpResponseDto containing the uploaded file / HttpResponseDto chứa
     *         tập tin đã tải lên
     */
    @Operation(summary = "Upload File", description = "Uploads a file to a specific path using multipart form-data / Tải lên một tập tin vào một đường dẫn cụ thể sử dụng multipart form-data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = SWAGGER_200_DESC),
            @ApiResponse(responseCode = "400", description = SWAGGER_400_DESC),
            @ApiResponse(responseCode = "500", description = SWAGGER_500_DESC)
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public HttpResponseDto<File> uploadFile(
            @Parameter(description = "File to upload / Tập tin để tải lên") @RequestPart("file") MultipartFile file,
            @Parameter(description = "Target folder path (e.g. images/2026/jan) / Đường dẫn thư mục đích (VD: images/2026/jan)") @RequestPart(value = "path", required = false) String path) {
        File uploadedFile = boxService.uploadFile(file, path);
        return HttpResponseDto.success(MSG_FILE_UPLOAD_SUCCESS, uploadedFile);
    }

    /**
     * Download a file by its ID.
     * Tải xuống một tập tin theo ID.
     *
     * @param fileId The ID of the file to download / ID của tập tin cần tải xuống
     * @return ResponseEntity containing the file stream / ResponseEntity chứa luồng
     *         tập tin
     */
    @Operation(summary = "Download File", description = "Downloads the binary stream of a saved Box file / Tải xuống luồng nhị phân của một tập tin Box đã lưu")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = SWAGGER_200_DESC),
            @ApiResponse(responseCode = "500", description = SWAGGER_500_DESC)
    })
    @GetMapping("/download/{fileId}")
    public ResponseEntity<InputStreamResource> downloadFile(
            @Parameter(description = "The ID of the file to download / ID của tập tin cần tải xuống") @PathVariable String fileId) {
        InputStream is = boxService.downloadFileStream(fileId);
        InputStreamResource resource = new InputStreamResource(
                Objects.requireNonNull(is, "Stream must not be null"));

        FileFull fileInfo = boxService.getFileInfo(fileId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        HEADER_ATTACHMENT_PREFIX + fileInfo.getName() + "\"")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_OCTET_STREAM))
                .body(resource);
    }

    /**
     * Delete a file permanently from Box.
     * Xóa vĩnh viễn một tập tin khỏi Box.
     *
     * @param fileId The ID of the file to delete / ID của tập tin cần xóa
     * @return HttpResponseDto indicating success / HttpResponseDto chỉ định thành
     *         công
     */
    @Operation(summary = "Delete File", description = "Deletes a file permanently from Box / Xóa vĩnh viễn một tập tin khỏi Box")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = SWAGGER_200_DESC),
            @ApiResponse(responseCode = "500", description = SWAGGER_500_DESC)
    })
    @DeleteMapping("/delete/{fileId}")
    public HttpResponseDto<Void> deleteFile(
            @Parameter(description = "The ID of the file to delete / ID của tập tin cần xóa") @PathVariable String fileId) {
        boxService.deleteFile(fileId);
        return HttpResponseDto.success(MSG_FILE_DELETE_SUCCESS, null);
    }

    /**
     * Update (rename) a file.
     * Cập nhật (đổi tên) một tập tin.
     *
     * @param fileId  The ID of the file to update / ID của tập tin cần cập nhật
     * @param newName New semantic title to rename the file / Tên ngữ nghĩa mới để
     *                đổi tên tập tin
     * @return HttpResponseDto containing the updated file / HttpResponseDto chứa
     *         tập tin đã cập nhật
     */
    @Operation(summary = "Update File", description = "Renames a file and auto-appends extension if missing / Đổi tên một tập tin và tự động thêm phần mở rộng nếu thiếu")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = SWAGGER_200_DESC),
            @ApiResponse(responseCode = "400", description = SWAGGER_400_DESC),
            @ApiResponse(responseCode = "500", description = SWAGGER_500_DESC)
    })
    @PutMapping(value = "/update/{fileId}")
    public HttpResponseDto<File> updateFile(
            @Parameter(description = "The ID of the file to update / ID của tập tin cần cập nhật") @PathVariable String fileId,
            @Parameter(description = "New semantic title to rename the file / Tên ngữ nghĩa mới để đổi tên tập tin") @RequestParam("newName") String newName) {
        File updatedFile = boxService.updateFile(fileId, newName);
        return HttpResponseDto.success(MSG_FILE_UPDATE_SUCCESS, updatedFile);
    }

    /**
     * Get a direct pre-authenticated download link for a file.
     * Lấy đường dẫn tải xuống trực tiếp đã xác thực trước cho một tập tin.
     *
     * @param fileId The target file ID / ID của tập tin đích
     * @return HttpResponseDto containing the download URL / HttpResponseDto chứa
     *         URL tải xuống
     */
    @Operation(summary = "Get Download Link", description = "Retrieves a direct pre-authenticated download URL / Lấy URL tải xuống trực tiếp đã xác thực trước")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = SWAGGER_200_DESC),
            @ApiResponse(responseCode = "500", description = SWAGGER_500_DESC)
    })
    @GetMapping("/link/{fileId}")
    public HttpResponseDto<String> getLinkDownload(
            @Parameter(description = "The target file ID / ID của tập tin đích") @PathVariable String fileId) {
        String downloadUrl = boxService.getDownloadLink(fileId);
        return HttpResponseDto.success(MSG_LINK_FETCH_SUCCESS, downloadUrl);
    }
}
