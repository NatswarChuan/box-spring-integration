package com.example.box.util;

import com.example.box.constant.BoxConstants;

/**
 * Utility class providing helper methods for file and path operations.
 * Lớp tiện ích cung cấp các phương thức hỗ trợ cho các thao tác với tập tin và
 * đường dẫn.
 *
 * @author NatswarChuan
 */
public final class FileUtil {

    private FileUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Generates a unique file name by appending a copy number if the original name already exists.
     * Tạo một tên tập tin duy nhất bằng cách thêm số bản sao nếu tên gốc đã tồn tại.
     *
     * @param originalFileName The original file name / Tên tập tin gốc
     * @param existingFileNames The list of existing file names / Danh sách các tên tập tin đã tồn tại
     * @return The unique file name / Tên tập tin duy nhất
     */
    public static String generateUniqueFileName(String originalFileName, java.util.List<String> existingFileNames) {
        String finalFileName = originalFileName;
        if (existingFileNames.contains(originalFileName)) {
            String nameWithoutExt = originalFileName;
            String ext = "";
            int lastDotIdx = java.util.Objects.requireNonNull(originalFileName).lastIndexOf('.');
            if (lastDotIdx > 0) {
                nameWithoutExt = originalFileName.substring(0, lastDotIdx);
                ext = originalFileName.substring(lastDotIdx);
            }

            finalFileName = nameWithoutExt + BoxConstants.COPY + ext;
            int copyNum = 1;
            while (existingFileNames.contains(finalFileName)) {
                finalFileName = nameWithoutExt + BoxConstants.COPY + copyNum + ext;
                copyNum++;
            }
        }
        return finalFileName;
    }

    /**
     * Appends the extension from the old name to the new name if the new name doesn't contain an extension.
     * Thêm phần mở rộng từ tên cũ vào tên mới nếu tên mới không chứa phần mở rộng.
     *
     * @param newName The new name for the file / Tên mới cho tập tin
     * @param oldName The old name of the file / Tên cũ của tập tin
     * @return The new name with the extension appended / Tên mới được thêm phần mở rộng
     */
    public static String appendExtensionIfMissing(String newName, String oldName) {
        String finalNewName = newName;
        if (!finalNewName.contains(".")) {
            int lastDotIdx = oldName.lastIndexOf('.');
            if (lastDotIdx > 0) {
                finalNewName = finalNewName + oldName.substring(lastDotIdx);
            }
        }
        return finalNewName;
    }
}
