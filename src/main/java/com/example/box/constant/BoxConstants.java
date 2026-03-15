package com.example.box.constant;

/**
 * Global constant strings spanning across the Box application, preventing hardcoding values.
 * Các hằng chuỗi toàn cục xuyên suốt ứng dụng Box, tránh việc hardcode giá trị.
 *
 * @author NatswarChuan
 */
public final class BoxConstants {

    private BoxConstants() {
        throw new UnsupportedOperationException("Constant class cannot be instantiated");
    }

    public static final String MSG_FILE_UPLOAD_SUCCESS = "File uploaded successfully";
    public static final String MSG_FILE_DELETE_SUCCESS = "File deleted successfully";
    public static final String MSG_FILE_UPDATE_SUCCESS = "File updated successfully";
    public static final String MSG_LINK_FETCH_SUCCESS = "Download link fetched successfully";
    public static final String MSG_SUCCESS_DEFAULT = "Success";

    public static final String ERR_UPLOAD_NO_ENTRIES = "Upload failed, no entries returned";
    public static final String ERR_UPLOAD_PREFIX = "Error uploading file: ";
    public static final String ERR_DELETE_PREFIX = "Error deleting file: ";
    public static final String ERR_DOWNLOAD_STREAM_PREFIX = "Error downloading file stream: ";
    public static final String ERR_FETCH_INFO_PREFIX = "Error fetching file info: ";
    public static final String ERR_UPDATE_FILE_PREFIX = "Error updating file: ";
    public static final String ERR_FETCH_LINK_PREFIX = "Error fetching download link: ";
    
    public static final String HEADER_ATTACHMENT_PREFIX = "attachment; filename=\"";
    
    public static final String SWAGGER_200_DESC = "Operation completed successfully";
    public static final String SWAGGER_400_DESC = "Bad Request - Invalid parameters";
    public static final String SWAGGER_500_DESC = "Internal Server Error - SDK logic failure";

    public static final String FILTER_NULLABLE_PROPERTY = "nullablePropertyFilter";

    public static final String COPY = " copy";
}
