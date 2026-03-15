package com.example.box.service;

import com.box.sdkgen.client.BoxClient;
import com.box.sdkgen.schemas.files.Files;
import com.box.sdkgen.schemas.filefull.FileFull;
import com.box.sdkgen.schemas.file.File;
import com.box.sdkgen.managers.uploads.UploadFileRequestBody;
import com.box.sdkgen.managers.uploads.UploadFileRequestBodyAttributesField;
import com.box.sdkgen.managers.uploads.UploadFileRequestBodyAttributesParentField;
import com.box.sdkgen.managers.files.UpdateFileByIdRequestBody;
import com.example.box.helper.BoxFolderHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.example.box.exception.HttpException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import com.box.sdkgen.schemas.items.Items;
import com.box.sdkgen.schemas.item.Item;
import java.util.List;
import java.util.ArrayList;

import java.io.InputStream;

import static com.example.box.constant.BoxConstants.ERR_DELETE_PREFIX;
import static com.example.box.constant.BoxConstants.ERR_DOWNLOAD_STREAM_PREFIX;
import static com.example.box.constant.BoxConstants.ERR_FETCH_INFO_PREFIX;
import static com.example.box.constant.BoxConstants.ERR_FETCH_LINK_PREFIX;
import static com.example.box.constant.BoxConstants.ERR_UPDATE_FILE_PREFIX;
import static com.example.box.constant.BoxConstants.ERR_UPLOAD_NO_ENTRIES;
import static com.example.box.constant.BoxConstants.ERR_UPLOAD_PREFIX;

/**
 * Implementation of the BoxService interface for handling Box API operations.
 * Lớp triển khai của interface BoxService để xử lý các thao tác Box API.
 *
 * @author NatswarChuan
 */
@Service
@RequiredArgsConstructor
public class BoxServiceImpl implements BoxService {

    private final BoxClient boxClient;
    private final BoxFolderHelper boxFolderHelper;

    @Value("${box.root-folder-id}")
    private String rootFolderId;

