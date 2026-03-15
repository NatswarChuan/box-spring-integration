package com.example.box.service;

import com.box.sdkgen.schemas.filefull.FileFull;
import com.box.sdkgen.schemas.file.File;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;

/**
 * Interface defining Box API service operations.
 * Interface định nghĩa các thao tác dịch vụ Box API.
 *
 * @author NatswarChuan
 */
public interface BoxService {

    /**
     * Uploads a file to a specific path.
     * Tải lên một tập tin vào một đường dẫn cụ thể.
     *
     * @param file The file to upload / Tập tin để tải lên
     * @param path The relative path string (e.g. "images/2026/jan") / Chuỗi đường dẫn tương đối (VD: "images/2026/jan")
     * @return FileFull containing the uploaded file details / FileFull chứa chi tiết tập tin đã tải lên
     */
    FileFull uploadFile(MultipartFile file, String path);

    /**
     * Deletes a file by its ID.
     * Xóa một tập tin theo ID của nó.
     *
     * @param fileId The ID of the file to delete / ID của tập tin cần xóa
     */
    void deleteFile(String fileId);

    /**
     * Retrieves the file InputStream for downloading.
     * Lấy InputStream của tập tin để tải xuống.
     *
     * @param fileId The ID of the file to download / ID của tập tin cần tải xuống
     * @return InputStream of the file / InputStream của tập tin
     */
    InputStream downloadFileStream(String fileId);

    /**
     * Retrieves the full metadata of a file.
     * Lấy siêu dữ liệu đầy đủ của một tập tin.
     *
     * @param fileId The ID of the file / ID của tập tin
     * @return FileFull containing the file metadata / FileFull chứa siêu dữ liệu tập tin
     */
    FileFull getFileInfo(String fileId);

    /**
     * Updates an existing file (rename only).
     * Cập nhật một tập tin hiện có (chỉ đổi tên).
     *
     * @param fileId  The ID of the file to update / ID của tập tin cần cập nhật
     * @param newName The new name for the file / Tên mới cho tập tin
     * @return File containing the updated file details / File chứa chi tiết tập tin đã cập nhật
     */
    File updateFile(String fileId, String newName);

    /**
     * Retrieves a direct download URL for the file to share.
     * Lấy URL tải xuống trực tiếp cho tập tin để chia sẻ.
     *
     * @param fileId The ID of the file / ID của tập tin
     * @return String containing the download URL / Chuỗi chứa URL tải xuống
     */
    String getDownloadLink(String fileId);
}
