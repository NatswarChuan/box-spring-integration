package com.example.box.helper;

import com.box.sdkgen.client.BoxClient;
import com.box.sdkgen.schemas.folderfull.FolderFull;
import com.box.sdkgen.schemas.foldermini.FolderMini;
import com.box.sdkgen.schemas.item.Item;
import com.box.sdkgen.schemas.items.Items;
import com.box.sdkgen.managers.folders.CreateFolderRequestBody;
import com.box.sdkgen.managers.folders.CreateFolderRequestBodyParentField;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Helper class for Box Folder navigation and creation logic.
 * Lớp hỗ trợ điều hướng và logic tạo Thư mục Box.
 *
 * @author NatswarChuan
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BoxFolderHelper {

    private final BoxClient boxClient;

    /**
     * Resolves a folder path like "my/folder/path" to a Box Folder ID.
     * Creates folders if they don't exist.
     * Giải quyết đường dẫn thư mục thành Box Folder ID.
     * Tạo thư mục nếu chúng chưa tồn tại.
     * 
     * @param rootId The root folder ID to start looking from (e.g., "0" or a custom
     *               shared root) / ID thư mục gốc để bắt đầu tìm kiếm (VD: "0" hoặc
     *               gốc chia sẻ tùy chỉnh)
     * @param path   The path like "invoices/2026/jan" / Đường dẫn thư mục (VD:
     *               "invoices/2026/jan")
     * @return The final folder ID resolved / ID thư mục cuối cùng được giải quyết
     */
    public String resolvePathToFolderId(String rootId, String path) {
        if (path == null || path.trim().isEmpty() || path.equals("/")) {
            return rootId;
        }

        String[] parts = path.split("/");
        String currentFolderId = rootId;

        for (String folderName : parts) {
            if (folderName.trim().isEmpty()) {
                continue;
            }
            currentFolderId = findOrCreateFolder(currentFolderId, folderName.trim());
        }

        return currentFolderId;
    }

    /**
     * Finds an existing folder by name under the specified parent, or creates it if
     * it does not exist.
     * Tìm một thư mục đã tồn tại theo tên dưới thư mục cha được chỉ định, hoặc tạo
     * mới nếu nó chưa tồn tại.
     *
     * @param parentId   The ID of the parent folder / ID của thư mục cha
     * @param folderName The name of the folder to find or create / Tên của thư mục
     *                   cần tìm hoặc tạo
     * @return The ID of the found or newly created folder / ID của thư mục được tìm
     *         thấy hoặc mới tạo
     */
    public String findOrCreateFolder(String parentId, String folderName) {
        try {
            Items items = boxClient.getFolders().getFolderItems(parentId);

            if (items.getEntries() != null) {
                for (Item item : items.getEntries()) {
                    if (item.getType().equals("folder") && item.getName().equals(folderName)) {
                        return item.getId();
                    }
                }
            }

            CreateFolderRequestBody req = new CreateFolderRequestBody(
                    folderName,
                    new CreateFolderRequestBodyParentField(parentId));

            FolderFull newFolder = boxClient.getFolders().createFolder(req);
            log.info("Created missing folder: {} with ID: {}", folderName, newFolder.getId());
            return newFolder.getId();

        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : "";
            if (errorMsg.contains("409") || (e.getCause() != null && e.getCause().getMessage() != null
                    && e.getCause().getMessage().contains("409"))) {
                log.info("Folder '{}' already exists (Conflict 409). Fetching existing folder ID.", folderName);

                try {
                    Thread.sleep(500);

                    Items items = boxClient.getFolders().getFolderItems(parentId);
                    if (items.getEntries() != null) {
                        for (Object item : items.getEntries()) {
                            if (item instanceof FolderFull
                                    && folderName.equalsIgnoreCase(((FolderFull) item).getName())) {
                                return ((FolderFull) item).getId();
                            } else if (item instanceof FolderMini
                                    && folderName.equalsIgnoreCase(((FolderMini) item).getName())) {
                                return ((FolderMini) item).getId();
                            }
                        }
                    }

                    throw new RuntimeException("Folder " + folderName
                            + " returned 409 Conflict but could not be found in parent " + parentId);
                } catch (Exception fetchException) {
                    log.error("Failed to fetch existing folder ID after 409 conflict for '{}'", folderName,
                            fetchException);
                    throw new RuntimeException("Failed to resolve folder " + folderName + " after 409 Conflict",
                            fetchException);
                }
            }

            log.error("Error resolving folder path for name: {} under parent: {}", folderName, parentId, e);
            throw new RuntimeException(
                    "Error resolving folder path for name: " + folderName + " under parent: " + parentId, e);
        }
    }
}