    /**
     * Uploads a file to a specific path under the configured root folder.
     * Tải lên một tập tin vào một đường dẫn cụ thể dưới thư mục gốc đã cấu hình.
     *
     * @param file The file to upload / Tập tin để tải lên
     * @param path The relative path string (e.g. "images/2026/jan"). Pass null or
     *             "" for root folder / Chuỗi đường dẫn tương đối (VD:
     *             "images/2026/jan"). Truyền null hoặc "" cho thư mục gốc
     * @return FileFull containing the uploaded file details / FileFull chứa chi
     *         tiết tập tin đã tải lên
     * @throws HttpException if an error occurs during upload / nếu có lỗi xảy ra
     *                       trong quá trình tải lên
     */
    @Override
    public FileFull uploadFile(MultipartFile file, String path) {
        try {
            String targetFolderId = boxFolderHelper.resolvePathToFolderId(rootFolderId, path);
            String originalFileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unnamed_file";
            String finalFileName = originalFileName;

            Items items = boxClient.getFolders().getFolderItems(targetFolderId);
            List<String> existingFileNames = new ArrayList<>();
            if (items.getEntries() != null) {
                for (Item item : items.getEntries()) {
                    if (item.getType().equals("file")) {
                        existingFileNames.add(item.getName());
                    }
                }
            }

            finalFileName = com.example.box.util.FileUtil.generateUniqueFileName(originalFileName, existingFileNames);

            UploadFileRequestBodyAttributesField attributes = new UploadFileRequestBodyAttributesField(
                    finalFileName,
                    new UploadFileRequestBodyAttributesParentField(targetFolderId));

            UploadFileRequestBody requestBody = new UploadFileRequestBody(
                    attributes,
                    file.getInputStream());

            Files uploadedFiles = boxClient.getUploads().uploadFile(requestBody);

            if (uploadedFiles.getEntries() != null && !uploadedFiles.getEntries().isEmpty()) {
                return uploadedFiles.getEntries().get(0);
            }
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_UPLOAD_NO_ENTRIES);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_UPLOAD_PREFIX + e.getMessage(), e);
        }
    }

    /**
     * Deletes a file by its ID.
     * Xóa một tập tin theo ID của nó.
     *
     * @param fileId The ID of the file to delete / ID của tập tin cần xóa
     * @throws HttpException if an error occurs during deletion / nếu có lỗi xảy ra
     *                       trong quá trình xóa
     */
    @Override
    public void deleteFile(String fileId) {
        try {
            boxClient.getFiles().deleteFileById(fileId);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_DELETE_PREFIX + e.getMessage(), e);
        }
    }

    /**
     * Retrieves the file InputStream for downloading.
     * Lấy InputStream của tập tin để tải xuống.
     *
     * @param fileId The ID of the file to download / ID của tập tin cần tải xuống
     * @return InputStream of the file / InputStream của tập tin
     * @throws HttpException if an error occurs during download / nếu có lỗi xảy ra
     *                       trong quá trình tải xuống
     */
    @Override
    public InputStream downloadFileStream(String fileId) {
        try {
            return boxClient.getDownloads().downloadFile(fileId);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_DOWNLOAD_STREAM_PREFIX + e.getMessage(), e);
        }
    }

    /**
     * Retrieves the full metadata of a file.
     * Lấy siêu dữ liệu đầy đủ của một tập tin.
     *
     * @param fileId The ID of the file / ID của tập tin
     * @return FileFull containing the file metadata / FileFull chứa siêu dữ liệu
     *         tập tin
     * @throws HttpException if an error occurs while fetching info / nếu có lỗi xảy
     *                       ra trong quá trình lấy thông tin
     */
    @Override
    public FileFull getFileInfo(String fileId) {
        try {
            return boxClient.getFiles().getFileById(fileId);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_FETCH_INFO_PREFIX + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing file (rename only). If the new name does not contain an
     * extension, the old extension is appended.
     * Cập nhật một tập tin hiện có (chỉ đổi tên). Nếu tên mới không chứa phần mở
     * rộng, phần mở rộng cũ sẽ được thêm vào.
     *
     * @param fileId  The ID of the file to update / ID của tập tin cần cập nhật
     * @param newName The new name for the file / Tên mới cho tập tin
     * @return File containing the updated file details / File chứa chi tiết tập tin
     *         đã cập nhật
     * @throws HttpException if an error occurs during update / nếu có lỗi xảy ra
     *                       trong quá trình cập nhật
     */
    @Override
    public File updateFile(String fileId, String newName) {
        try {
            if (newName != null && !newName.trim().isEmpty()) {
                FileFull existingFile = getFileInfo(fileId);
                String oldName = existingFile.getName();
                String finalNewName = newName.trim();

                finalNewName = com.example.box.util.FileUtil.appendExtensionIfMissing(finalNewName, oldName);

                UpdateFileByIdRequestBody updateBody = new UpdateFileByIdRequestBody.Builder()
                        .name(finalNewName)
                        .build();
                boxClient.getFiles().updateFileById(fileId, updateBody);
            }

            return getFileInfo(fileId);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_UPDATE_FILE_PREFIX + e.getMessage(), e);
        }
    }

    /**
     * Retrieves a direct download URL for the file to share.
     * Lấy URL tải xuống trực tiếp cho tập tin để chia sẻ.
     *
     * @param fileId The ID of the file / ID của tập tin
     * @return String containing the download URL / Chuỗi chứa URL tải xuống
     * @throws HttpException if an error occurs while fetching the link / nếu có lỗi
     *                       xảy ra trong quá trình lấy liên kết
     */
    @Override
    public String getDownloadLink(String fileId) {
        try {
            return boxClient.getDownloads().getDownloadFileUrl(fileId);
        } catch (Exception e) {
            throw new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, ERR_FETCH_LINK_PREFIX + e.getMessage(), e);
        }
    }
}
